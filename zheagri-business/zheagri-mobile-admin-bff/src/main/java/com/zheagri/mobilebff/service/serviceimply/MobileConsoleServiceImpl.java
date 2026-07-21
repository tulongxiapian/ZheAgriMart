package com.zheagri.mobilebff.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.mobilebff.persistence.DatabaseExecutor;
import com.zheagri.mobilebff.persistence.SqlParameterBuilder;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.stereotype.Service;
import com.zheagri.mobilebff.service.serviceinterface.MobileConsoleService;

@Service
public class MobileConsoleServiceImpl implements MobileConsoleService
{
    private final DatabaseExecutor databaseExecutor;

    public MobileConsoleServiceImpl(DatabaseExecutor databaseExecutor)
    {
        this.databaseExecutor = databaseExecutor;
    }

    public AjaxResult summary()
    {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("quickStats", Arrays.asList(
                item("label", "待发货", "value", count("SELECT COUNT(1) FROM zheagri_order.za_order WHERE is_deleted = 0 AND order_status = '1'")),
                item("label", "库存预警", "value", count("SELECT COUNT(1) FROM zheagri_stock.za_inventory WHERE is_deleted = 0 AND stock_qty <= warning_qty")),
                item("label", "待审核卖家", "value", count("SELECT COUNT(1) FROM zheagri_supplier.za_seller WHERE is_deleted = 0 AND audit_status = '0'")),
                item("label", "待结算", "value", count("SELECT COUNT(1) FROM zheagri_settlement.za_settlement_bill WHERE is_deleted = 0 AND bill_status = '0'"))
        ));
        data.put("shortcuts", Arrays.asList("订单处理", "商品审核", "库存盘点", "结算复核", "溯源核验", "卖家审核"));
        data.put("recentOrders", listOrdersRows().stream().limit(2).toList());
        return AjaxResult.success(data);
    }

    public AjaxResult tasks()
    {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("pendingOrders", listOrdersRows().stream().filter(item -> Arrays.asList("待付款", "待发货").contains(text(item.get("orderStatus")))).toList());
        data.put("warningStocks", listStockRows().stream().filter(item -> "预警".equals(text(item.get("status")))).toList());
        data.put("waitingSuppliers", listSupplierRows().stream().filter(item -> "待审核".equals(text(item.get("status")))).toList());
        data.put("pendingSettlements", listSettlementRows().stream().filter(item -> Arrays.asList("待结算", "复核中").contains(text(item.get("status")))).toList());
        return AjaxResult.success(data);
    }

    public AjaxResult profile()
    {
        Map<String, Object> row = first("""
                SELECT COALESCE(NULLIF(nickname, ''), username) AS name,
                       CASE account_type WHEN '0' THEN '运营值班' WHEN '2' THEN '卖家运营' ELSE '用户服务' END AS role,
                       CASE account_type WHEN '0' THEN '平台运营中心' WHEN '2' THEN '卖家服务组' ELSE '用户服务组' END AS dept,
                       phone,
                       DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s') AS serverTime
                FROM zheagri_account.za_account
                WHERE is_deleted = 0
                ORDER BY account_type ASC, account_id ASC
                LIMIT 1
                """);
        return AjaxResult.success(row == null ? item("name", "移动管理员", "role", "运营值班", "dept", "平台运营中心") : row);
    }

    public TableDataInfo listOrders(@RequestParam Map<String, String> params)
    {
        return table(filterRows(listOrdersRows(), params));
    }

    public TableDataInfo listProducts(@RequestParam Map<String, String> params)
    {
        return table(filterRows(listProductRows(), params));
    }

    public TableDataInfo listStocks(@RequestParam Map<String, String> params)
    {
        return table(filterRows(listStockRows(), params));
    }

    public TableDataInfo listTraces(@RequestParam Map<String, String> params)
    {
        return table(filterRows(listTraceRows(), params));
    }

    public TableDataInfo listSuppliers(@RequestParam Map<String, String> params)
    {
        return table(filterRows(listSupplierRows(), params));
    }

    public TableDataInfo listSettlements(@RequestParam Map<String, String> params)
    {
        return table(filterRows(listSettlementRows(), params));
    }

    public AjaxResult updateOrder(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        if (!exists("SELECT COUNT(1) FROM zheagri_order.za_order WHERE order_id = ? AND is_deleted = 0", id))
        {
            return AjaxResult.error("订单不存在");
        }
        databaseExecutor.update("UPDATE zheagri_order.za_order SET order_status = ?, update_time = NOW() WHERE order_id = ? AND is_deleted = 0", orderStatusCode(body == null ? null : body.get("orderStatus")), id);
        return AjaxResult.success("订单更新成功", firstById(listOrdersRows(), id));
    }

