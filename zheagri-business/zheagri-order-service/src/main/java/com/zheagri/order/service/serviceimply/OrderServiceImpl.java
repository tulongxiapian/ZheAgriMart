package com.zheagri.order.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.persistence.DatabaseExecutor;
import com.zheagri.order.config.OrderRabbitConfig;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.stereotype.Service;
import com.zheagri.order.service.serviceinterface.OrderService;

@Service
public class OrderServiceImpl implements OrderService
{
    private final DatabaseExecutor databaseExecutor;
    private final RabbitTemplate rabbitTemplate;

    public OrderServiceImpl(DatabaseExecutor databaseExecutor, ObjectProvider<RabbitTemplate> rabbitTemplate)
    {
        this.databaseExecutor = databaseExecutor;
        this.rabbitTemplate = rabbitTemplate.getIfAvailable();
    }

    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        List<Map<String, Object>> rows = databaseExecutor.queryForList("""
                select order_id as id,
                       order_no as orderNo,
                       receiver_name as buyer,
                       receiver_phone as phone,
                       receiver_address as address,
                       pay_amount as amount,
                       pay_status as payCode,
                       order_status as orderCode,
                       logistics_status as logisticsCode,
                       remark,
                       create_time as createTime
                  from za_order
                 where is_deleted = 0
              order by order_id desc
                """).stream().map(this::mapOrder).filter(item -> matches(item, params)).toList();
        return table(rows);
    }

    public AjaxResult detail(@PathVariable Long id)
    {
        List<Map<String, Object>> rows = databaseExecutor.queryForList("""
                select order_id as id,
                       order_no as orderNo,
                       receiver_name as buyer,
                       receiver_phone as phone,
                       receiver_address as address,
                       pay_amount as amount,
                       pay_status as payCode,
                       order_status as orderCode,
                       logistics_status as logisticsCode,
                       remark,
                       create_time as createTime
                  from za_order
                 where order_id=? and is_deleted=0
                """, id).stream().map(this::mapOrder).toList();
        if (rows.isEmpty())
        {
            return AjaxResult.error("订单不存在");
        }
        Map<String, Object> detail = new LinkedHashMap<>(rows.get(0));
        detail.put("items", databaseExecutor.queryForList("""
                select order_item_id as id,
                       product_id as productId,
                       sku_id as skuId,
                       product_name as productName,
                       sku_name as skuName,
                       product_image as image,
                       price,
                       quantity,
                       total_amount as totalAmount
                  from za_order_item
                 where order_id=? and is_deleted=0
                """, id));
        return AjaxResult.success(detail);
    }

    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        if (body == null)
        {
            return AjaxResult.error("订单信息不能为空");
        }
        String orderNo = "ZA" + DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS").format(LocalDateTime.now());
        BigDecimal amount = number(body.get("amount"));
        long orderId = databaseExecutor.insert("""
                    insert into za_order
                    (order_no, account_id, seller_id, order_status, pay_status, logistics_status, total_amount, discount_amount, freight_amount, pay_amount, receiver_name, receiver_phone, receiver_address, remark, create_time, update_time, is_deleted)
                    values (?, ?, ?, '0', '0', '0', ?, 0, 0, ?, ?, ?, ?, ?, now(), now(), 0)
                    """,
                orderNo,
                longValue(body.get("accountId"), 0L),
                sellerId(body),
                amount,
                amount,
                text(body.get("buyer")),
                text(body.get("phone")),
                text(body.get("address")),
                text(body.get("remark")));

        saveItems(orderId, orderNo, body.get("items"));
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("orderId", orderId);
        event.put("orderNo", orderNo);
        event.put("amount", amount);
        event.put("buyer", body.get("buyer"));
        publishEvent(event);
        return detail(orderId);
    }

    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        int rows = databaseExecutor.update("""
                update za_order
                   set order_status=?, pay_status=?, logistics_status=?, remark=?, update_time=now()
                 where order_id=? and is_deleted=0
                """,
                orderCode(body == null ? null : body.get("orderStatus")),
                payCode(body == null ? null : body.get("payStatus")),
                logisticsCode(body == null ? null : body.get("logisticsStatus")),
                text(body == null ? null : body.get("remark")),
                id);
        return rows > 0 ? detail(id) : AjaxResult.error("订单不存在");
    }

    public AjaxResult remove(@PathVariable Long id)
    {
        int rows = databaseExecutor.update("update za_order set is_deleted=1, update_time=now() where order_id=? and is_deleted=0", id);
        return rows > 0 ? AjaxResult.success("订单删除成功") : AjaxResult.error("订单不存在");
    }

    private void saveItems(long orderId, String orderNo, Object items)
    {
        if (!(items instanceof List<?> list))
        {
            return;
        }
        for (Object item : list)
        {
            if (!(item instanceof Map<?, ?> map))
            {
                continue;
            }
            BigDecimal price = number(map.get("price"));
            int quantity = intValue(map.get("quantity"), 1);
            databaseExecutor.update("""
                    insert into za_order_item
                    (order_id, order_no, product_id, sku_id, product_name, sku_name, product_image, price, quantity, total_amount, create_time, update_time, is_deleted)
                    values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, now(), now(), 0)
                    """,
                    orderId,
                    orderNo,
                    longValue(map.get("id"), 0L),
                    longValue(map.get("skuId"), 0L),
                    text(map.get("productName")),
                    text(map.get("unit")),
                    text(map.get("image")),
                    price,
                    quantity,
                    price.multiply(BigDecimal.valueOf(quantity)));
        }
    }

    private void publishEvent(Map<String, Object> event)
    {
        try
        {
            databaseExecutor.update("""
                    insert into za_order_event
                    (event_type, biz_no, payload, send_status, create_time, update_time, is_deleted)
                    values ('ORDER_CREATED', ?, ?, '0', now(), now(), 0)
                    """, event.get("orderNo"), String.valueOf(event));
        }
        catch (RuntimeException ignored)
        {
        }
        if (rabbitTemplate == null)
        {
            return;
        }
        try
        {
            rabbitTemplate.convertAndSend(OrderRabbitConfig.EXCHANGE, OrderRabbitConfig.ROUTING_KEY, event);
        }
        catch (RuntimeException ignored)
        {
        }
    }

    private Map<String, Object> mapOrder(Map<String, Object> row)
    {
        Map<String, Object> item = new LinkedHashMap<>(row);
        item.put("amount", number(row.get("amount")));
        item.put("payStatus", payText(row.get("payCode")));
        item.put("orderStatus", orderText(row.get("orderCode")));
        item.put("logisticsStatus", logisticsText(row.get("logisticsCode")));
        return item;
    }

    private TableDataInfo table(List<Map<String, Object>> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("查询成功");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }

    private boolean matches(Map<String, Object> item, Map<String, String> params)
    {
        if (params == null || params.isEmpty())
        {
            return true;
        }
        for (Map.Entry<String, String> entry : params.entrySet())
        {
            String key = entry.getKey();
            String value = entry.getValue();
            if (value == null || value.isBlank() || List.of("pageNum", "pageSize", "orderByColumn", "isAsc").contains(key))
            {
                continue;
            }
            if ("keyword".equals(key))
            {
                boolean hit = item.values().stream().anyMatch(field -> String.valueOf(field).contains(value));
                if (!hit)
                {
                    return false;
                }
            }
            else if (item.containsKey(key) && !String.valueOf(item.get(key)).equals(value))
            {
                return false;
            }
        }
        return true;
    }

    private long sellerId(Map<String, Object> body)
    {
        Object items = body.get("items");
        if (items instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof Map<?, ?> item)
        {
            return longValue(item.get("sellerId"), 0L);
        }
        return longValue(body.get("sellerId"), 0L);
    }

    private String payText(Object value)
    {
        return switch (text(value)) {
            case "1" -> "已支付";
            case "2" -> "已退款";
            default -> "待支付";
        };
    }

    private String orderText(Object value)
    {
        return switch (text(value)) {
            case "1" -> "待发货";
            case "2" -> "已发货";
            case "3" -> "已完成";
            case "4" -> "已关闭";
            default -> "待付款";
        };
    }

    private String logisticsText(Object value)
    {
        return switch (text(value)) {
            case "1" -> "已发货";
            case "2" -> "已签收";
            default -> "待发货";
        };
    }

    private String payCode(Object value)
    {
        String text = text(value);
        if ("已支付".equals(text) || "1".equals(text))
        {
            return "1";
        }
        if ("已退款".equals(text) || "2".equals(text))
        {
            return "2";
        }
        return "0";
    }

    private String orderCode(Object value)
    {
        String text = text(value);
        if ("待发货".equals(text) || "1".equals(text))
        {
            return "1";
        }
        if ("已发货".equals(text) || "2".equals(text))
        {
            return "2";
        }
        if ("已完成".equals(text) || "3".equals(text))
        {
            return "3";
        }
        if ("已关闭".equals(text) || "4".equals(text))
        {
            return "4";
        }
        return "0";
    }

    private String logisticsCode(Object value)
    {
        String text = text(value);
        if ("已发货".equals(text) || "1".equals(text))
        {
            return "1";
        }
        if ("已签收".equals(text) || "2".equals(text))
        {
            return "2";
        }
        return "0";
    }

    private BigDecimal number(Object value)
    {
        if (value == null || String.valueOf(value).isBlank())
        {
            return BigDecimal.ZERO;
        }
        try
        {
            return new BigDecimal(String.valueOf(value));
        }
        catch (NumberFormatException e)
        {
            return BigDecimal.ZERO;
        }
    }

    private long longValue(Object value, long fallback)
    {
        try
        {
            return value == null || String.valueOf(value).isBlank() ? fallback : Long.parseLong(String.valueOf(value));
        }
        catch (NumberFormatException e)
        {
            return fallback;
        }
    }

    private int intValue(Object value, int fallback)
    {
        try
        {
            return value == null || String.valueOf(value).isBlank() ? fallback : Integer.parseInt(String.valueOf(value));
        }
        catch (NumberFormatException e)
        {
            return fallback;
        }
    }

    private String text(Object value)
    {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
