package com.zheagri.product.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.persistence.DatabaseExecutor;
import com.zheagri.product.service.serviceinterface.ProductService;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl implements ProductService
{
    private static final String DEFAULT_IMAGE = "https://mecknc.widen.net/content/pheuhm2x0w/jpeg/farmers-market-seasonal-vegetables.jpeg?w=960&h=540&crop=yes&position=c&color=ffffffff&quality=86&u=rh7mcq";

    private final DatabaseExecutor databaseExecutor;

    public ProductServiceImpl(DatabaseExecutor databaseExecutor)
    {
        this.databaseExecutor = databaseExecutor;
    }

    public TableDataInfo list(Map<String, String> params)
    {
        List<Map<String, Object>> rows = selectProducts().stream()
                .filter(item -> matches(item, params))
                .toList();
        return table(rows);
    }

    public TableDataInfo listFarmerProducts(Map<String, String> params)
    {
        List<Map<String, Object>> rows = selectProducts().stream()
                .filter(item -> "农户发布".equals(String.valueOf(item.get("sourceType"))) || truthy(item.get("isFarmerProduct")))
                .filter(item -> matches(item, params))
                .toList();
        return table(rows);
    }

    public AjaxResult categories()
    {
        try
        {
            List<String> rows = databaseExecutor.queryForList("select category_name from za_product_category where is_deleted = 0 and status = '0' order by sort, category_id", String.class);
            return AjaxResult.success(rows);
        }
        catch (RuntimeException e)
        {
            return AjaxResult.success(Arrays.asList("鲜果", "茶叶", "坚果", "粮油", "蔬菜"));
        }
    }

    public AjaxResult detail(Long id)
    {
        return selectProducts().stream()
                .filter(item -> String.valueOf(id).equals(String.valueOf(item.get("id"))))
                .findFirst()
                .map(AjaxResult::success)
                .orElseGet(() -> AjaxResult.error("商品不存在"));
    }

    public AjaxResult publishByFarmer(Map<String, Object> body)
    {
        return createProduct(body, true);
    }

    public AjaxResult updateByFarmer(Long id, Map<String, Object> body)
    {
        Map<String, Object> old = detailMap(id);
        if (old == null)
        {
            return AjaxResult.error("商品不存在");
        }

        Map<String, Object> data = body == null ? Map.of() : body;
        String categoryName = text(pick(data, "category", old.get("category")));
        long categoryId = ensureCategory(categoryName.isBlank() ? "鲜果" : categoryName);
        String image = imageUrl(pick(data, "image", old.get("image")));
        BigDecimal price = number(pick(data, "price", old.get("price")));
        BigDecimal marketPrice = number(pick(data, "marketPrice", old.get("marketPrice")));
        if (BigDecimal.ZERO.compareTo(marketPrice) == 0)
        {
            marketPrice = price.add(BigDecimal.valueOf(20));
        }
        String origin = text(pick(data, "origin", old.get("origin")));
        String unit = text(pick(data, "unit", old.get("unit")));
        if (unit.isBlank())
        {
            unit = text(old.get("unit")).isBlank() ? "件" : text(old.get("unit"));
        }

        databaseExecutor.update("""
                update za_product
                   set product_name=?,
                       category_id=?,
                       subtitle=?,
                       main_image=?,
                       origin_city=?,
                       origin_district=?,
                       origin_detail=?,
                       unit=?,
                       min_price=?,
                       max_price=?,
                       status='0',
                       audit_status='0',
                       remark=?,
                       update_time=now()
                 where product_id=? and is_deleted=0
                """,
                pick(data, "productName", old.get("productName")),
                categoryId,
                pick(data, "description", old.get("description")),
                image,
                originCity(origin),
                originDistrict(origin),
                origin,
                unit,
                price,
                marketPrice,
                remarkFor(data, "农户发布"),
                id);

        int skuRows = databaseExecutor.update("""
                update za_product_sku
                   set sku_name=?,
                       image_url=?,
                       price=?,
                       market_price=?,
                       update_time=now()
                 where product_id=? and is_deleted=0
                """, unit, image, price, marketPrice, id);
        if (skuRows == 0)
        {
            databaseExecutor.update("""
                    insert into za_product_sku
                    (product_id, sku_name, sku_code, spec_json, image_url, price, market_price, status, create_time, update_time, is_deleted)
                    values (?, ?, ?, ?, ?, ?, ?, '0', now(), now(), 0)
                    """, id, unit, "SKU-" + id, "[\"农户修改\",\"重新审核\",\"产地直发\"]", image, price, marketPrice);
        }

        int imageRows = databaseExecutor.update("update za_product_image set image_url=?, update_time=now() where product_id=? and is_deleted=0", image, id);
        if (imageRows == 0)
        {
            databaseExecutor.update("""
                    insert into za_product_image
                    (product_id, image_url, image_type, sort, create_time, update_time, is_deleted)
                    values (?, ?, '0', 1, now(), now(), 0)
                    """, id, image);
        }

        long skuId = firstSkuId(id);
        long sellerId = longValue(pick(data, "sellerId", pick(data, "farmerId", old.get("sellerId"))), 0L);
        syncInventory(id, skuId, sellerId, data, false);

        return detail(id);
    }

    public AjaxResult offShelfByFarmer(Long id, Map<String, Object> body)
    {
        Map<String, Object> old = detailMap(id);
        if (old == null)
        {
            return AjaxResult.error("商品不存在");
        }
        int rows = databaseExecutor.update("update za_product set status='2', update_time=now() where product_id=? and is_deleted=0", id);
        return rows > 0 ? detail(id) : AjaxResult.error("商品不存在");
    }

    public AjaxResult create(Map<String, Object> body)
    {
        return createProduct(body, false);
    }

    public AjaxResult update(Long id, Map<String, Object> body)
    {
        Map<String, Object> old = detailMap(id);
        if (old == null)
        {
            return AjaxResult.error("商品不存在");
        }
        String sql = "update za_product set product_name=?, subtitle=?, main_image=?, origin_city=?, origin_district=?, origin_detail=?, unit=?, min_price=?, max_price=?, status=?, audit_status=?, remark=?, update_time=now() where product_id=? and is_deleted=0";
        databaseExecutor.update(sql,
                pick(body, "productName", old.get("productName")),
                pick(body, "description", old.get("description")),
                imageUrl(pick(body, "image", old.get("image"))),
                originCity(pick(body, "origin", old.get("origin"))),
                originDistrict(pick(body, "origin", old.get("origin"))),
                pick(body, "origin", old.get("origin")),
                pick(body, "unit", old.get("unit")),
                number(pick(body, "price", old.get("price"))),
                number(pick(body, "marketPrice", old.get("marketPrice"))),
                statusCode(pick(body, "status", old.get("status"))),
                auditCode(pick(body, "auditStatus", old.get("auditStatus"))),
                remarkFor(body, String.valueOf(old.get("sourceType"))),
                id);
        return detail(id);
    }

    public AjaxResult remove(Long id)
    {
        int rows = databaseExecutor.update("update za_product set is_deleted=1, update_time=now() where product_id=? and is_deleted=0", id);
        return rows > 0 ? AjaxResult.success("商品删除成功") : AjaxResult.error("商品不存在");
    }

    private AjaxResult createProduct(Map<String, Object> body, boolean farmerProduct)
    {
        if (body == null || text(body.get("productName")).isBlank())
        {
            return AjaxResult.error("农产品名称不能为空");
        }
        long categoryId = ensureCategory(text(body.get("category")).isBlank() ? "鲜果" : text(body.get("category")));
        long sellerId = longValue(body.get("sellerId"), longValue(body.get("farmerId"), 0L));
        BigDecimal price = number(body.get("price"));
        BigDecimal marketPrice = number(body.get("marketPrice"));
        if (BigDecimal.ZERO.compareTo(marketPrice) == 0)
        {
            marketPrice = price.add(BigDecimal.valueOf(20));
        }

        String image = imageUrl(body.get("image"));
        BigDecimal finalMarketPrice = marketPrice;
        long productId = databaseExecutor.insert("""
                    insert into za_product
                    (seller_id, category_id, product_name, subtitle, main_image, origin_province, origin_city, origin_district, origin_detail, unit, min_price, max_price, sale_count, trace_enabled, audit_status, status, remark, create_time, update_time, is_deleted)
                    values (?, ?, ?, ?, ?, '浙江省', ?, ?, ?, ?, ?, ?, 0, '1', ?, ?, ?, now(), now(), 0)
                    """,
                sellerId,
                categoryId,
                text(body.get("productName")),
                text(body.get("description")),
                image,
                originCity(body.get("origin")),
                originDistrict(body.get("origin")),
                text(body.get("origin")),
                text(body.get("unit")).isBlank() ? "件" : text(body.get("unit")),
                price,
                finalMarketPrice,
                farmerProduct ? "0" : "1",
                farmerProduct ? "0" : "1",
                remarkFor(body, farmerProduct ? "农户发布" : "平台创建"));

        long skuId = databaseExecutor.insert("""
                insert into za_product_sku
                (product_id, sku_name, sku_code, spec_json, image_url, price, market_price, status, create_time, update_time, is_deleted)
                values (?, ?, ?, ?, ?, ?, ?, '0', now(), now(), 0)
                """,
                productId,
                text(body.get("unit")).isBlank() ? "default spec" : text(body.get("unit")),
                "SKU-" + productId,
                "[\"farmer publish\",\"pending review\",\"origin direct\"]",
                image,
                price,
                finalMarketPrice);
        if (skuId <= 0)
        {
            skuId = firstSkuId(productId);
        }
        syncInventory(productId, skuId, sellerId, body, true);

        databaseExecutor.update("""
                insert into za_product_image
                (product_id, image_url, image_type, sort, create_time, update_time, is_deleted)
                values (?, ?, '0', 1, now(), now(), 0)
                """, productId, image);

        return detail(productId);
    }

    private List<Map<String, Object>> selectProducts()
    {
        String sql = """
                select p.product_id as id,
                       p.seller_id as sellerId,
                       p.category_id as categoryId,
                       p.product_name as productName,
                       p.product_name as shortName,
                       p.subtitle as subtitle,
                       p.main_image as image,
                       concat_ws('', nullif(p.origin_city, ''), nullif(p.origin_district, '')) as origin,
                       p.origin_detail as originDetail,
                       p.unit as unit,
                       p.min_price as price,
                       case when p.max_price > 0 then p.max_price else p.min_price end as marketPrice,
                       p.sale_count as sold,
                       p.trace_enabled as traceEnabled,
                       p.audit_status as auditCode,
                       p.status as statusCode,
                       p.remark as remark,
                       c.category_name as category,
                       s.sku_id as skuId,
                       s.sku_name as skuName,
                       coalesce((
                           select sum(i.stock_qty)
                             from zheagri_stock.za_inventory i
                            where i.product_id = p.product_id
                              and i.is_deleted = 0
                       ), 0) as stock
                  from za_product p
             left join za_product_category c on c.category_id = p.category_id and c.is_deleted = 0
             left join za_product_sku s on s.sku_id = (
                       select sku_id from za_product_sku where product_id = p.product_id and is_deleted = 0 order by sku_id limit 1
                  )
                 where p.is_deleted = 0
              order by p.product_id desc
                """;
        return databaseExecutor.queryForList(sql).stream().map(this::mapProduct).toList();
    }

    private String tracePath(Object traceCode)
    {
        String code = text(traceCode);
        if (code.isBlank())
        {
            return "";
        }
        return "/trace?code=" + URLEncoder.encode(code, StandardCharsets.UTF_8);
    }

    private Map<String, Object> detailMap(Long id)
    {
        return selectProducts().stream()
                .filter(item -> String.valueOf(id).equals(String.valueOf(item.get("id"))))
                .findFirst()
                .orElse(null);
    }

    private Map<String, Object> mapProduct(Map<String, Object> row)
    {
        Map<String, Object> item = new LinkedHashMap<>(row);
        item.put("category", text(row.get("category")).isBlank() ? "鲜果" : text(row.get("category")));
        item.put("origin", text(row.get("origin")).isBlank() ? text(row.get("originDetail")) : text(row.get("origin")));
        item.put("image", text(row.get("image")).isBlank() ? DEFAULT_IMAGE : row.get("image"));
        item.put("price", number(row.get("price")));
        item.put("marketPrice", number(row.get("marketPrice")));
        item.put("stock", intValue(row.get("stock"), 0));
        item.put("status", statusText(row.get("statusCode")));
        item.put("auditStatus", auditText(row.get("auditCode")));
        item.put("sellerName", sellerName(row.get("sellerId"), row.get("remark")));
        item.put("farmerId", row.get("sellerId"));
        item.put("farmerAccountId", farmerAccountId(row.get("remark")));
        item.put("sourceType", sourceType(row.get("remark")));
        item.put("isFarmerProduct", "农户发布".equals(item.get("sourceType")) ? "1" : "0");
        item.put("rating", BigDecimal.valueOf(4.8));
        item.put("traceCode", "TR-ZJ-" + String.valueOf(row.get("id")));
        item.put("tracePath", tracePath(item.get("traceCode")));
        item.put("description", text(row.get("subtitle")).isBlank() ? text(row.get("productName")) : text(row.get("subtitle")));
        item.put("tags", tags(row.get("subtitle"), item.get("sourceType")));
        item.put("specs", specs(row.get("skuName"), row.get("unit")));
        return item;
    }

    private long ensureCategory(String categoryName)
    {
        List<Long> ids = databaseExecutor.queryForList("select category_id from za_product_category where category_name=? and is_deleted=0 limit 1", Long.class, categoryName);
        if (!ids.isEmpty())
        {
            return ids.get(0);
        }
        return databaseExecutor.insert("insert into za_product_category(parent_id, category_name, sort, status, create_time, update_time, is_deleted) values(0, ?, 99, '0', now(), now(), 0)", categoryName);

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
            else if ("farmerId".equals(key))
            {
                if (!matchesFarmer(item, value))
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

    private boolean matchesFarmer(Map<String, Object> item, String value)
    {
        String text = text(value);
        if (text.isBlank())
        {
            return true;
        }
        if (text.equals(String.valueOf(item.get("farmerId")))
                || text.equals(String.valueOf(item.get("sellerId")))
                || text.equals(String.valueOf(item.get("farmerAccountId"))))
        {
            return true;
        }
        boolean numeric = text.matches("\\d+");
        return !numeric && text(item.get("farmerAccountId")).isBlank() && "0".equals(String.valueOf(item.get("sellerId")));
    }

    private Object pick(Map<String, Object> body, String key, Object fallback)
    {
        return body == null || !body.containsKey(key) ? fallback : body.get(key);
    }

    private String remarkFor(Map<String, Object> body, String sourceType)
    {
        return sourceType
                + "|" + text(body == null ? null : body.get("sellerName"))
                + "|" + text(body == null ? null : body.get("description"))
                + "|" + text(pick(body, "farmerAccountId", pick(body, "accountId", body == null ? null : body.get("farmerId"))));
    }

    private String sourceType(Object remark)
    {
        String text = text(remark);
        return text.startsWith("农户发布|") ? "农户发布" : "平台优选";
    }

    private String farmerAccountId(Object remark)
    {
        String[] parts = text(remark).split("\\|", -1);
        return parts.length > 3 ? parts[3] : "";
    }

    private String sellerName(Object sellerId, Object remark)
    {
        String[] parts = text(remark).split("\\|", -1);
        if (parts.length > 1 && !parts[1].isBlank())
        {
            return parts[1];
        }
        return "卖家#" + String.valueOf(sellerId);
    }

    private List<String> tags(Object subtitle, Object sourceType)
    {
        List<String> result = new ArrayList<>();
        if ("农户发布".equals(String.valueOf(sourceType)))
        {
            result.addAll(Arrays.asList("农户直供", "产地现发", "平台溯源"));
        }
        else if (!text(subtitle).isBlank())
        {
            result.addAll(Arrays.stream(text(subtitle).split("[、,，]")).filter(s -> !s.isBlank()).limit(3).toList());
        }
        if (result.isEmpty())
        {
            result.addAll(Arrays.asList("浙江产地", "平台优选", "品质溯源"));
        }
        return result;
    }

    private List<String> specs(Object skuName, Object unit)
    {
        return Arrays.asList(text(skuName).isBlank() ? "默认规格" : text(skuName), text(unit).isBlank() ? "件" : text(unit), "产地直发");
    }

    private String statusCode(Object value)
    {
        String text = text(value);
        if ("下架".equals(text) || "2".equals(text))
        {
            return "2";
        }
        if ("待审核".equals(text) || "草稿".equals(text) || "PENDING".equalsIgnoreCase(text) || "0".equals(text))
        {
            return "0";
        }
        return "1";
    }

    private String statusText(Object value)
    {
        return switch (text(value)) {
            case "0" -> "待审核";
            case "2" -> "下架";
            default -> "上架";
        };
    }

    private String auditCode(Object value)
    {
        String text = text(value);
        if ("已通过".equals(text) || "1".equals(text))
        {
            return "1";
        }
        if ("已拒绝".equals(text) || "2".equals(text))
        {
            return "2";
        }
        return "0";
    }

    private String auditText(Object value)
    {
        return switch (text(value)) {
            case "1" -> "已通过";
            case "2" -> "已拒绝";
            default -> "待审核";
        };
    }

    private String originCity(Object value)
    {
        String text = text(value);
        return text.length() > 2 ? text.substring(0, Math.min(2, text.length())) : text;
    }

    private String originDistrict(Object value)
    {
        String text = text(value);
        return text.length() > 2 ? text.substring(Math.min(2, text.length())) : "";
    }

    private String imageUrl(Object value)
    {
        String url = text(value);
        if (url.startsWith("/dev-api/"))
        {
            url = url.replaceFirst("^/dev-api", "");
        }
        if (url.isBlank() || url.startsWith("data:") || url.length() > 240)
        {
            return DEFAULT_IMAGE;
        }
        return url;
    }

    private long firstSkuId(Object productId)
    {
        List<Long> ids = databaseExecutor.queryForList("""
                select sku_id
                  from za_product_sku
                 where product_id = ? and is_deleted = 0
              order by sku_id
                 limit 1
                """, Long.class, productId);
        return ids.isEmpty() ? 0L : ids.get(0);
    }

    private void syncInventory(Object productIdValue, Object skuIdValue, Object sellerIdValue, Map<String, Object> body, boolean createWhenMissing)
    {
        if (!createWhenMissing && !hasStock(body))
        {
            return;
        }
        long productId = longValue(productIdValue, 0L);
        long skuId = longValue(skuIdValue, 0L);
        long sellerId = longValue(sellerIdValue, 0L);
        if (productId <= 0 || skuId <= 0)
        {
            return;
        }
        int quantity = stockQty(body, 0);
        List<Long> ids = databaseExecutor.queryForList("""
                select inventory_id
                  from zheagri_stock.za_inventory
                 where product_id = ? and sku_id = ? and is_deleted = 0
              order by inventory_id
                 limit 1
                """, Long.class, productId, skuId);
        if (ids.isEmpty())
        {
            databaseExecutor.insert("""
                    insert into zheagri_stock.za_inventory
                    (product_id, sku_id, seller_id, batch_no, stock_qty, locked_qty, warning_qty, warehouse_name, create_time, update_time, is_deleted)
                    values (?, ?, ?, ?, ?, 0, ?, ?, now(), now(), 0)
                    """, productId, skuId, sellerId, "PRODUCT-" + productId, quantity, Math.max(0, quantity / 10), "default warehouse");
            return;
        }
        databaseExecutor.update("""
                update zheagri_stock.za_inventory
                   set stock_qty = ?,
                       seller_id = ?,
                       update_time = now()
                 where inventory_id = ? and is_deleted = 0
                """, quantity, sellerId, ids.get(0));
    }

    private boolean hasStock(Map<String, Object> body)
    {
        return body != null && (body.containsKey("stock") || body.containsKey("stockQty") || body.containsKey("quantity"));
    }

    private int stockQty(Map<String, Object> body, int fallback)
    {
        Object value = pick(body, "stock", pick(body, "stockQty", pick(body, "quantity", fallback)));
        return Math.max(0, intValue(value, fallback));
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

    private boolean truthy(Object value)
    {
        return "1".equals(String.valueOf(value)) || "true".equalsIgnoreCase(String.valueOf(value));
    }

    private String text(Object value)
    {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
