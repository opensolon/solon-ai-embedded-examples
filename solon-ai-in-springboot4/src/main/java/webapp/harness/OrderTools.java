package webapp.harness;

import org.noear.solon.ai.annotation.ToolMapping;
import org.noear.solon.ai.chat.tool.AbsToolProvider;
import org.noear.solon.annotation.Param;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 业务工具（示意宿主系统里的订单服务）
 *
 * <p>实际项目里，这里通常注入宿主框架管理的业务 Bean（如 OrderService），再暴露给智能体使用。</p>
 */
public class OrderTools extends AbsToolProvider {
    private final Map<String, String> orders = new LinkedHashMap<>();

    public OrderTools() {
        orders.put("1001", "已发货，顺丰 SF123456，预计明天送达");
        orders.put("1002", "待付款，下单时间 2026-11-30 10:12");
        orders.put("1003", "已签收，签收时间 2026-11-28 15:40");
    }

    @ToolMapping(description = "根据订单号查询订单状态")
    public String getOrderStatus(@Param(description = "订单号") String orderNo) {
        String status = orders.get(orderNo);
        return status == null ? "订单不存在：" + orderNo : status;
    }
}
