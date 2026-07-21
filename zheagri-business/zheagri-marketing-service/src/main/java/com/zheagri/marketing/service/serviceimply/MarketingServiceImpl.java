package com.zheagri.marketing.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.marketing.persistence.DatabaseExecutor;
import com.zheagri.marketing.persistence.SqlParameterBuilder;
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
import com.zheagri.marketing.service.serviceinterface.MarketingService;

@Service
public class MarketingServiceImpl implements MarketingService
{
    private final DatabaseExecutor databaseExecutor;

    public MarketingServiceImpl(DatabaseExecutor databaseExecutor)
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
        return row == null ? AjaxResult.error("营销活动不存在") : AjaxResult.success(row);
    }

    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        Map<String, Object> data = body == null ? Map.of() : body;
        long id = insert("""
                INSERT INTO za_coupon (coupon_name, seller_id, coupon_type, face_value, min_amount, total_qty, received_qty, used_qty, start_time, end_time, status, remark, create_time, update_time, is_deleted)
                VALUES (?, ?, '0', ?, 0, ?, 0, 0, COALESCE(?, NOW()), COALESCE(?, DATE_ADD(NOW(), INTERVAL 30 DAY)), ?, ?, NOW(), NOW(), 0)
                """, ps -> {
            BigDecimal budget = decimalValue(data.get("budget"), BigDecimal.ZERO);
            ps.setString(1, text(data.getOrDefault("activityName", data.getOrDefault("couponName", "助农优惠活动"))));
            ps.setLong(2, longValue(data.get("sellerId"), 1L));
            ps.setBigDecimal(3, budget.compareTo(BigDecimal.ZERO) > 0 ? budget : decimalValue(data.get("faceValue"), BigDecimal.ZERO));
            ps.setInt(4, intValue(data.get("totalQty"), 1));
            ps.setString(5, normalizeTime(data.get("startTime")));
            ps.setString(6, normalizeTime(data.get("endTime")));
            ps.setString(7, marketingStatusCode(data.get("status")));
            ps.setString(8, text(data.getOrDefault("remark", text(data.getOrDefault("channel", "")))));
        });
        return AjaxResult.success("营销活动创建成功", detailRow(id));
    }

    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        Map<String, Object> current = detailRow(id);
        if (current == null)
        {
            return AjaxResult.error("营销活动不存在");
        }
        Map<String, Object> data = body == null ? Map.of() : body;
        databaseExecutor.update("""
                UPDATE za_coupon
                SET coupon_name = ?, face_value = ?, start_time = COALESCE(?, start_time), end_time = COALESCE(?, end_time), status = ?, update_time = NOW()
                WHERE coupon_id = ? AND is_deleted = 0
                """,
                text(data.getOrDefault("activityName", current.get("activityName"))),
                decimalValue(data.get("budget"), decimalValue(current.get("budget"), BigDecimal.ZERO)),
                normalizeTime(data.get("startTime")),
                normalizeTime(data.get("endTime")),
                marketingStatusCode(data.getOrDefault("status", current.get("status"))),
                id);
        return AjaxResult.success("营销活动更新成功", detailRow(id));
    }

    public AjaxResult remove(@PathVariable Long id)
    {
        if (!exists("SELECT COUNT(1) FROM za_coupon WHERE coupon_id = ? AND is_deleted = 0", id))
        {
            return AjaxResult.error("营销活动不存在");
        }
        databaseExecutor.update("UPDATE za_coupon SET is_deleted = 1, update_time = NOW() WHERE coupon_id = ?", id);
        return AjaxResult.success("营销活动删除成功");
    }

    private List<Map<String, Object>> queryRows()
    {
        return databaseExecutor.queryForList("""
                SELECT coupon_id AS id,
                       coupon_name AS activityName,
                       '商城优惠券' AS channel,
                       face_value * GREATEST(total_qty, 1) AS budget,
                       DATE_FORMAT(start_time, '%Y-%m-%d') AS startTime,
                       DATE_FORMAT(end_time, '%Y-%m-%d') AS endTime,
                       CASE status WHEN '1' THEN '已停用' ELSE IF(NOW() BETWEEN start_time AND end_time, '进行中', IF(NOW() < start_time, '待开始', '已结束')) END AS status,
                       DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') AS createTime,
                       DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') AS updateTime
                FROM za_coupon
                WHERE is_deleted = 0
                ORDER BY update_time DESC, coupon_id DESC
                """);
    }

    private Map<String, Object> detailRow(Long id)
    {
        return first("""
                SELECT coupon_id AS id,
                       coupon_name AS activityName,
                       '商城优惠券' AS channel,
                       face_value * GREATEST(total_qty, 1) AS budget,
                       DATE_FORMAT(start_time, '%Y-%m-%d') AS startTime,
                       DATE_FORMAT(end_time, '%Y-%m-%d') AS endTime,
                       CASE status WHEN '1' THEN '已停用' ELSE IF(NOW() BETWEEN start_time AND end_time, '进行中', IF(NOW() < start_time, '待开始', '已结束')) END AS status,
                       DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') AS createTime,
                       DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') AS updateTime
                FROM za_coupon
                WHERE coupon_id = ? AND is_deleted = 0
                """, id);
    }

    private String normalizeTime(Object value)
    {
        String text = text(value);
        if (text.isBlank())
        {
            return null;
        }
        return text.length() == 10 ? text + " 00:00:00" : text;
    }

    private String marketingStatusCode(Object value)
    {
        String status = text(value);
        return "已停用".equals(status) || "停用".equals(status) || "1".equals(status) ? "1" : "0";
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
