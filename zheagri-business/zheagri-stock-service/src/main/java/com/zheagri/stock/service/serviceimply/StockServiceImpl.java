package com.zheagri.stock.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.stock.mapper.InventoryMapper;
import com.zheagri.stock.persistence.DatabaseExecutor;
import com.zheagri.stock.persistence.SqlParameterBuilder;
import com.zheagri.stock.service.serviceinterface.StockService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class StockServiceImpl implements StockService
{
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private final DatabaseExecutor databaseExecutor;
    private final InventoryMapper inventoryMapper;

    public StockServiceImpl(DatabaseExecutor databaseExecutor, InventoryMapper inventoryMapper)
    {
        this.databaseExecutor = databaseExecutor;
        this.inventoryMapper = inventoryMapper;
    }

    @Override
    public TableDataInfo list(Map<String, String> params)
    {
        Map<String, String> filters = params == null ? Map.of() : params;
        int pageNum = positiveInt(filters.get("pageNum"), 1);
        int pageSize = boundedInt(filters.get("pageSize"), DEFAULT_PAGE_SIZE, 1, MAX_PAGE_SIZE);
        long offset = (long) (pageNum - 1) * pageSize;
        long total = valueOrZero(inventoryMapper.countInventoryList(filters));
        List<Map<String, Object>> rows = total == 0 ? List.of() : inventoryMapper.selectInventoryList(filters, offset, pageSize);
        return table(rows, total);
    }

    @Override
    public AjaxResult detail(Long id)
    {
        Map<String, Object> row = detailRow(id);
        return row == null ? AjaxResult.error("Inventory not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(Map<String, Object> body)
    {
        Map<String, Object> data = body == null ? Map.of() : body;
        long id = insert("""
                INSERT INTO za_inventory (product_id, sku_id, seller_id, batch_no, stock_qty, locked_qty, warning_qty, warehouse_name, create_time, update_time, is_deleted)
                VALUES (?, ?, ?, ?, ?, 0, ?, ?, NOW(), NOW(), 0)
                """, ps -> {
            ps.setLong(1, longValue(data.get("productId"), 1L));
            ps.setLong(2, longValue(data.get("skuId"), 1L));
            ps.setLong(3, longValue(data.get("sellerId"), 1L));
            ps.setString(4, text(data.getOrDefault("batchNo", "")));
            ps.setInt(5, intValue(data.get("quantity"), 0));
            ps.setInt(6, intValue(data.get("safetyStock"), 0));
            ps.setString(7, text(data.getOrDefault("warehouse", "default warehouse")));
        });
        return AjaxResult.success("Inventory created", detailRow(id));
    }

    @Override
    public AjaxResult update(Long id, Map<String, Object> body)
    {
        Map<String, Object> current = detailRow(id);
        if (current == null)
        {
            return AjaxResult.error("Inventory not found");
        }
        Map<String, Object> data = body == null ? Map.of() : body;
        databaseExecutor.update("""
                UPDATE za_inventory
                SET stock_qty = ?, warning_qty = ?, warehouse_name = ?, update_time = NOW()
                WHERE inventory_id = ? AND is_deleted = 0
                """,
                intValue(data.get("quantity"), intValue(current.get("quantity"), 0)),
                intValue(data.get("safetyStock"), intValue(current.get("safetyStock"), 0)),
                text(data.getOrDefault("warehouse", current.get("warehouse"))),
                id);
        return AjaxResult.success("Inventory updated", detailRow(id));
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (detailRow(id) == null)
        {
            return AjaxResult.error("Inventory not found");
        }
        databaseExecutor.update("UPDATE za_inventory SET is_deleted = 1, update_time = NOW() WHERE inventory_id = ?", id);
        return AjaxResult.success("Inventory removed");
    }

    private Map<String, Object> detailRow(Long id)
    {
        return id == null ? null : inventoryMapper.selectInventoryDetail(id);
    }

    private TableDataInfo table(List<Map<String, Object>> rows, long total)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(total);
        return data;
    }

    private long insert(String sql, SqlSetter setter)
    {
        SqlParameterBuilder params = new SqlParameterBuilder();
        setter.set(params);
        return databaseExecutor.insert(sql, params.toArray());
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

    private int positiveInt(String value, int fallback)
    {
        int parsed = intValue(value, fallback);
        return parsed > 0 ? parsed : fallback;
    }

    private int boundedInt(String value, int fallback, int min, int max)
    {
        int parsed = intValue(value, fallback);
        if (parsed < min)
        {
            return min;
        }
        return Math.min(parsed, max);
    }

    private long valueOrZero(Long value)
    {
        return value == null ? 0L : value;
    }

    private BigDecimal decimalValue(Object value, BigDecimal fallback)
    {
        try
        {
            String text = text(value);
            return text.isBlank() ? fallback : new BigDecimal(text.replace("¥", "").replace(",", ""));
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
