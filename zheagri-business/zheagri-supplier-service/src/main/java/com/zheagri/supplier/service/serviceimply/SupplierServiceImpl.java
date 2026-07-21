package com.zheagri.supplier.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.supplier.persistence.DatabaseExecutor;
import java.math.BigDecimal;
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
import com.zheagri.supplier.service.serviceinterface.SupplierService;

@Service
public class SupplierServiceImpl implements SupplierService
{
    private static final String DEFAULT_IMAGE = "https://mecknc.widen.net/content/pheuhm2x0w/jpeg/farmers-market-seasonal-vegetables.jpeg?w=960&h=540&crop=yes&position=c&color=ffffffff&quality=86&u=rh7mcq";

    private final DatabaseExecutor databaseExecutor;

    public SupplierServiceImpl(DatabaseExecutor databaseExecutor)
    {
        this.databaseExecutor = databaseExecutor;
    }

    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return table(selectSellers().stream().filter(item -> matches(item, params)).toList());
    }

    public TableDataInfo listFarmers(@RequestParam Map<String, String> params)
    {
        return table(selectSellers().stream()
                .filter(item -> "农户".equals(String.valueOf(item.get("sellerType"))))
                .filter(item -> matches(item, params))
                .toList());
    }

    public AjaxResult registerFarmer(@RequestBody Map<String, Object> body)
    {
        if (body == null || text(body.get("phone")).isBlank())
        {
            return AjaxResult.error("联系人手机号不能为空");
        }
        Integer exists = databaseExecutor.queryForObject("select count(1) from za_seller where contact_phone=? and is_deleted=0", Integer.class, text(body.get("phone")));
        if (exists != null && exists > 0)
        {
            return AjaxResult.error("该手机号已注册农户或卖家");
        }

        long sellerId = databaseExecutor.insert("""
                    insert into za_seller
                    (account_id, shop_name, seller_type, contact_name, contact_phone, province, city, district, detail_address, audit_status, status, remark, create_time, update_time, is_deleted)
                    values (?, ?, '0', ?, ?, '浙江省', ?, ?, ?, '0', '0', ?, now(), now(), 0)
                    """,
                longValue(body.get("accountId"), 0L),
                text(body.get("farmName")).isBlank() ? text(body.get("farmerName")) + "的农场" : text(body.get("farmName")),
                text(body.get("farmerName")),
                text(body.get("phone")),
                text(body.get("city")),
                text(body.get("district")),
                text(body.get("address")),
                text(body.get("intro")));

        databaseExecutor.update("""
                insert into za_farm_base
                (seller_id, base_name, province, city, district, detail_address, main_products, base_area, status, remark, create_time, update_time, is_deleted)
                values (?, ?, '浙江省', ?, ?, ?, ?, ?, '0', ?, now(), now(), 0)
                """,
                sellerId,
                text(body.get("farmName")).isBlank() ? text(body.get("farmerName")) + "的基地" : text(body.get("farmName")),
                text(body.get("city")),
                text(body.get("district")),
                text(body.get("address")),
                text(body.get("mainProducts")),
                decimalArea(body.get("farmScale")),
                text(body.get("farmScale")));
        return farmerProfile(sellerId);
    }

    public AjaxResult farmerProfile(@PathVariable Long id)
    {
        Map<String, Object> record = selectSellers().stream()
                .filter(item -> String.valueOf(id).equals(String.valueOf(item.get("id"))))
                .filter(item -> "农户".equals(String.valueOf(item.get("sellerType"))))
                .findFirst()
                .orElse(null);
        return record == null ? AjaxResult.error("农户不存在") : AjaxResult.success(record);
    }

    public AjaxResult detail(@PathVariable Long id)
    {
        Map<String, Object> record = selectSellers().stream()
                .filter(item -> String.valueOf(id).equals(String.valueOf(item.get("id"))))
                .findFirst()
                .orElse(null);
        return record == null ? AjaxResult.error("卖家不存在") : AjaxResult.success(record);
    }

    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        return registerFarmer(body);
    }

    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        int rows = databaseExecutor.update("""
                update za_seller
                   set shop_name=?, contact_name=?, contact_phone=?, city=?, district=?, detail_address=?, remark=?, update_time=now()
                 where seller_id=? and is_deleted=0
                """,
                pick(body, "farmName", pick(body, "supplierName", "")),
                pick(body, "farmerName", pick(body, "contact", "")),
                pick(body, "phone", ""),
                pick(body, "city", ""),
                pick(body, "district", ""),
                pick(body, "address", ""),
                pick(body, "intro", ""),
                id);
        return rows > 0 ? detail(id) : AjaxResult.error("卖家不存在");
    }

    public AjaxResult remove(@PathVariable Long id)
    {
        int rows = databaseExecutor.update("update za_seller set is_deleted=1, update_time=now() where seller_id=? and is_deleted=0", id);
        return rows > 0 ? AjaxResult.success("卖家删除成功") : AjaxResult.error("卖家不存在");
    }

    private List<Map<String, Object>> selectSellers()
    {
        String sql = """
                select s.seller_id as id,
                       s.shop_name as supplierName,
                       s.shop_name as farmName,
                       s.seller_type as sellerTypeCode,
                       s.contact_name as farmerName,
                       s.contact_name as contact,
                       s.contact_phone as phone,
                       s.city as city,
                       s.district as district,
                       s.detail_address as address,
                       s.audit_status as auditCode,
                       s.status as statusCode,
                       s.remark as intro,
                       b.main_products as mainProducts,
                       b.remark as farmScale
                  from za_seller s
             left join za_farm_base b on b.seller_id = s.seller_id and b.is_deleted = 0
                 where s.is_deleted = 0
              order by s.seller_id desc
                """;
        return databaseExecutor.queryForList(sql).stream().map(this::mapSeller).toList();
    }

    private Map<String, Object> mapSeller(Map<String, Object> row)
    {
        Map<String, Object> item = new LinkedHashMap<>(row);
        String sellerType = switch (text(row.get("sellerTypeCode"))) {
            case "0" -> "农户";
            case "2" -> "企业";
            default -> "合作社";
        };
        item.put("sellerType", sellerType);
        item.put("roleType", "农户".equals(sellerType) ? "FARMER" : "SUPPLIER");
        item.put("level", "1".equals(text(row.get("auditCode"))) ? ("农户".equals(sellerType) ? "优选卖家" : "核心卖家") : "待审核");
        item.put("auditStatus", auditText(row.get("auditCode")));
        item.put("status", "1".equals(text(row.get("statusCode"))) ? "停用" : "正常");
        item.put("score", "1".equals(text(row.get("auditCode"))) ? 96 : 88);
        item.put("productCount", "农户".equals(sellerType) ? 6 : 18);
        item.put("image", DEFAULT_IMAGE);
        item.put("highlights", highlights(row.get("mainProducts")));
        return item;
    }

    private List<String> highlights(Object value)
    {
        if (text(value).isBlank())
        {
            return Arrays.asList("农户直供", "产地现发", "平台溯源");
        }
        return Arrays.stream(text(value).split("[,，、]")).filter(s -> !s.isBlank()).limit(3).toList();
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

    private String auditText(Object value)
    {
        return switch (text(value)) {
            case "1" -> "已通过";
            case "2" -> "已拒绝";
            default -> "待审核";
        };
    }

    private Object pick(Map<String, Object> body, String key, Object fallback)
    {
        return body == null || !body.containsKey(key) ? fallback : body.get(key);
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

    private BigDecimal decimalArea(Object value)
    {
        String text = text(value).replaceAll("[^0-9.]", "");
        if (text.isBlank())
        {
            return BigDecimal.ZERO;
        }
        try
        {
            return new BigDecimal(text);
        }
        catch (NumberFormatException e)
        {
            return BigDecimal.ZERO;
        }
    }

    private String text(Object value)
    {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
