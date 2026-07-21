package com.zheagri.adminbff.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.adminbff.persistence.DatabaseExecutor;
import com.zheagri.adminbff.persistence.SqlParameterBuilder;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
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
import com.zheagri.adminbff.service.serviceinterface.AdminConsoleService;

@Service
public class AdminConsoleServiceImpl implements AdminConsoleService
{
    private final DatabaseExecutor databaseExecutor;

    public AdminConsoleServiceImpl(DatabaseExecutor databaseExecutor)
    {
        this.databaseExecutor = databaseExecutor;
    }

    public AjaxResult dashboard()
    {
        Map<String, Object> data = new LinkedHashMap<>();
        long pendingOrders = count("SELECT COUNT(1) FROM zheagri_order.za_order WHERE is_deleted = 0 AND order_status IN ('0', '1')");
        long warningStocks = count("SELECT COUNT(1) FROM zheagri_stock.za_inventory WHERE is_deleted = 0 AND stock_qty <= warning_qty");
        long waitingSellers = count("SELECT COUNT(1) FROM zheagri_supplier.za_seller WHERE is_deleted = 0 AND audit_status = '0'");
        long pendingSettlements = count("SELECT COUNT(1) FROM zheagri_settlement.za_settlement_bill WHERE is_deleted = 0 AND bill_status IN ('0', '2')");
        data.put("metrics", Arrays.asList(
                metric("今日成交额", "￥" + decimal("SELECT COALESCE(SUM(sales_amount), 0) FROM zheagri_statistics.za_daily_sales_stat WHERE is_deleted = 0 AND stat_date = CURDATE()"), "+实时", "green", "Money"),
                metric("待处理订单", String.valueOf(pendingOrders), "待跟进", "blue", "Tickets"),
                metric("上架商品", String.valueOf(count("SELECT COUNT(1) FROM zheagri_product.za_product WHERE is_deleted = 0 AND status = '1'")), "可售", "orange", "Goods"),
                metric("活跃卖家", String.valueOf(count("SELECT COUNT(1) FROM zheagri_supplier.za_seller WHERE is_deleted = 0 AND status = '0'")), "经营中", "purple", "Shop")
        ));
        data.put("todos", Arrays.asList(
                item("title", "待发货订单", "count", pendingOrders, "icon", "Tickets"),
                item("title", "库存预警商品", "count", warningStocks, "icon", "Warning"),
                item("title", "卖家待审核", "count", waitingSellers, "icon", "UserFilled"),
                item("title", "结算待复核", "count", pendingSettlements, "icon", "Wallet")
        ));
        data.put("recentOrders", recentOrders());
        return AjaxResult.success(data);
    }


    public AjaxResult moduleMetrics(String module)
    {
        List<Map<String, Object>> rows = switch (text(module)) {
            case "product" -> productMetrics();
            case "stock" -> stockMetrics();
            case "trace" -> traceMetrics();
            case "order" -> orderMetrics();
            case "logistics" -> logisticsMetrics();
            case "settlement" -> settlementMetrics();
            case "supplier" -> supplierMetrics();
            case "marketing" -> marketingMetrics();
            case "system", "user", "role" -> systemMetrics();
            default -> List.of();
        };
        return AjaxResult.success(rows);
    }

    public AjaxResult roles()
    {
        List<Map<String, Object>> rows = databaseExecutor.queryForList("""
                SELECT r.role_name AS name,
                       COUNT(DISTINCT a.account_id) AS count,
                       COALESCE((
                           SELECT GROUP_CONCAT(DISTINCT p.permission_code ORDER BY p.permission_code SEPARATOR ',')
                           FROM zheagri_account.za_role_permission rp
                           LEFT JOIN zheagri_account.za_permission p ON p.permission_id = rp.permission_id AND p.is_deleted = 0
                           WHERE rp.role_id = r.role_id AND rp.is_deleted = 0
                       ), '') AS permissions
                FROM zheagri_account.za_role r
                LEFT JOIN zheagri_account.za_account_role ar ON ar.role_id = r.role_id AND ar.is_deleted = 0
                LEFT JOIN zheagri_account.za_account a ON a.account_id = ar.account_id AND a.is_deleted = 0
                WHERE r.is_deleted = 0
                GROUP BY r.role_id, r.role_name
                ORDER BY r.sort ASC, r.role_id ASC
                """);
        rows.forEach(row -> row.put("permissions", text(row.get("permissions")).isBlank() ? List.of() : Arrays.asList(text(row.get("permissions")).split(","))));
        return AjaxResult.success(rows);
    }