    public AjaxResult updateProduct(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        if (!exists("SELECT COUNT(1) FROM zheagri_product.za_product WHERE product_id = ? AND is_deleted = 0", id))
        {
            return AjaxResult.error("商品不存在");
        }
        databaseExecutor.update("UPDATE zheagri_product.za_product SET status = ?, update_time = NOW() WHERE product_id = ? AND is_deleted = 0", productStatusCode(body == null ? null : body.get("status")), id);
        return AjaxResult.success("商品更新成功", firstById(listProductRows(), id));
    }

    public AjaxResult updateSupplier(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        if (!exists("SELECT COUNT(1) FROM zheagri_supplier.za_seller WHERE seller_id = ? AND is_deleted = 0", id))
        {
            return AjaxResult.error("卖家不存在");
        }
        String status = body == null ? "" : text(body.get("status"));
        databaseExecutor.update("UPDATE zheagri_supplier.za_seller SET audit_status = ?, status = ?, update_time = NOW() WHERE seller_id = ? AND is_deleted = 0",
                "待审核".equals(status) ? "0" : "1",
                "停用".equals(status) ? "1" : "0",
                id);
        return AjaxResult.success("卖家更新成功", firstById(listSupplierRows(), id));
    }

    public AjaxResult reviewSettlement(@PathVariable Long id)
    {
        if (!exists("SELECT COUNT(1) FROM zheagri_settlement.za_settlement_bill WHERE bill_id = ? AND is_deleted = 0", id))
        {
            return AjaxResult.error("结算单不存在");
        }
        databaseExecutor.update("UPDATE zheagri_settlement.za_settlement_bill SET bill_status = '1', update_time = NOW() WHERE bill_id = ?", id);
        return AjaxResult.success("结算单已复核", firstById(listSettlementRows(), id));
    }

    private List<Map<String, Object>> listOrdersRows()
    {
        return databaseExecutor.queryForList("""
                SELECT o.order_id AS id,
                       o.order_no AS orderNo,
                       o.receiver_name AS buyer,
                       COALESCE(GROUP_CONCAT(oi.product_name ORDER BY oi.order_item_id SEPARATOR '、'), '多商品订单') AS product,
                       o.pay_amount AS amount,
                       CASE o.pay_status WHEN '1' THEN '已支付' WHEN '2' THEN '已退款' ELSE '待支付' END AS payStatus,
                       CASE o.order_status WHEN '0' THEN '待付款' WHEN '1' THEN '待发货' WHEN '2' THEN '配送中' WHEN '3' THEN '已完成' ELSE '已关闭' END AS orderStatus,
                       DATE_FORMAT(o.create_time, '%Y-%m-%d %H:%i:%s') AS createTime
                FROM zheagri_order.za_order o
                LEFT JOIN zheagri_order.za_order_item oi ON oi.order_id = o.order_id AND oi.is_deleted = 0
                WHERE o.is_deleted = 0
                GROUP BY o.order_id, o.order_no, o.receiver_name, o.pay_amount, o.pay_status, o.order_status, o.create_time
                ORDER BY o.create_time DESC, o.order_id DESC
                """);
    }

    private List<Map<String, Object>> listProductRows()
    {
        return databaseExecutor.queryForList("""
                SELECT p.product_id AS id,
                       p.product_name AS productName,
                       CONCAT(p.origin_city, p.origin_district) AS origin,
                       COALESCE(NULLIF(s.shop_name, ''), CONCAT('卖家', p.seller_id)) AS sellerName,
                       COALESCE(NULLIF(c.category_name, ''), '农产品') AS category,
                       p.min_price AS price,
                       COALESCE(i.stock_qty, 0) AS stock,
                       CASE p.status WHEN '1' THEN '上架' WHEN '2' THEN '下架' ELSE '草稿' END AS status
                FROM zheagri_product.za_product p
                LEFT JOIN zheagri_supplier.za_seller s ON s.seller_id = p.seller_id AND s.is_deleted = 0
                LEFT JOIN zheagri_product.za_product_category c ON c.category_id = p.category_id AND c.is_deleted = 0
                LEFT JOIN zheagri_stock.za_inventory i ON i.product_id = p.product_id AND i.is_deleted = 0
                WHERE p.is_deleted = 0
                ORDER BY p.update_time DESC, p.product_id DESC
                """);
    }

