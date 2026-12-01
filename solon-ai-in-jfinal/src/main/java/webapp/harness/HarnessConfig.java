package webapp.harness;

import org.noear.solon.ai.harness.HarnessEngine;

//配置 Harness 引擎（引擎组装见 HarnessSupport）
public class HarnessConfig {
    private static HarnessEngine engine;

    public static synchronized HarnessEngine getEngine() throws Exception {
        if (engine == null) {
            engine = HarnessSupport.createEngine(new OrderTools());
        }

        return engine;
    }
}