    public TableDataInfo listUsers(@RequestParam Map<String, String> params)
    {
        return table(filterRows(userRows(), params));
    }

    public AjaxResult createUser(@RequestBody Map<String, Object> body)
    {
        Map<String, Object> data = body == null ? Map.of() : body;
        long id = insert("""
                INSERT INTO zheagri_account.za_account (username, password, phone, email, nickname, account_type, status, remark, create_time, update_time, is_deleted)
                VALUES (?, '$2a$10$demoPassword', ?, ?, ?, ?, '0', ?, NOW(), NOW(), 0)
                """, ps -> {
            ps.setString(1, text(data.getOrDefault("username", "user" + System.currentTimeMillis())));
            ps.setString(2, text(data.getOrDefault("phone", "")));
            ps.setString(3, text(data.getOrDefault("email", "")));
            ps.setString(4, text(data.getOrDefault("name", data.getOrDefault("nickname", ""))));
            ps.setString(5, accountTypeCode(data.get("role")));
            ps.setString(6, text(data.getOrDefault("dept", "")));
        });
        Long roleId = findRoleId(data.get("role"));
        if (roleId != null)
        {
            databaseExecutor.update("INSERT INTO zheagri_account.za_account_role (account_id, role_id, create_time, update_time, is_deleted) VALUES (?, ?, NOW(), NOW(), 0)", id, roleId);
        }
        return AjaxResult.success("用户创建成功", firstUser(id));
    }

    public AjaxResult updateUser(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        if (!exists("SELECT COUNT(1) FROM zheagri_account.za_account WHERE account_id = ? AND is_deleted = 0", id))
        {
            return AjaxResult.error("用户不存在");
        }
        Map<String, Object> data = body == null ? Map.of() : body;
        databaseExecutor.update("""
                UPDATE zheagri_account.za_account
                SET nickname = COALESCE(NULLIF(?, ''), nickname),
                    phone = COALESCE(NULLIF(?, ''), phone),
                    email = COALESCE(NULLIF(?, ''), email),
                    status = ?,
                    update_time = NOW()
                WHERE account_id = ? AND is_deleted = 0
                """,
                text(data.getOrDefault("name", data.getOrDefault("nickname", ""))),
                text(data.getOrDefault("phone", "")),
                text(data.getOrDefault("email", "")),
                "停用".equals(text(data.get("status"))) ? "1" : "0",
                id);
        return AjaxResult.success("用户更新成功", firstUser(id));
    }

    public AjaxResult removeUser(@PathVariable Long id)
    {
        if (!exists("SELECT COUNT(1) FROM zheagri_account.za_account WHERE account_id = ? AND is_deleted = 0", id))
        {
            return AjaxResult.error("用户不存在");
        }
        databaseExecutor.update("UPDATE zheagri_account.za_account SET is_deleted = 1, update_time = NOW() WHERE account_id = ?", id);
        return AjaxResult.success("用户删除成功");
    }

    private List<Map<String, Object>> userRows()
    {
        return databaseExecutor.queryForList("""
                SELECT a.account_id AS id,
                       COALESCE(NULLIF(a.nickname, ''), a.username) AS name,
                       a.username AS username,
                       COALESCE(r.role_name, CASE a.account_type WHEN '0' THEN '管理员' WHEN '2' THEN '卖家' ELSE '用户' END) AS role,
                       CASE a.account_type WHEN '0' THEN '平台运营中心' WHEN '2' THEN '卖家服务组' ELSE '用户服务组' END AS dept,
                       CASE a.status WHEN '1' THEN '停用' ELSE '正常' END AS status,
                       DATE_FORMAT(a.create_time, '%Y-%m-%d %H:%i:%s') AS createTime,
                       DATE_FORMAT(a.update_time, '%Y-%m-%d %H:%i:%s') AS updateTime
                FROM zheagri_account.za_account a
                LEFT JOIN (
                    SELECT account_id, MIN(role_id) AS role_id
                    FROM zheagri_account.za_account_role
                    WHERE is_deleted = 0
                    GROUP BY account_id
                ) ar ON ar.account_id = a.account_id
                LEFT JOIN zheagri_account.za_role r ON r.role_id = ar.role_id AND r.is_deleted = 0
                WHERE a.is_deleted = 0
                ORDER BY a.update_time DESC, a.account_id DESC
                """);
    }