    private List<Map<String, Object>> listStockRows()
    {
        return databaseExecutor.queryForList("""
                SELECT i.inventory_id AS id,
                       COALESCE(NULLIF(s.sku_name, ''), CONCAT('SKU-', i.sku_id)) AS skuName,
                       i.warehouse_name AS warehouse,
                       i.stock_qty AS quantity,
                       i.warning_qty AS safetyStock,
                       GREATEST(i.stock_qty - i.locked_qty, 0) AS turnover,
                       CASE WHEN i.stock_qty <= i.warning_qty THEN '预警' ELSE '正常' END AS status
                FROM zheagri_stock.za_inventory i
                LEFT JOIN zheagri_product.za_product_sku s ON s.sku_id = i.sku_id AND s.is_deleted = 0
                WHERE i.is_deleted = 0
                ORDER BY i.update_time DESC
                """);
    }

    private List<Map<String, Object>> listTraceRows()
    {
        return databaseExecutor.queryForList("""
                SELECT t.trace_batch_id AS id,
                       t.trace_code AS traceCode,
                       p.product_name AS productName,
                       CONCAT(p.origin_city, p.origin_district) AS origin,
                       t.batch_no AS batchNo,
                       IF(COUNT(n.trace_node_id) > 0, '已检测', '待复核') AS checkStatus,
                       CASE t.status WHEN '1' THEN '停用' ELSE '可追溯' END AS status
                FROM zheagri_trace.za_trace_batch t
                LEFT JOIN zheagri_product.za_product p ON p.product_id = t.product_id AND p.is_deleted = 0
                LEFT JOIN zheagri_trace.za_trace_node n ON n.trace_batch_id = t.trace_batch_id AND n.is_deleted = 0
                WHERE t.is_deleted = 0
                GROUP BY t.trace_batch_id, t.trace_code, p.product_name, p.origin_city, p.origin_district, t.batch_no, t.status
                ORDER BY t.update_time DESC
                """);
    }

    private List<Map<String, Object>> listSupplierRows()
    {
        return databaseExecutor.queryForList("""
                SELECT seller_id AS id,
                       shop_name AS supplierName,
                       city,
                       contact_name AS contact,
                       contact_phone AS phone,
                       CASE seller_type WHEN '0' THEN '农户' WHEN '1' THEN '合作社' ELSE '企业' END AS level,
                       CASE WHEN audit_status = '0' THEN '待审核' WHEN status = '1' THEN '停用' ELSE '正常' END AS status
                FROM zheagri_supplier.za_seller
                WHERE is_deleted = 0
                ORDER BY update_time DESC, seller_id DESC
                """);
    }

    private List<Map<String, Object>> listSettlementRows()
    {
        return databaseExecutor.queryForList("""
                SELECT b.bill_id AS id,
                       b.bill_no AS billNo,
                       COALESCE(NULLIF(s.shop_name, ''), CONCAT('卖家', b.seller_id)) AS supplierName,
                       b.settlement_period AS period,
                       b.settlement_amount AS payable,
                       b.commission_amount AS commission,
                       CASE b.bill_status WHEN '1' THEN '已结算' WHEN '2' THEN '复核中' ELSE '待结算' END AS status
                FROM zheagri_settlement.za_settlement_bill b
                LEFT JOIN zheagri_supplier.za_seller s ON s.seller_id = b.seller_id AND s.is_deleted = 0
                WHERE b.is_deleted = 0
                ORDER BY b.update_time DESC, b.bill_id DESC
                """);
    }

    private Map<String, Object> firstById(List<Map<String, Object>> rows, Long id)
    {
        return rows.stream().filter(item -> longValue(item.get("id"), -1L) == id).findFirst().orElse(null);
    }

    private long count(String sql)
    {
        Long count = databaseExecutor.queryForObject(sql, Long.class);
        return count == null ? 0L : count;
    }

    private String orderStatusCode(Object value)
    {
        String status = text(value);
        if ("待发货".equals(status) || "1".equals(status))
        {
            return "1";
        }
        if ("配送中".equals(status) || "已发货".equals(status) || "2".equals(status))
        {
            return "2";
        }
        if ("已完成".equals(status) || "3".equals(status))
        {
            return "3";
        }
        if ("已关闭".equals(status) || "4".equals(status))
        {
            return "4";
        }
        return "0";
    }

    private String productStatusCode(Object value)
    {
        String status = text(value);
        if ("上架".equals(status) || "1".equals(status))
        {
            return "1";
        }
        if ("下架".equals(status) || "2".equals(status))
        {
            return "2";
        }
        return "0";
    }

    private Map<String, Object> item(Object... values)
    {
        Map<String, Object> data = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i += 2)
        {
            data.put(String.valueOf(values[i]), values[i + 1]);
        }
        return data;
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
