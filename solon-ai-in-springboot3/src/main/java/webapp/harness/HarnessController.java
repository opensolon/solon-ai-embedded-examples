package webapp.harness;

import org.noear.solon.ai.harness.HarnessEngine;
import org.noear.solon.core.util.RunUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

//Harness 演示（知识库 + 业务查询助手）
@RequestMapping("harness")
@RestController
public class HarnessController {
    @Autowired
    HarnessEngine engine;

    @RequestMapping(value = "call", produces = MediaType.TEXT_PLAIN_VALUE)
    public String call(String sessionId, String prompt) throws Throwable {
        return HarnessSupport.call(engine, sessionId, prompt);
    }

    @RequestMapping(value = "stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(String sessionId, String prompt) throws Throwable {
        SseEmitter emitter = new SseEmitter(0L);

        HarnessSupport.stream(engine, sessionId, prompt)
                .doOnNext(msg -> {
                    RunUtil.runOrThrow(() -> emitter.send(msg));
                })
                .doOnError(err -> {
                    emitter.completeWithError(err);
                })
                .doOnComplete(() -> {
                    emitter.complete();
                })
                .subscribe();

        return emitter;
    }
}