    private Map<String, Object> firstUser(Long id)
    {
        return first("""
                SELECT a.account_id AS id,
                       COALESCE(NULLIF(a.nickname, ''), a.username) AS name,
                       a.username AS username,
                       COALESCE(r.role_name, CASE a.account_type WHEN '0' THEN '管理员' WHEN '2' THEN '卖家' ELSE '用户' END) AS role,
                       CASE a.account_type WHEN '0' THEN '平台运营中心' WHEN '2' THEN '卖家服务组' ELSE '用户服务组' END AS dept,
                       CASE a.status WHEN '1' THEN '停用' ELSE '正常' END AS status,
                       DATE_FORMAT(a.create_time, '%Y-%m-%d %H:%i:%s') AS createTime,
                       DATE_FORMAT(a.update_time, '%Y-%m-%d %H:%i:%s') AS updateTime
                FROM zheagri_account.za_account a
                LEFT JOIN (
                    SELECT account_id, MIN(role_id) AS role_id
                    FROM zheagri_account.za_account_role
                    WHERE is_deleted = 0
                    GROUP BY account_id
                ) ar ON ar.account_id = a.account_id
                LEFT JOIN zheagri_account.za_role r ON r.role_id = ar.role_id AND r.is_deleted = 0
                WHERE a.account_id = ? AND a.is_deleted = 0
                """, id);
    }

    private List<Map<String, Object>> recentOrders()
    {
        return databaseExecutor.queryForList("""
                SELECT o.order_no AS id,
                       COALESCE(GROUP_CONCAT(oi.product_name ORDER BY oi.order_item_id SEPARATOR '、'), '多商品订单') AS product,
                       o.receiver_name AS buyer,
                       CONCAT('￥', FORMAT(o.pay_amount, 2)) AS amount,
                       CASE o.order_status WHEN '0' THEN '待付款' WHEN '1' THEN '待发货' WHEN '2' THEN '配送中' WHEN '3' THEN '已完成' ELSE '已关闭' END AS status
                FROM zheagri_order.za_order o
                LEFT JOIN zheagri_order.za_order_item oi ON oi.order_id = o.order_id AND oi.is_deleted = 0
                WHERE o.is_deleted = 0
                GROUP BY o.order_id, o.order_no, o.receiver_name, o.pay_amount, o.order_status
                ORDER BY o.create_time DESC
                LIMIT 5
                """);
    }


    private List<Map<String, Object>> productMetrics()
    {
        return Arrays.asList(
                metric("商品总量", String.valueOf(count("SELECT COUNT(1) FROM zheagri_product.za_product WHERE is_deleted = 0")), "MySQL实时统计", "blue", "Goods"),
                metric("上架商品", String.valueOf(count("SELECT COUNT(1) FROM zheagri_product.za_product WHERE is_deleted = 0 AND status = '1'")), "status=1", "green", "CircleCheck"),
                metric("今日新增", String.valueOf(count("SELECT COUNT(1) FROM zheagri_product.za_product WHERE is_deleted = 0 AND DATE(create_time) = CURDATE()")), "create_time", "purple", "Plus"),
                metric("审核待处理", String.valueOf(count("SELECT COUNT(1) FROM zheagri_product.za_product WHERE is_deleted = 0 AND audit_status = '0'")), "audit_status=0", "orange", "DocumentChecked")
        );
    }

    private List<Map<String, Object>> stockMetrics()
    {
        return Arrays.asList(
                metric("库存总量", whole(decimal("SELECT COALESCE(SUM(stock_qty), 0) FROM zheagri_stock.za_inventory WHERE is_deleted = 0")), "stock_qty", "green", "Box"),
                metric("预警 SKU", String.valueOf(count("SELECT COUNT(1) FROM zheagri_stock.za_inventory WHERE is_deleted = 0 AND stock_qty <= warning_qty")), "stock_qty<=warning_qty", "orange", "Warning"),
                metric("仓库数量", String.valueOf(count("SELECT COUNT(DISTINCT warehouse_name) FROM zheagri_stock.za_inventory WHERE is_deleted = 0 AND warehouse_name IS NOT NULL AND warehouse_name <> ''")), "warehouse_name", "blue", "OfficeBuilding"),
                metric("锁定库存", whole(decimal("SELECT COALESCE(SUM(locked_qty), 0) FROM zheagri_stock.za_inventory WHERE is_deleted = 0")), "locked_qty", "purple", "Lock")
        );
    }

