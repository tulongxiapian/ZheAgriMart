package com.zheagri.logistics.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.logistics.persistence.DatabaseExecutor;
import com.zheagri.logistics.persistence.SqlParameterBuilder;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import com.zheagri.logistics.service.serviceinterface.LogisticsService;

@Service
public class LogisticsServiceImpl implements LogisticsService
{
    private final DatabaseExecutor databaseExecutor;

    public LogisticsServiceImpl(DatabaseExecutor databaseExecutor)
    {
        this.databaseExecutor = databaseExecutor;
    }

    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return table(filterRows(queryRows(), params));
    }

    public AjaxResult detail(@PathVariable Long id)
    {
        Map<String, Object> row = detailRow(id);
        return row == null ? AjaxResult.error("物流不存在") : AjaxResult.success(row);
    }

    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        Map<String, Object> data = body == null ? Map.of() : body;
        String orderNo = text(data.get("orderNo"));
        long orderId = longValue(data.get("orderId"), findOrderId(orderNo));
        long id = insert("""
                INSERT INTO za_logistics (order_id, order_no, company_code, company_name, tracking_no, cold_chain, status, remark, create_time, update_time, is_deleted)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW(), 0)
                """, ps -> {
            ps.setLong(1, orderId);
            ps.setString(2, orderNo);
            ps.setString(3, text(data.getOrDefault("companyCode", "SF")));
            ps.setString(4, text(data.getOrDefault("carrier", "顺丰冷链")));
            ps.setString(5, text(data.getOrDefault("deliveryNo", data.getOrDefault("trackingNo", ""))));
            ps.setString(6, text(data.getOrDefault("coldChain", "1")));
            ps.setString(7, logisticsStatusCode(data.get("status")));
            ps.setString(8, text(data.getOrDefault("remark", "")));
        });
        return AjaxResult.success("物流创建成功", detailRow(id));
    }

    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        Map<String, Object> current = detailRow(id);
        if (current == null)
        {
            return AjaxResult.error("物流不存在");
        }
        Map<String, Object> data = body == null ? Map.of() : body;
        databaseExecutor.update("""
                UPDATE za_logistics
                SET company_name = ?, tracking_no = ?, status = ?, update_time = NOW()
                WHERE logistics_id = ? AND is_deleted = 0
                """,
                text(data.getOrDefault("carrier", current.get("carrier"))),
                text(data.getOrDefault("deliveryNo", current.get("deliveryNo"))),
                logisticsStatusCode(data.getOrDefault("status", current.get("status"))),
                id);
        return AjaxResult.success("物流更新成功", detailRow(id));
    }

    public AjaxResult remove(@PathVariable Long id)
    {
        if (!exists("SELECT COUNT(1) FROM za_logistics WHERE logistics_id = ? AND is_deleted = 0", id))
        {
            return AjaxResult.error("物流不存在");
        }
        databaseExecutor.update("UPDATE za_logistics SET is_deleted = 1, update_time = NOW() WHERE logistics_id = ?", id);
        return AjaxResult.success("物流删除成功");
    }

    private List<Map<String, Object>> queryRows()
    {
        return databaseExecutor.queryForList("""
                SELECT l.logistics_id AS id,
                       COALESCE(NULLIF(l.tracking_no, ''), CONCAT('LG', l.logistics_id)) AS deliveryNo,
                       l.company_name AS carrier,
                       l.order_no AS orderNo,
                       COALESCE(NULLIF(s.city, ''), '浙江产地仓') AS 'from',
                       COALESCE(NULLIF(o.receiver_address, ''), '待填写') AS 'to',
                       CASE l.status WHEN '1' THEN '运输中' WHEN '2' THEN '已签收' ELSE '待揽收' END AS status,
                       l.company_code AS companyCode,
                       l.tracking_no AS trackingNo,
                       DATE_FORMAT(l.create_time, '%Y-%m-%d %H:%i:%s') AS createTime,
                       DATE_FORMAT(l.update_time, '%Y-%m-%d %H:%i:%s') AS updateTime
                FROM za_logistics l
                LEFT JOIN zheagri_order.za_order o ON o.order_id = l.order_id AND o.is_deleted = 0
                LEFT JOIN zheagri_supplier.za_seller s ON s.seller_id = o.seller_id AND s.is_deleted = 0
                WHERE l.is_deleted = 0
                ORDER BY l.update_time DESC, l.logistics_id DESC
                """);
    }

    private Map<String, Object> detailRow(Long id)
    {
        return first("""
                SELECT l.logistics_id AS id,
                       COALESCE(NULLIF(l.tracking_no, ''), CONCAT('LG', l.logistics_id)) AS deliveryNo,
                       l.company_name AS carrier,
                       l.order_no AS orderNo,
                       COALESCE(NULLIF(s.city, ''), '浙江产地仓') AS 'from',
                       COALESCE(NULLIF(o.receiver_address, ''), '待填写') AS 'to',
                       CASE l.status WHEN '1' THEN '运输中' WHEN '2' THEN '已签收' ELSE '待揽收' END AS status,
                       l.company_code AS companyCode,
                       l.tracking_no AS trackingNo,
                       DATE_FORMAT(l.create_time, '%Y-%m-%d %H:%i:%s') AS createTime,
                       DATE_FORMAT(l.update_time, '%Y-%m-%d %H:%i:%s') AS updateTime
                FROM za_logistics l
                LEFT JOIN zheagri_order.za_order o ON o.order_id = l.order_id AND o.is_deleted = 0
                LEFT JOIN zheagri_supplier.za_seller s ON s.seller_id = o.seller_id AND s.is_deleted = 0
                WHERE l.logistics_id = ? AND l.is_deleted = 0
                """, id);
    }

    private long findOrderId(String orderNo)
    {
        Long orderId = databaseExecutor.queryForObject("SELECT COALESCE(MAX(order_id), 1) FROM zheagri_order.za_order WHERE (? = '' OR order_no = ?) AND is_deleted = 0", Long.class, orderNo, orderNo);
        return orderId == null ? 1L : orderId;
    }

    private String logisticsStatusCode(Object value)
    {
        String status = text(value);
        if ("运输中".equals(status) || "配送中".equals(status) || "1".equals(status))
        {
            return "1";
        }
        if ("已签收".equals(status) || "已完成".equals(status) || "2".equals(status))
        {
            return "2";
        }
        return "0";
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

    private List<Map<String, Object>> filterRows(List<Map<String, Object>> source, Map<String, String> params)
    {
        if (params == null || params.isEmpty())
        {
            return source;
        }
        return source.stream().filter(item -> matches(item, params)).toList();
    }

    private boolean matches(Map<String, Object> item, Map<String, String> params)
    {
        for (Map.Entry<String, String> entry : params.entrySet())
        {
            String key = entry.getKey();
            String value = entry.getValue();
            if (value == null || value.isBlank() || "pageNum".equals(key) || "pageSize".equals(key) || "orderByColumn".equals(key) || "isAsc".equals(key))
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

    private Map<String, Object> first(String sql, Object... args)
    {
        List<Map<String, Object>> rows = databaseExecutor.queryForList(sql, args);
        return rows.isEmpty() ? null : new LinkedHashMap<>(rows.get(0));
    }

    private long insert(String sql, SqlSetter setter)
    {
        SqlParameterBuilder params = new SqlParameterBuilder();
        setter.set(params);
        return databaseExecutor.insert(sql, params.toArray());
    }

    private boolean exists(String sql, Object... args)
    {
        Integer count = databaseExecutor.queryForObject(sql, Integer.class, args);
        return count != null && count > 0;
    }

    private String text(Object value)
    {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private long longValue(Object value, long fallback)
    {
        try
        {
            String text = text(value);
            return text.isBlank() ? fallback : Long.parseLong(text);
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
            String text = text(value);
            return text.isBlank() ? fallback : Integer.parseInt(text);
        }
        catch (NumberFormatException e)
        {
            return fallback;
        }
    }

    private BigDecimal decimalValue(Object value, BigDecimal fallback)
    {
        try
        {
            String text = text(value);
            return text.isBlank() ? fallback : new BigDecimal(text.replace("￥", "").replace(",", ""));
        }
        catch (NumberFormatException e)
        {
            return fallback;
        }
    }

    private interface SqlSetter
    {
        void set(SqlParameterBuilder ps);
    }

}
