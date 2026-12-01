package webapp.harness;

import org.noear.solon.ai.harness.HarnessEngine;
import org.noear.solon.annotation.Controller;
import org.noear.solon.annotation.Inject;
import org.noear.solon.annotation.Mapping;
import org.noear.solon.annotation.Produces;
import org.noear.solon.core.util.MimeType;
import reactor.core.publisher.Flux;

//Harness 演示（知识库 + 业务查询助手）
@Mapping("harness")
@Controller
public class HarnessController {
    @Inject
    HarnessEngine engine;

    @Produces(MimeType.TEXT_PLAIN_VALUE)
    @Mapping("call")
    public String call(String sessionId, String prompt) throws Throwable {
        return HarnessSupport.call(engine, sessionId, prompt);
    }

    @Produces(MimeType.TEXT_EVENT_STREAM_VALUE)
    @Mapping("stream")
    public Flux<String> stream(String sessionId, String prompt) throws Throwable {
        return HarnessSupport.stream(engine, sessionId, prompt);
    }
}