    private List<Map<String, Object>> traceMetrics()
    {
        return Arrays.asList(
                metric("溯源码", String.valueOf(count("SELECT COUNT(1) FROM zheagri_trace.za_trace_batch WHERE is_deleted = 0")), "trace_batch", "green", "LocationInformation"),
                metric("可追溯批次", String.valueOf(count("SELECT COUNT(1) FROM zheagri_trace.za_trace_batch WHERE is_deleted = 0 AND status = '0'")), "status=0", "blue", "CircleCheck"),
                metric("待复核批次", String.valueOf(count("SELECT COUNT(1) FROM zheagri_trace.za_trace_batch WHERE is_deleted = 0 AND status <> '0'")), "status<>0", "orange", "DocumentChecked"),
                metric("关联商品", String.valueOf(count("SELECT COUNT(DISTINCT product_id) FROM zheagri_trace.za_trace_batch WHERE is_deleted = 0 AND product_id > 0")), "product_id", "purple", "Goods")
        );
    }

    private List<Map<String, Object>> orderMetrics()
    {
        return Arrays.asList(
                metric("订单总量", String.valueOf(count("SELECT COUNT(1) FROM zheagri_order.za_order WHERE is_deleted = 0")), "order_count", "blue", "Tickets"),
                metric("待发货", String.valueOf(count("SELECT COUNT(1) FROM zheagri_order.za_order WHERE is_deleted = 0 AND order_status = '1'")), "order_status=1", "orange", "Box"),
                metric("待付款", String.valueOf(count("SELECT COUNT(1) FROM zheagri_order.za_order WHERE is_deleted = 0 AND pay_status = '0'")), "pay_status=0", "purple", "Wallet"),
                metric("成交额", compactMoney(decimal("SELECT COALESCE(SUM(pay_amount), 0) FROM zheagri_order.za_order WHERE is_deleted = 0 AND pay_status = '1'")), "paid_amount", "green", "Money")
        );
    }

    private List<Map<String, Object>> logisticsMetrics()
    {
        return Arrays.asList(
                metric("待揽收", String.valueOf(count("SELECT COUNT(1) FROM zheagri_logistics.za_logistics WHERE is_deleted = 0 AND status = '0'")), "status=0", "orange", "Box"),
                metric("运输中", String.valueOf(count("SELECT COUNT(1) FROM zheagri_logistics.za_logistics WHERE is_deleted = 0 AND status = '1'")), "status=1", "blue", "Van"),
                metric("已签收", String.valueOf(count("SELECT COUNT(1) FROM zheagri_logistics.za_logistics WHERE is_deleted = 0 AND status = '2'")), "status=2", "green", "CircleCheck"),
                metric("冷链配送", String.valueOf(count("SELECT COUNT(1) FROM zheagri_logistics.za_logistics WHERE is_deleted = 0 AND cold_chain = '1'")), "cold_chain=1", "purple", "ColdDrink")
        );
    }

    private List<Map<String, Object>> settlementMetrics()
    {
        return Arrays.asList(
                metric("待结算金额", compactMoney(decimal("SELECT COALESCE(SUM(settlement_amount), 0) FROM zheagri_settlement.za_settlement_bill WHERE is_deleted = 0 AND bill_status = '0'")), "bill_status=0", "orange", "Wallet"),
                metric("已结算金额", compactMoney(decimal("SELECT COALESCE(SUM(settlement_amount), 0) FROM zheagri_settlement.za_settlement_bill WHERE is_deleted = 0 AND bill_status = '1'")), "bill_status=1", "green", "Money"),
                metric("复核账单", String.valueOf(count("SELECT COUNT(1) FROM zheagri_settlement.za_settlement_bill WHERE is_deleted = 0 AND bill_status = '2'")), "bill_status=2", "blue", "DocumentChecked"),
                metric("平台佣金", compactMoney(decimal("SELECT COALESCE(SUM(commission_amount), 0) FROM zheagri_settlement.za_settlement_bill WHERE is_deleted = 0")), "commission_amount", "purple", "Coin")
        );
    }

