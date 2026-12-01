package webapp.harness;

import org.noear.solon.ai.harness.HarnessEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

//Harness 演示（知识库 + 业务查询助手）
@RequestMapping("harness")
@RestController
public class HarnessController {
    @Autowired
    HarnessEngine engine;

    @RequestMapping(value = "call", produces = MediaType.TEXT_PLAIN_VALUE)
    public Mono<String> call(String sessionId, String prompt) {
        //同步调用会阻塞，放到弹性线程上执行（不要阻塞 webflux 的事件线程）
        return Mono.fromCallable(() -> {
                    try {
                        return HarnessSupport.call(engine, sessionId, prompt);
                    } catch (Throwable e) {
                        throw new RuntimeException(e);
                    }
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    @RequestMapping(value = "stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(String sessionId, String prompt) {
        return Flux.defer(() -> HarnessSupport.stream(engine, sessionId, prompt))
                .subscribeOn(Schedulers.boundedElastic());
    }
}
