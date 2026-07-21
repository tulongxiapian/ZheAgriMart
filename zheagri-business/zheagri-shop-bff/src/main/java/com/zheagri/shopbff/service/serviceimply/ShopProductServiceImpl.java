package com.zheagri.shopbff.service.serviceimply;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.zheagri.shopbff.mapper.ShopProductMapper;
import com.zheagri.shopbff.service.serviceinterface.ShopProductService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ShopProductServiceImpl implements ShopProductService
{
    private static final String DEFAULT_IMAGE = "https://mecknc.widen.net/content/pheuhm2x0w/jpeg/farmers-market-seasonal-vegetables.jpeg?w=960&h=540&crop=yes&position=c&color=ffffffff&quality=86&u=rh7mcq";

    private final ShopProductMapper shopProductMapper;

    public ShopProductServiceImpl(ShopProductMapper shopProductMapper)
    {
        this.shopProductMapper = shopProductMapper;
    }

    @Override
    public AjaxResult detail(Long id)
    {
        if (id == null)
        {
            return AjaxResult.error("商品编号不能为空");
        }

        Map<String, Object> product = selectProduct(id);
        if (product == null)
        {
            return AjaxResult.error("商品不存在");
        }

        List<Map<String, Object>> certifications = selectCertifications(id);
        List<Map<String, Object>> reviews = selectReviews(id);
        Map<String, Object> traceBatch = selectTraceBatch(id);
        Map<String, Object> trustSummary = buildTrustSummary(product, certifications, reviews, traceBatch);

        product.put("rating", trustSummary.get("averageScore"));
        product.put("certificationCount", trustSummary.get("certificationCount"));
        product.put("reviewCount", trustSummary.get("reviewCount"));
        if (traceBatch != null)
        {
            product.put("traceCode", traceBatch.get("traceCode"));
            product.put("tracePath", traceBatch.get("tracePath"));
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("product", product);
        payload.put("certifications", certifications);
        payload.put("reviews", reviews);
        payload.put("traceBatch", traceBatch);
        payload.put("trustSummary", trustSummary);
        return AjaxResult.success(payload);
    }

    private Map<String, Object> selectProduct(Long productId)
    {
        Map<String, Object> row = shopProductMapper.selectShopProduct(productId);
        return row == null ? null : mapProduct(row);
    }

    private List<Map<String, Object>> selectCertifications(Long productId)
    {
        return safeList(shopProductMapper.selectCertifications(productId));
    }

    private List<Map<String, Object>> selectReviews(Long productId)
    {
        try
        {
            return safeList(shopProductMapper.selectReviews(productId));
        }
        catch (RuntimeException e)
        {
            return List.of();
        }
    }

    private Map<String, Object> selectTraceBatch(Long productId)
    {
        try
        {
            Map<String, Object> row = shopProductMapper.selectTraceBatch(productId);
            if (row == null)
            {
                return null;
            }
            Map<String, Object> batch = new LinkedHashMap<>(row);
            batch.put("status", "1".equals(text(batch.get("statusCode"))) ? "停用" : "可追溯");
            batch.put("checkStatus", "1".equals(text(batch.get("statusCode"))) ? "待复核" : "已检测");
            batch.put("coldChain", "全程冷链");
            batch.put("tracePath", tracePath(batch.get("traceCode")));
            batch.put("nodes", selectTraceNodes(longValue(batch.get("id"), 0L)));
            return batch;
        }
        catch (RuntimeException e)
        {
            return null;
        }
    }

    private List<Map<String, Object>> selectTraceNodes(Long traceBatchId)
    {
        if (traceBatchId == null || traceBatchId == 0)
        {
            return List.of();
        }
        try
        {
            List<Map<String, Object>> rows = shopProductMapper.selectTraceNodes(traceBatchId);
            return rows == null || rows.isEmpty() ? defaultTraceNodes() : rows;
        }
        catch (RuntimeException e)
        {
            return defaultTraceNodes();
        }
    }

    private Map<String, Object> mapProduct(Map<String, Object> row)
    {
        Map<String, Object> item = new LinkedHashMap<>(row);
        item.put("category", text(row.get("category")).isBlank() ? "鲜果" : text(row.get("category")));
        item.put("origin", text(row.get("origin")).isBlank() ? text(row.get("originDetail")) : text(row.get("origin")));
        item.put("image", text(row.get("image")).isBlank() ? DEFAULT_IMAGE : row.get("image"));
        item.put("price", number(row.get("price")));
        item.put("marketPrice", number(row.get("marketPrice")));
        item.put("stock", 999);
        item.put("status", statusText(row.get("statusCode")));
        item.put("auditStatus", auditText(row.get("auditCode")));
        item.put("sellerName", sellerName(row.get("sellerId"), row.get("remark")));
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

    private Map<String, Object> buildTrustSummary(Map<String, Object> product,
                                                  List<Map<String, Object>> certifications,
                                                  List<Map<String, Object>> reviews,
                                                  Map<String, Object> traceBatch)
    {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("certificationCount", certifications.size());
        data.put("reviewCount", reviews.size());
        data.put("averageScore", averageScore(product.get("rating"), reviews));
        data.put("hasTrace", traceBatch != null);
        data.put("traceCode", traceBatch == null ? product.get("traceCode") : traceBatch.get("traceCode"));
        data.put("tracePath", traceBatch == null ? tracePath(product.get("traceCode")) : traceBatch.get("tracePath"));
        data.put("evidenceLevel", evidenceLevel(certifications, reviews, traceBatch));
        return data;
    }

    private BigDecimal averageScore(Object fallback, List<Map<String, Object>> reviews)
    {
        if (reviews == null || reviews.isEmpty())
        {
            return number(fallback).setScale(1, RoundingMode.HALF_UP);
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> review : reviews)
        {
            total = total.add(number(review.get("score")));
        }
        return total.divide(BigDecimal.valueOf(reviews.size()), 1, RoundingMode.HALF_UP);
    }

    private String evidenceLevel(List<Map<String, Object>> certifications, List<Map<String, Object>> reviews, Map<String, Object> traceBatch)
    {
        int score = 0;
        score += certifications.isEmpty() ? 0 : 1;
        score += reviews.isEmpty() ? 0 : 1;
        score += traceBatch == null ? 0 : 1;
        if (score >= 3)
        {
            return "完整";
        }
        if (score == 2)
        {
            return "较完整";
        }
        return "待完善";
    }

    private List<Map<String, Object>> defaultTraceNodes()
    {
        return Arrays.asList(
                traceNode("产地采收", "产地完成分级采收"),
                traceNode("质量检测", "平台质量检测合格"),
                traceNode("入仓发运", "卖家完成打包发运")
        );
    }

    private Map<String, Object> traceNode(String title, String desc)
    {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("title", title);
        data.put("desc", desc);
        return data;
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

    private String sourceType(Object remark)
    {
        String value = text(remark);
        return value.startsWith("农户发布|") ? "农户发布" : "平台优选";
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
            result.addAll(Arrays.stream(text(subtitle).split("[、，,]")).filter(s -> !s.isBlank()).limit(3).toList());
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

    private String statusText(Object value)
    {
        return switch (text(value)) {
            case "0" -> "草稿";
            case "2" -> "下架";
            default -> "上架";
        };
    }

    private String auditText(Object value)
    {
        return switch (text(value)) {
            case "1" -> "已通过";
            case "2" -> "已拒绝";
            default -> "待审核";
        };
    }

    private List<Map<String, Object>> safeList(List<Map<String, Object>> rows)
    {
        return rows == null ? List.of() : rows;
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

    private String text(Object value)
    {
        return value == null ? "" : String.valueOf(value).trim();
    }
}