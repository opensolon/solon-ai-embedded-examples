package client;

import org.junit.jupiter.api.Test;
import org.noear.solon.test.HttpTester;
import org.noear.solon.test.SolonTest;
import webapp.HelloApp;

@SolonTest(HelloApp.class)
public class HarnessTest extends HttpTester {
    @Test
    public void call_kb() throws Exception {
        String rst = path("/harness/call")
                .data("sessionId", "1")
                .data("prompt", "音箱怎么恢复出厂设置？").post();
        System.out.println(rst);

        assert rst != null && rst.length() > 0;
    }

    @Test
    public void call_order() throws Exception {
        String rst = path("/harness/call")
                .data("sessionId", "2")
                .data("prompt", "帮我查下订单 1001 到哪了").post();
        System.out.println(rst);

        assert rst != null && rst.length() > 0;
    }
}
