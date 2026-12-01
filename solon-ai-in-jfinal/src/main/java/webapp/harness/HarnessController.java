package webapp.harness;

import com.jfinal.core.Controller;
import com.jfinal.core.Path;
import org.noear.solon.core.util.MimeType;

import javax.servlet.AsyncContext;

//Harness 演示（知识库 + 业务查询助手）
@Path("/harness")
public class HarnessController extends Controller {
    public void call(String sessionId, String prompt) throws Throwable {
        String rst = HarnessSupport.call(HarnessConfig.getEngine(), sessionId, prompt);

        renderText(rst, MimeType.TEXT_PLAIN_VALUE);
    }

    public void stream(String sessionId, String prompt) throws Exception {
        getResponse().setHeader("Content-Type", MimeType.TEXT_EVENT_STREAM_VALUE);
        AsyncContext asyncContext = getRequest().startAsync();

        HarnessSupport.stream(HarnessConfig.getEngine(), sessionId, prompt)
                .doOnNext(msg -> {
                    try {
                        getResponse().getWriter().write("data:" + msg);
                        getResponse().getWriter().write("\n");
                        getResponse().getWriter().flush();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        asyncContext.complete();
                    }
                }).doOnComplete(() -> {
                    asyncContext.complete();
                }).doOnError(err -> {
                    err.printStackTrace();
                    asyncContext.complete();
                }).subscribe();
    }
}