    private List<Map<String, Object>> supplierMetrics()
    {
        return Arrays.asList(
                metric("入驻卖家", String.valueOf(count("SELECT COUNT(1) FROM zheagri_supplier.za_seller WHERE is_deleted = 0")), "seller_count", "green", "Shop"),
                metric("待审核", String.valueOf(count("SELECT COUNT(1) FROM zheagri_supplier.za_seller WHERE is_deleted = 0 AND audit_status = '0'")), "audit_status=0", "orange", "DocumentChecked"),
                metric("农户卖家", String.valueOf(count("SELECT COUNT(1) FROM zheagri_supplier.za_seller WHERE is_deleted = 0 AND seller_type = '0'")), "seller_type=0", "blue", "UserFilled"),
                metric("覆盖城市", String.valueOf(count("SELECT COUNT(DISTINCT city) FROM zheagri_supplier.za_seller WHERE is_deleted = 0 AND city IS NOT NULL AND city <> ''")), "city", "purple", "MapLocation")
        );
    }

    private List<Map<String, Object>> marketingMetrics()
    {
        return Arrays.asList(
                metric("活动中", String.valueOf(count("SELECT COUNT(1) FROM zheagri_marketing.za_coupon WHERE is_deleted = 0 AND status <> '1' AND NOW() BETWEEN start_time AND end_time")), "time_window", "green", "Present"),
                metric("投放预算", compactMoney(decimal("SELECT COALESCE(SUM(face_value * GREATEST(total_qty, 1)), 0) FROM zheagri_marketing.za_coupon WHERE is_deleted = 0")), "face_value*total_qty", "blue", "Money"),
                metric("优惠券核销", whole(decimal("SELECT COALESCE(SUM(used_qty), 0) FROM zheagri_marketing.za_coupon WHERE is_deleted = 0")), "used_qty", "orange", "Ticket"),
                metric("待开始", String.valueOf(count("SELECT COUNT(1) FROM zheagri_marketing.za_coupon WHERE is_deleted = 0 AND status <> '1' AND NOW() < start_time")), "start_time", "purple", "Timer")
        );
    }

    private List<Map<String, Object>> systemMetrics()
    {
        return Arrays.asList(
                metric("用户总数", String.valueOf(count("SELECT COUNT(1) FROM zheagri_account.za_account WHERE is_deleted = 0")), "account_count", "blue", "User"),
                metric("正常用户", String.valueOf(count("SELECT COUNT(1) FROM zheagri_account.za_account WHERE is_deleted = 0 AND status = '0'")), "status=0", "green", "CircleCheck"),
                metric("停用用户", String.valueOf(count("SELECT COUNT(1) FROM zheagri_account.za_account WHERE is_deleted = 0 AND status = '1'")), "status=1", "orange", "CircleClose"),
                metric("角色数量", String.valueOf(count("SELECT COUNT(1) FROM zheagri_account.za_role WHERE is_deleted = 0")), "role_count", "purple", "Key")
        );
    }

    private String compactMoney(BigDecimal value)
    {
        BigDecimal safeValue = value == null ? BigDecimal.ZERO : value;
        if (safeValue.abs().compareTo(BigDecimal.valueOf(10000)) >= 0)
        {
            return "￥" + safeValue.divide(BigDecimal.valueOf(10000), 1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + "万";
        }
        return "￥" + safeValue.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String whole(BigDecimal value)
    {
        return (value == null ? BigDecimal.ZERO : value).setScale(0, RoundingMode.DOWN).toPlainString();
    }

    private Map<String, Object> metric(String label, String value, String trend, String tone, String icon)
    {
        return item("label", label, "value", value, "trend", trend, "tone", tone, "icon", icon);
    }

    private long count(String sql)
    {
        Long count = databaseExecutor.queryForObject(sql, Long.class);
        return count == null ? 0L : count;
    }

    private BigDecimal decimal(String sql)
    {
        BigDecimal value = databaseExecutor.queryForObject(sql, BigDecimal.class);
        return value == null ? BigDecimal.ZERO : value;
    }

    private String accountTypeCode(Object role)
    {
        String text = text(role);
        if (text.contains("管理") || "ADMIN".equalsIgnoreCase(text))
        {
            return "0";
        }
        if (text.contains("卖家") || text.contains("农户") || "SELLER".equalsIgnoreCase(text))
        {
            return "2";
        }
        return "1";
    }

    private Long findRoleId(Object role)
    {
        String code = accountTypeCode(role);
        List<Long> rows = databaseExecutor.queryForList("SELECT role_id FROM zheagri_account.za_role WHERE role_type = ? AND is_deleted = 0 ORDER BY sort LIMIT 1", Long.class, code);
        return rows.isEmpty() ? null : rows.get(0);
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
