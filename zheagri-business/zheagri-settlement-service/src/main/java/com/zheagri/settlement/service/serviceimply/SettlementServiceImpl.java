package com.zheagri.settlement.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.settlement.persistence.DatabaseExecutor;
import com.zheagri.settlement.persistence.SqlParameterBuilder;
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
import com.zheagri.settlement.service.serviceinterface.SettlementService;

@Service
public class SettlementServiceImpl implements SettlementService
{
    private final DatabaseExecutor databaseExecutor;

    public SettlementServiceImpl(DatabaseExecutor databaseExecutor)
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
        return row == null ? AjaxResult.error("结算单不存在") : AjaxResult.success(row);
    }

    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        Map<String, Object> data = body == null ? Map.of() : body;
        long id = insert("""
                INSERT INTO za_settlement_bill (bill_no, seller_id, settlement_period, order_amount, refund_amount, commission_amount, settlement_amount, bill_status, remark, create_time, update_time, is_deleted)
                VALUES (?, ?, ?, ?, 0, ?, ?, ?, ?, NOW(), NOW(), 0)
                """, ps -> {
            BigDecimal payable = decimalValue(data.get("payable"), BigDecimal.ZERO);
            BigDecimal commission = decimalValue(data.get("commission"), BigDecimal.ZERO);
            ps.setString(1, text(data.getOrDefault("billNo", "ST" + System.currentTimeMillis())));
            ps.setLong(2, longValue(data.get("sellerId"), 1L));
            ps.setString(3, text(data.getOrDefault("period", "2026-07")));
            ps.setBigDecimal(4, payable.add(commission));
            ps.setBigDecimal(5, commission);
            ps.setBigDecimal(6, payable);
            ps.setString(7, settlementStatusCode(data.get("status")));
            ps.setString(8, text(data.getOrDefault("remark", "")));
        });
        return AjaxResult.success("结算单创建成功", detailRow(id));
    }

    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        Map<String, Object> current = detailRow(id);
        if (current == null)
        {
            return AjaxResult.error("结算单不存在");
        }
        Map<String, Object> data = body == null ? Map.of() : body;
        databaseExecutor.update("""
                UPDATE za_settlement_bill
                SET settlement_period = ?, commission_amount = ?, settlement_amount = ?, bill_status = ?, update_time = NOW()
                WHERE bill_id = ? AND is_deleted = 0
                """,
                text(data.getOrDefault("period", current.get("period"))),
                decimalValue(data.get("commission"), decimalValue(current.get("commission"), BigDecimal.ZERO)),
                decimalValue(data.get("payable"), decimalValue(current.get("payable"), BigDecimal.ZERO)),
                settlementStatusCode(data.getOrDefault("status", current.get("status"))),
                id);
        return AjaxResult.success("结算单更新成功", detailRow(id));
    }

    public AjaxResult remove(@PathVariable Long id)
    {
        if (!exists("SELECT COUNT(1) FROM za_settlement_bill WHERE bill_id = ? AND is_deleted = 0", id))
        {
            return AjaxResult.error("结算单不存在");
        }
        databaseExecutor.update("UPDATE za_settlement_bill SET is_deleted = 1, update_time = NOW() WHERE bill_id = ?", id);
        return AjaxResult.success("结算单删除成功");
    }

    public AjaxResult review(@PathVariable Long id)
    {
        if (!exists("SELECT COUNT(1) FROM za_settlement_bill WHERE bill_id = ? AND is_deleted = 0", id))
        {
            return AjaxResult.error("结算单不存在");
        }
        databaseExecutor.update("UPDATE za_settlement_bill SET bill_status = '1', update_time = NOW() WHERE bill_id = ?", id);
        return AjaxResult.success("结算单已复核", detailRow(id));
    }

    private List<Map<String, Object>> queryRows()
    {
        return databaseExecutor.queryForList("""
                SELECT b.bill_id AS id,
                       b.bill_no AS billNo,
                       COALESCE(NULLIF(s.shop_name, ''), CONCAT('卖家', b.seller_id)) AS supplierName,
                       b.settlement_period AS period,
                       b.settlement_amount AS payable,
                       b.commission_amount AS commission,
                       CASE b.bill_status WHEN '1' THEN '已结算' WHEN '2' THEN '复核中' ELSE '待结算' END AS status,
                       DATE_FORMAT(b.create_time, '%Y-%m-%d %H:%i:%s') AS createTime,
                       DATE_FORMAT(b.update_time, '%Y-%m-%d %H:%i:%s') AS updateTime
                FROM za_settlement_bill b
                LEFT JOIN zheagri_supplier.za_seller s ON s.seller_id = b.seller_id AND s.is_deleted = 0
                WHERE b.is_deleted = 0
                ORDER BY b.update_time DESC, b.bill_id DESC
                """);
    }

    private Map<String, Object> detailRow(Long id)
    {
        return first("""
                SELECT b.bill_id AS id,
                       b.bill_no AS billNo,
                       COALESCE(NULLIF(s.shop_name, ''), CONCAT('卖家', b.seller_id)) AS supplierName,
                       b.settlement_period AS period,
                       b.settlement_amount AS payable,
                       b.commission_amount AS commission,
                       CASE b.bill_status WHEN '1' THEN '已结算' WHEN '2' THEN '复核中' ELSE '待结算' END AS status,
                       DATE_FORMAT(b.create_time, '%Y-%m-%d %H:%i:%s') AS createTime,
                       DATE_FORMAT(b.update_time, '%Y-%m-%d %H:%i:%s') AS updateTime
                FROM za_settlement_bill b
                LEFT JOIN zheagri_supplier.za_seller s ON s.seller_id = b.seller_id AND s.is_deleted = 0
                WHERE b.bill_id = ? AND b.is_deleted = 0
                """, id);
    }

    private String settlementStatusCode(Object value)
    {
        String status = text(value);
        if ("已结算".equals(status) || "1".equals(status))
        {
            return "1";
        }
        if ("复核中".equals(status) || "异常".equals(status) || "2".equals(status))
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
