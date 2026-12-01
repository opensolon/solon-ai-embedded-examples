package webapp.harness;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.noear.solon.ai.harness.HarnessEngine;
import reactor.core.publisher.Flux;

//Harness 演示（知识库 + 业务查询助手）
@Path("harness")
public class HarnessController {
    @Inject
    HarnessEngine engine;

    @Produces(MediaType.TEXT_PLAIN)
    @Path("call")
    @GET
    public String call(@QueryParam("sessionId") String sessionId, @QueryParam("prompt") String prompt) throws Throwable {
        return HarnessSupport.call(engine, sessionId, prompt);
    }

    @Produces(MediaType.SERVER_SENT_EVENTS)
    @Path("stream")
    @GET
    public Flux<String> stream(@QueryParam("sessionId") String sessionId, @QueryParam("prompt") String prompt) throws Throwable {
        return HarnessSupport.stream(engine, sessionId, prompt);
    }
}
