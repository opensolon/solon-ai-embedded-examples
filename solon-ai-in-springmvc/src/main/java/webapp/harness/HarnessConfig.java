package webapp.harness;

import org.noear.solon.ai.harness.HarnessEngine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//配置 Harness 引擎（引擎组装见 HarnessSupport）
@Configuration
public class HarnessConfig {
    @Bean
    public OrderTools orderTools() {
        return new OrderTools();
    }

    @Bean
    public HarnessEngine harnessEngine(OrderTools orderTools) throws Exception {
        return HarnessSupport.createEngine(orderTools);
    }
}
