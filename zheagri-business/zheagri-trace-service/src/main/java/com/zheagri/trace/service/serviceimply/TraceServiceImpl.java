package com.zheagri.trace.service.serviceimply;

import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.trace.persistence.DatabaseExecutor;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
import com.zheagri.trace.service.serviceinterface.TraceService;

@Service
public class TraceServiceImpl implements TraceService
{
    private static final String DEFAULT_IMAGE = "https://mecknc.widen.net/content/pheuhm2x0w/jpeg/farmers-market-seasonal-vegetables.jpeg?w=960&h=540&crop=yes&position=c&color=ffffffff&quality=86&u=rh7mcq";

    private final DatabaseExecutor databaseExecutor;

    public TraceServiceImpl(DatabaseExecutor databaseExecutor)
    {
        this.databaseExecutor = databaseExecutor;
    }

    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return table(selectBatches().stream().filter(item -> matches(item, params)).toList());
    }

    public AjaxResult detailByCode(@PathVariable String traceCode)
    {
        Map<String, Object> record = selectBatches().stream()
                .filter(item -> traceCode.equals(String.valueOf(item.get("traceCode"))))
                .findFirst()
                .orElse(null);
        return record == null ? AjaxResult.error("溯源不存在") : AjaxResult.success(record);
    }

    public AjaxResult detail(@PathVariable Long id)
    {
        Map<String, Object> record = selectBatches().stream()
                .filter(item -> String.valueOf(id).equals(String.valueOf(item.get("id"))))
                .findFirst()
                .orElse(null);
        return record == null ? AjaxResult.error("溯源不存在") : AjaxResult.success(record);
    }

    public AjaxResult create(@RequestBody Map<String, Object> body)
    {
        long id = databaseExecutor.insert("""
                    insert into za_trace_batch
                    (batch_no, seller_id, product_id, trace_code, status, remark, create_time, update_time, is_deleted)
                    values (?, ?, ?, ?, '0', ?, now(), now(), 0)
                    """,
                text(body == null ? null : body.get("batchNo")),
                longValue(body == null ? null : body.get("sellerId"), 0L),
                longValue(body == null ? null : body.get("productId"), 0L),
                text(body == null ? null : body.get("traceCode")).isBlank() ? "TR-" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now()) : text(body.get("traceCode")),
                text(body == null ? null : body.get("remark")));

        addDefaultNodes(id);
        return detail(id);
    }

    public AjaxResult update(@PathVariable Long id, @RequestBody Map<String, Object> body)
    {
        int rows = databaseExecutor.update("update za_trace_batch set status=?, remark=?, update_time=now() where trace_batch_id=? and is_deleted=0",
                traceStatusCode(body == null ? null : body.get("status")),
                text(body == null ? null : body.get("remark")),
                id);
        return rows > 0 ? detail(id) : AjaxResult.error("溯源不存在");
    }

    public AjaxResult remove(@PathVariable Long id)
    {
        int rows = databaseExecutor.update("update za_trace_batch set is_deleted=1, update_time=now() where trace_batch_id=? and is_deleted=0", id);
        return rows > 0 ? AjaxResult.success("溯源删除成功") : AjaxResult.error("溯源不存在");
    }

    private List<Map<String, Object>> selectBatches()
    {
        String sql = """
                select b.trace_batch_id as id,
                       b.batch_no as batchNo,
                       b.trace_code as traceCode,
                       b.status as statusCode,
                       b.remark as remark,
                       b.product_id as productId,
                       b.seller_id as sellerId,
                       p.product_name as productName,
                       p.main_image as image,
                       concat_ws('', nullif(p.origin_city, ''), nullif(p.origin_district, '')) as origin,
                       s.shop_name as sellerName
                  from za_trace_batch b
             left join zheagri_product.za_product p on p.product_id = b.product_id and p.is_deleted = 0
             left join zheagri_supplier.za_seller s on s.seller_id = b.seller_id and s.is_deleted = 0
                 where b.is_deleted = 0
              order by b.trace_batch_id desc
                """;
        try
        {
            return databaseExecutor.queryForList(sql).stream().map(this::mapBatch).toList();
        }
        catch (RuntimeException e)
        {
            return databaseExecutor.queryForList("""
                    select trace_batch_id as id,
                           batch_no as batchNo,
                           trace_code as traceCode,
                           status as statusCode,
                           remark,
                           product_id as productId,
                           seller_id as sellerId
                      from za_trace_batch
                     where is_deleted = 0
                  order by trace_batch_id desc
                    """).stream().map(this::mapBatch).toList();
        }
    }

    private Map<String, Object> mapBatch(Map<String, Object> row)
    {
        Map<String, Object> item = new LinkedHashMap<>(row);
        item.put("productName", text(row.get("productName")).isBlank() ? "商品#" + row.get("productId") : row.get("productName"));
        item.put("origin", text(row.get("origin")).isBlank() ? "浙江产地" : row.get("origin"));
        item.put("sellerName", text(row.get("sellerName")).isBlank() ? "卖家#" + row.get("sellerId") : row.get("sellerName"));
        item.put("image", text(row.get("image")).isBlank() ? DEFAULT_IMAGE : row.get("image"));
        item.put("status", "1".equals(text(row.get("statusCode"))) ? "停用" : "可追溯");
        item.put("checkStatus", "1".equals(text(row.get("statusCode"))) ? "待复核" : "已检测");
        item.put("coldChain", "全程冷链");
        item.put("nodes", nodes(longValue(row.get("id"), 0L)));
        return item;
    }

    private List<Map<String, Object>> nodes(long batchId)
    {
        List<Map<String, Object>> rows = databaseExecutor.queryForList("""
                select node_title as title,
                       node_content as `desc`,
                       operator_name as operatorName,
                       image_urls as imageUrls,
                       occur_time as occurTime
                  from za_trace_node
                 where trace_batch_id=? and is_deleted=0
              order by sort, trace_node_id
                """, batchId);
        if (!rows.isEmpty())
        {
            return rows;
        }
        return Arrays.asList(
                node("产地采收", "产地完成分级采收"),
                node("质量检测", "平台质量检测合格"),
                node("入仓发运", "卖家完成打包发运")
        );
    }

    private void addDefaultNodes(long batchId)
    {
        databaseExecutor.update("insert into za_trace_node(trace_batch_id, node_type, node_title, node_content, operator_name, sort, create_time, update_time, is_deleted) values(?, '1', '产地采收', '产地完成分级采收', '农户', 1, now(), now(), 0)", batchId);
        databaseExecutor.update("insert into za_trace_node(trace_batch_id, node_type, node_title, node_content, operator_name, sort, create_time, update_time, is_deleted) values(?, '2', '质量检测', '平台质量检测合格', '质检员', 2, now(), now(), 0)", batchId);
        databaseExecutor.update("insert into za_trace_node(trace_batch_id, node_type, node_title, node_content, operator_name, sort, create_time, update_time, is_deleted) values(?, '5', '入仓发运', '卖家完成打包发运', '仓配员', 3, now(), now(), 0)", batchId);
    }

    private Map<String, Object> node(String title, String desc)
    {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("title", title);
        data.put("desc", desc);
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

    private String traceStatusCode(Object value)
    {
        return "停用".equals(text(value)) || "1".equals(text(value)) ? "1" : "0";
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

    private String text(Object value)
    {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
