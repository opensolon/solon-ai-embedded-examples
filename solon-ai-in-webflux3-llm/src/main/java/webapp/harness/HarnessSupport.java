package webapp.harness;

import org.noear.solon.ai.agent.AgentEvent;
import org.noear.solon.ai.agent.AgentSession;
import org.noear.solon.ai.agent.react.ReActAgent;
import org.noear.solon.ai.agent.react.task.ReasonDeltaEvent;
import org.noear.solon.ai.agent.session.InMemoryAgentSession;
import org.noear.solon.ai.chat.ChatConfig;
import org.noear.solon.ai.chat.tool.FunctionTool;
import org.noear.solon.ai.harness.HarnessEngine;
import org.noear.solon.ai.harness.HarnessExtension;
import org.noear.solon.ai.harness.agent.ToolName;
import org.noear.solon.ai.harness.input.HarnessInput;
import org.noear.solon.ai.harness.input.InputOutcome;
import org.noear.solon.ai.mount.Mount;
import org.noear.solon.ai.mount.MountType;
import org.noear.solon.ai.mount.source.ClasspathMountSource;
import org.noear.solon.ai.mount.source.InMemoryMountSource;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;
import webapp.llm._Constants;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Harness 示例：内部知识库 + 业务查询助手（与宿主框架无关的部分，各示例模块相同）
 *
 * <ul>
 *   <li>知识库：classpath 下的 kb/ 目录，以只读方式挂载为 @kb</li>
 *   <li>工具：只开放只读检索工具（ls/read/grep/glob），不开放 bash、write、edit</li>
 *   <li>业务：通过扩展把宿主的业务工具（OrderTools）挂到智能体上</li>
 * </ul>
 */
public class HarnessSupport {
    public static final String SYSTEM_PROMPT = "你是「小花智能音箱」的客服助手。\n" +
            "- 产品与售后问题：先用 ls、grep、read 在 @kb 知识库中查找，再依据查到的内容回答，不要编造。\n" +
            "- 订单问题：使用订单查询工具。\n" +
            "- 知识库里找不到的，如实告知并建议联系人工客服。";

    /**
     * 构建引擎
     *
     * @param orderTools 业务工具（由宿主框架提供，可以是托管 Bean）
     */
    public static HarnessEngine createEngine(OrderTools orderTools) throws Exception {
        //工作区（空目录即可；知识库通过挂载提供，不暴露应用自身的文件）
        String workspace = "work/harness";
        Files.createDirectories(Paths.get(workspace));

        //大模型
        ChatConfig chatConfig = new ChatConfig();
        chatConfig.setApiUrl(_Constants.chat_apiUrl);
        chatConfig.setProvider(_Constants.chat_provider);
        chatConfig.setModel(_Constants.chat_model);

        //会话（4.2.0 起为三参数签名）
        Map<String, AgentSession> sessionMap = new ConcurrentHashMap<>();

        return HarnessEngine.of(workspace, ".solon/")
                .systemPrompt(SYSTEM_PROMPT)
                .modelAdd(chatConfig)
                .sessionProvider((sessionId, parentSessionId, createIfAbsent) -> {
                    if (createIfAbsent) {
                        return sessionMap.computeIfAbsent(sessionId, k -> InMemoryAgentSession.of(k));
                    } else {
                        return sessionMap.get(sessionId);
                    }
                })
                .stateSource(new InMemoryMountSource()) //引擎状态放内存（示例不落盘）
                .toolsAdd(ToolName.TOOL_LS, ToolName.TOOL_READ, ToolName.TOOL_GREP, ToolName.TOOL_GLOB) //只读工具白名单
                .sandboxEnabled(true)
                .memoryEnabled(false)
                .subagentEnabled(false)
                .mountAdd(Mount.builder()
                        .alias("@kb")
                        .description("产品与售后知识库（只读）")
                        .type(MountType.FILES)
                        .enabled(true)
                        .writable(false)
                        .visible(true)
                        .source(ClasspathMountSource.of(HarnessSupport.class.getClassLoader(), "kb"))
                        .build())
                .extensionAdd(new BizToolExtension(orderTools))
                .build();
    }

    /**
     * 处理一次输入（4.2.0 起 handle 为唯一执行入口）
     */
    public static InputOutcome handle(HarnessEngine engine, String sessionId, String prompt) {
        AgentSession session = engine.getSession(sessionId);

        //Web 场景不识别 "/xxx" 命令，用户输入一律当作普通提问
        return engine.handle(HarnessInput.of(session, prompt).commandAware(false));
    }

    /**
     * 同步调用
     */
    public static String call(HarnessEngine engine, String sessionId, String prompt) throws Throwable {
        InputOutcome outcome = handle(engine, sessionId, prompt);

        if (outcome.getKind() == InputOutcome.Kind.TASK) {
            return outcome.call().getContent();
        } else {
            return replyOf(outcome);
        }
    }

    /**
     * 流式调用（只输出回答文本，最后补一个 [DONE]）
     */
    public static Flux<String> stream(HarnessEngine engine, String sessionId, String prompt) {
        InputOutcome outcome = handle(engine, sessionId, prompt);

        if (outcome.getKind() == InputOutcome.Kind.TASK) {
            return outcome.stream()
                    .subscribeOn(Schedulers.boundedElastic())
                    .filter(HarnessSupport::isAnswerText)
                    .map(AgentEvent::getText)
                    .concatWithValues("[DONE]"); //有些前端框架，需要 [DONE] 实识用作识别
        } else {
            return Flux.just(replyOf(outcome), "[DONE]");
        }
    }

    private static boolean isAnswerText(AgentEvent event) {
        return event instanceof ReasonDeltaEvent
                && ((ReasonDeltaEvent) event).isThinking() == false
                && event.hasText();
    }

    private static String replyOf(InputOutcome outcome) {
        switch (outcome.getKind()) {
            case REPLY:
                return outcome.getCommandOutput();
            case REJECTED:
                return "请求未受理：" + outcome.getRejectReason() + " " + outcome.getRejectDetail();
            default:
                return "";
        }
    }

    /**
     * 业务工具扩展：在智能体构建时挂上宿主的业务工具
     */
    public static class BizToolExtension implements HarnessExtension {
        private final OrderTools orderTools;

        public BizToolExtension(OrderTools orderTools) {
            this.orderTools = orderTools;
        }

        @Override
        public void onAgentBuild(HarnessEngine engine, String agentName, ReActAgent.Builder builder) {
            builder.defaultToolAdd(orderTools);
        }

        @Override
        public Collection<String> getToolNames() {
            List<String> names = new ArrayList<>();
            for (FunctionTool tool : orderTools.getTools()) {
                names.add(tool.name());
            }
            return names;
        }
    }
}
