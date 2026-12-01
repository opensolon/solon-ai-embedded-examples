package webapp.harness;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;
import org.noear.solon.ai.harness.HarnessEngine;

//配置 Harness 引擎（引擎组装见 HarnessSupport）
@ApplicationScoped
public class HarnessConfig {
    @Produces
    @Singleton
    public OrderTools orderTools() {
        return new OrderTools();
    }

    @Produces
    @Singleton
    public HarnessEngine harnessEngine(OrderTools orderTools) throws Exception {
        return HarnessSupport.createEngine(orderTools);
    }
}
