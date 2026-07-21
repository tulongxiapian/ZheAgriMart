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
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ShopProductServiceImpl implements ShopProductService
{
    private final ShopProductMapper shopProductMapper;

    public ShopProductServiceImpl(ShopProductMapper shopProductMapper)
    {
        this.shopProductMapper = shopProductMapper;
    }

    @Override
    public AjaxResult list(Map<String, String> params)
    {
        String keyword = clean(params == null ? null : params.get("keyword"));
        String category = clean(params == null ? null : params.get("category"));
        Integer limit = positiveInt(params == null ? null : params.get("limit"), 0);
        List<Map<String, Object>> rows = safeList(shopProductMapper.selectShopProducts(keyword, category, limit))
                .stream()
                .map(this::mapProduct)
                .collect(Collectors.toList());
        return AjaxResult.success(rows);
    }

    @Override
    public AjaxResult featured(Integer limit)
    {
        int size = limit == null || limit <= 0 ? 4 : Math.min(limit, 12);
        List<Map<String, Object>> rows = safeList(shopProductMapper.selectShopProducts(null, null, size))
                .stream()
                .map(this::mapProduct)
                .collect(Collectors.toList());
        return AjaxResult.success(rows);
    }

    @Override
    public AjaxResult homeSummary()
    {
        Map<String, Object> row = shopProductMapper.selectHomeSummary();
        Map<String, Object> data = new LinkedHashMap<>();
        long cityCount = longValue(value(row, "cityCount"), 0L);
        long onSaleProductCount = longValue(value(row, "onSaleProductCount"), 0L);
        long saleCount = longValue(value(row, "saleCount"), 0L);
        long traceBatchCount = longValue(value(row, "traceBatchCount"), 0L);
        long orderCount = longValue(value(row, "orderCount"), 0L);
        long finishedOrderCount = longValue(value(row, "finishedOrderCount"), 0L);
        long sellerCount = longValue(value(row, "sellerCount"), 0L);

        data.put("cityCount", cityCount);
        data.put("onSaleProductCount", onSaleProductCount);
        data.put("saleCount", saleCount);
        data.put("traceBatchCount", traceBatchCount);
        data.put("orderCount", orderCount);
        data.put("finishedOrderCount", finishedOrderCount);
        data.put("sellerCount", sellerCount);
        data.put("fulfillmentRate", percentage(finishedOrderCount, orderCount));
        return AjaxResult.success(data);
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
            boolean disabled = "1".equals(text(batch.get("statusCode")));
            batch.put("status", disabled ? "停用" : "可追溯");
            batch.put("checkStatus", disabled ? "待复核" : "已检测");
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
            return safeList(shopProductMapper.selectTraceNodes(traceBatchId));
        }
        catch (RuntimeException e)
        {
            return List.of();
        }
    }

    private Map<String, Object> mapProduct(Map<String, Object> row)
    {
        Map<String, Object> item = new LinkedHashMap<>(row);
        String sourceType = sourceType(row.get("remark"));
        String origin = firstNonBlank(row.get("origin"), row.get("originDetail"), row.get("originCity"), "浙江产地");
        BigDecimal price = number(firstNonBlank(row.get("price"), row.get("minPrice")));
        BigDecimal marketPrice = number(firstNonBlank(row.get("marketPrice"), row.get("maxPrice"), price));

        item.put("category", firstNonBlank(row.get("category"), "未分类"));
        item.put("origin", origin);
        item.put("image", text(row.get("image")));
        item.put("price", price);
        item.put("marketPrice", marketPrice.compareTo(BigDecimal.ZERO) > 0 ? marketPrice : price);
        item.put("stock", longValue(row.get("stock"), 0L));
        item.put("status", statusText(row.get("statusCode")));
        item.put("auditStatus", auditText(row.get("auditCode")));
        item.put("sellerName", firstNonBlank(row.get("sellerName"), sellerName(row.get("sellerId"), row.get("remark"))));
        item.put("sourceType", sourceType);
        item.put("isFarmerProduct", "农户发布".equals(sourceType) ? "1" : "0");
        item.put("rating", BigDecimal.ZERO);
        item.put("traceCode", "");
        item.put("tracePath", "");
        item.put("description", firstNonBlank(row.get("subtitle"), row.get("productName"), ""));
        item.put("tags", tags(row.get("subtitle"), sourceType));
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
        return "卖家#" + text(sellerId);
    }

    private List<String> tags(Object subtitle, Object sourceType)
    {
        List<String> result = new ArrayList<>();
        if ("农户发布".equals(String.valueOf(sourceType)))
        {
            result.add("农户直供");
        }
        if (!text(subtitle).isBlank())
        {
            result.addAll(Arrays.stream(text(subtitle).split("[、，,]"))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .limit(3)
                    .collect(Collectors.toList()));
        }
        return result.stream().distinct().limit(3).collect(Collectors.toList());
    }

    private List<String> specs(Object skuName, Object unit)
    {
        List<String> result = new ArrayList<>();
        if (!text(skuName).isBlank())
        {
            result.add(text(skuName));
        }
        if (!text(unit).isBlank())
        {
            result.add(text(unit));
        }
        return result;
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

    private String percentage(long numerator, long denominator)
    {
        if (denominator <= 0)
        {
            return "0%";
        }
        BigDecimal value = BigDecimal.valueOf(numerator)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(denominator), 1, RoundingMode.HALF_UP);
        return value.stripTrailingZeros().toPlainString() + "%";
    }

    private Object value(Map<String, Object> row, String key)
    {
        return row == null ? null : row.get(key);
    }

    private List<Map<String, Object>> safeList(List<Map<String, Object>> rows)
    {
        return rows == null ? List.of() : rows;
    }

    private Integer positiveInt(Object value, int fallback)
    {
        long parsed = longValue(value, fallback);
        return parsed > 0 ? (int) Math.min(parsed, 100) : null;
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

    private String firstNonBlank(Object... values)
    {
        for (Object value : values)
        {
            String text = text(value);
            if (!text.isBlank())
            {
                return text;
            }
        }
        return "";
    }

    private String clean(String value)
    {
        return value == null ? null : value.trim();
    }

    private String text(Object value)
    {
        return value == null ? "" : String.valueOf(value).trim();
    }
}