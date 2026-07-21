package com.zheagri.statistics.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.statistics.persistence.DatabaseExecutor;
import com.zheagri.statistics.persistence.SqlParameterBuilder;
import com.zheagri.statistics.service.serviceinterface.StatisticsService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class StatisticsServiceImpl implements StatisticsService
{
    private final DatabaseExecutor databaseExecutor;

    public StatisticsServiceImpl(DatabaseExecutor databaseExecutor)
    {
        this.databaseExecutor = databaseExecutor;
    }

    @Override
    public AjaxResult dashboard(String range)
    {
        RangeWindow window = resolveRange(range);
        Map<String, Object> current = first(metricsSql(window.currentCondition));
        Map<String, Object> previous = window.hasPrevious ? first(metricsSql(window.previousCondition)) : null;

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("range", window.key);
        data.put("rangeLabel", window.label);
        data.put("metrics", buildMetricSummary(current, previous, window.hasPrevious));
        data.put("cityRank", withRates(queryCityRank(window.currentCondition), "city"));
        data.put("categoryStats", withRates(queryCategoryStats(window.currentCondition), "name"));
        return AjaxResult.success(data);
    }

    @Override
    public TableDataInfo list(Map<String, String> params)
    {
        return table(filterRows(queryRows(), params));
    }

    @Override
    public AjaxResult detail(Long id)
    {
        Map<String, Object> row = detailRow(id);
        return row == null ? AjaxResult.error("统计记录不存在") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(Map<String, Object> body)
    {
        Map<String, Object> data = body == null ? Map.of() : body;
        long id = insert("""
                INSERT INTO za_daily_sales_stat (stat_date, order_count, pay_order_count, sales_amount, refund_amount, buyer_count, create_time, update_time, is_deleted)
                VALUES (?, ?, ?, ?, 0, ?, NOW(), NOW(), 0)
                """, ps -> {
            int orderCount = intValue(data.get("orderCount"), 0);
            ps.setString(1, text(data.getOrDefault("statDate", "2026-07-07")));
            ps.setInt(2, orderCount);
            ps.setInt(3, intValue(data.get("payOrderCount"), orderCount));
            ps.setBigDecimal(4, decimalValue(data.get("salesAmount"), BigDecimal.ZERO));
            ps.setInt(5, intValue(data.get("buyerCount"), 0));
        });
        return AjaxResult.success("统计记录创建成功", detailRow(id));
    }

    @Override
    public AjaxResult update(Long id, Map<String, Object> body)
    {
        Map<String, Object> current = detailRow(id);
        if (current == null)
        {
            return AjaxResult.error("统计记录不存在");
        }
        Map<String, Object> data = body == null ? Map.of() : body;
        databaseExecutor.update("""
                UPDATE za_daily_sales_stat
                SET stat_date = ?, order_count = ?, sales_amount = ?, buyer_count = ?, update_time = NOW()
                WHERE stat_id = ? AND is_deleted = 0
                """,
                text(data.getOrDefault("statDate", current.get("statDate"))),
                intValue(data.get("orderCount"), intValue(current.get("orderCount"), 0)),
                decimalValue(data.get("salesAmount"), decimalValue(current.get("salesAmount"), BigDecimal.ZERO)),
                intValue(data.get("buyerCount"), intValue(current.get("buyerCount"), 0)),
                id);
        return AjaxResult.success("统计记录更新成功", detailRow(id));
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (!exists("SELECT COUNT(1) FROM za_daily_sales_stat WHERE stat_id = ? AND is_deleted = 0", id))
        {
            return AjaxResult.error("统计记录不存在");
        }
        databaseExecutor.update("UPDATE za_daily_sales_stat SET is_deleted = 1, update_time = NOW() WHERE stat_id = ?", id);
        return AjaxResult.success("统计记录删除成功");
    }

    private Map<String, Object> buildMetricSummary(Map<String, Object> current, Map<String, Object> previous, boolean hasPrevious)
    {
        BigDecimal salesAmount = decimalValue(valueOf(current, "salesAmount"), BigDecimal.ZERO);
        int orderCount = intValue(valueOf(current, "orderCount"), 0);
        int buyerCount = intValue(valueOf(current, "buyerCount"), 0);
        BigDecimal customerPrice = decimalValue(valueOf(current, "customerPrice"), BigDecimal.ZERO);

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("salesAmount", salesAmount);
        metrics.put("orderCount", orderCount);
        metrics.put("buyerCount", buyerCount);
        metrics.put("customerPrice", customerPrice);
        metrics.put("salesTrend", trend(salesAmount, decimalValue(valueOf(previous, "salesAmount"), BigDecimal.ZERO), hasPrevious));
        metrics.put("orderTrend", trend(BigDecimal.valueOf(orderCount), BigDecimal.valueOf(intValue(valueOf(previous, "orderCount"), 0)), hasPrevious));
        metrics.put("buyerTrend", trend(BigDecimal.valueOf(buyerCount), BigDecimal.valueOf(intValue(valueOf(previous, "buyerCount"), 0)), hasPrevious));
        metrics.put("customerPriceTrend", trend(customerPrice, decimalValue(valueOf(previous, "customerPrice"), BigDecimal.ZERO), hasPrevious));
        return metrics;
    }

    private String trend(BigDecimal current, BigDecimal previous, boolean enabled)
    {
        if (!enabled)
        {
            return "实时订单汇总";
        }
        if (previous.compareTo(BigDecimal.ZERO) == 0)
        {
            return current.compareTo(BigDecimal.ZERO) > 0 ? "较上期新增" : "较上期持平";
        }
        BigDecimal rate = current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous.abs(), 1, RoundingMode.HALF_UP);
        return (rate.compareTo(BigDecimal.ZERO) >= 0 ? "较上期 +" : "较上期 ") + rate.stripTrailingZeros().toPlainString() + "%";
    }

    private List<Map<String, Object>> queryCityRank(String condition)
    {
        return databaseExecutor.queryForList("""
                SELECT COALESCE(NULLIF(TRIM(p.origin_city), ''), '未设置') AS city,
                       ROUND(SUM(CASE WHEN o.total_amount > 0 THEN oi.total_amount / o.total_amount * o.pay_amount ELSE oi.total_amount END), 2) AS amount
                FROM zheagri_order.za_order_item oi
                JOIN zheagri_order.za_order o ON o.order_id = oi.order_id
                LEFT JOIN zheagri_product.za_product p ON p.product_id = oi.product_id AND p.is_deleted = 0
                WHERE oi.is_deleted = 0
                  AND o.is_deleted = 0
                  AND o.pay_status = '1'
                """ + condition + """
                GROUP BY city
                HAVING amount > 0
                ORDER BY amount DESC
                LIMIT 5
                """);
    }

    private List<Map<String, Object>> queryCategoryStats(String condition)
    {
        return databaseExecutor.queryForList("""
                SELECT COALESCE(NULLIF(TRIM(c.category_name), ''), '未分类') AS name,
                       ROUND(SUM(CASE WHEN o.total_amount > 0 THEN oi.total_amount / o.total_amount * o.pay_amount ELSE oi.total_amount END), 2) AS amount
                FROM zheagri_order.za_order_item oi
                JOIN zheagri_order.za_order o ON o.order_id = oi.order_id
                LEFT JOIN zheagri_product.za_product p ON p.product_id = oi.product_id AND p.is_deleted = 0
                LEFT JOIN zheagri_product.za_product_category c ON c.category_id = p.category_id AND c.is_deleted = 0
                WHERE oi.is_deleted = 0
                  AND o.is_deleted = 0
                  AND o.pay_status = '1'
                """ + condition + """
                GROUP BY name
                HAVING amount > 0
                ORDER BY amount DESC
                LIMIT 8
                """);
    }

    private List<Map<String, Object>> withRates(List<Map<String, Object>> rows, String labelKey)
    {
        BigDecimal total = rows.stream()
                .map(row -> decimalValue(row.get("amount"), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return rows.stream().map(row -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put(labelKey, row.get(labelKey));
            BigDecimal amount = decimalValue(row.get("amount"), BigDecimal.ZERO);
            BigDecimal rate = total.compareTo(BigDecimal.ZERO) == 0
                    ? BigDecimal.ZERO
                    : amount.multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP);
            item.put("amount", amount);
            item.put("rate", rate);
            item.put("value", rate);
            return item;
        }).toList();
    }

    private String metricsSql(String condition)
    {
        return """
                SELECT COALESCE(SUM(o.pay_amount), 0) AS salesAmount,
                       COUNT(1) AS orderCount,
                       COUNT(DISTINCT o.account_id) AS buyerCount,
                       CASE WHEN COUNT(1) = 0 THEN 0 ELSE ROUND(COALESCE(SUM(o.pay_amount), 0) / COUNT(1), 2) END AS customerPrice
                FROM zheagri_order.za_order o
                WHERE o.is_deleted = 0
                  AND o.pay_status = '1'
                """ + condition;
    }

    private RangeWindow resolveRange(String range)
    {
        String value = text(range).toLowerCase(Locale.ROOT).replace("_", "").replace("-", "");
        if ("today".equals(value) || "今日".equals(range) || "今天".equals(range))
        {
            return new RangeWindow(
                    "today",
                    "今日",
                    "\n  AND COALESCE(o.pay_time, o.create_time) >= CURDATE()\n  AND COALESCE(o.pay_time, o.create_time) < DATE_ADD(CURDATE(), INTERVAL 1 DAY)\n",
                    "\n  AND COALESCE(o.pay_time, o.create_time) >= DATE_SUB(CURDATE(), INTERVAL 1 DAY)\n  AND COALESCE(o.pay_time, o.create_time) < CURDATE()\n",
                    true);
        }
        if ("thirtydays".equals(value) || "30days".equals(value) || "last30days".equals(value)
                || "最近30天".equals(range) || "近30天".equals(range))
        {
            return new RangeWindow(
                    "thirtyDays",
                    "最近30天",
                    "\n  AND COALESCE(o.pay_time, o.create_time) >= DATE_SUB(CURDATE(), INTERVAL 29 DAY)\n  AND COALESCE(o.pay_time, o.create_time) < DATE_ADD(CURDATE(), INTERVAL 1 DAY)\n",
                    "\n  AND COALESCE(o.pay_time, o.create_time) >= DATE_SUB(CURDATE(), INTERVAL 59 DAY)\n  AND COALESCE(o.pay_time, o.create_time) < DATE_SUB(CURDATE(), INTERVAL 29 DAY)\n",
                    true);
        }
        if ("all".equals(value) || "全部".equals(range) || "全量".equals(range))
        {
            return new RangeWindow("all", "全部", "", "", false);
        }
        return new RangeWindow(
                "sevenDays",
                "最近7天",
                "\n  AND COALESCE(o.pay_time, o.create_time) >= DATE_SUB(CURDATE(), INTERVAL 6 DAY)\n  AND COALESCE(o.pay_time, o.create_time) < DATE_ADD(CURDATE(), INTERVAL 1 DAY)\n",
                "\n  AND COALESCE(o.pay_time, o.create_time) >= DATE_SUB(CURDATE(), INTERVAL 13 DAY)\n  AND COALESCE(o.pay_time, o.create_time) < DATE_SUB(CURDATE(), INTERVAL 6 DAY)\n",
                true);
    }

    private List<Map<String, Object>> queryRows()
    {
        return databaseExecutor.queryForList("""
                SELECT stat_id AS id,
                       DATE_FORMAT(stat_date, '%Y-%m-%d') AS statDate,
                       '浙江' AS city,
                       '综合' AS category,
                       sales_amount AS salesAmount,
                       order_count AS orderCount,
                       buyer_count AS buyerCount,
                       CASE WHEN order_count = 0 THEN 0 ELSE ROUND(pay_order_count / order_count * 100, 2) END AS conversionRate,
                       '正常' AS status,
                       DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') AS createTime,
                       DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') AS updateTime
                FROM za_daily_sales_stat
                WHERE is_deleted = 0
                ORDER BY stat_date DESC, stat_id DESC
                """);
    }

    private Map<String, Object> detailRow(Long id)
    {
        return first("""
                SELECT stat_id AS id,
                       DATE_FORMAT(stat_date, '%Y-%m-%d') AS statDate,
                       '浙江' AS city,
                       '综合' AS category,
                       sales_amount AS salesAmount,
                       order_count AS orderCount,
                       buyer_count AS buyerCount,
                       CASE WHEN order_count = 0 THEN 0 ELSE ROUND(pay_order_count / order_count * 100, 2) END AS conversionRate,
                       '正常' AS status,
                       DATE_FORMAT(create_time, '%Y-%m-%d %H:%i:%s') AS createTime,
                       DATE_FORMAT(update_time, '%Y-%m-%d %H:%i:%s') AS updateTime
                FROM za_daily_sales_stat
                WHERE stat_id = ? AND is_deleted = 0
                """, id);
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

    private Object valueOf(Map<String, Object> source, String key)
    {
        return source == null ? null : source.get(key);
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

    private int intValue(Object value, int fallback)
    {
        try
        {
            String content = text(value);
            return content.isBlank() ? fallback : Integer.parseInt(content);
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
            String content = text(value).replace("¥", "").replace(",", "");
            return content.isBlank() ? fallback : new BigDecimal(content);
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

    private static class RangeWindow
    {
        private final String key;
        private final String label;
        private final String currentCondition;
        private final String previousCondition;
        private final boolean hasPrevious;

        private RangeWindow(String key, String label, String currentCondition, String previousCondition, boolean hasPrevious)
        {
            this.key = key;
            this.label = label;
            this.currentCondition = currentCondition;
            this.previousCondition = previousCondition;
            this.hasPrevious = hasPrevious;
        }
    }
}