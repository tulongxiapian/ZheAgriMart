package com.zheagri.order.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.Payment;
import com.zheagri.order.mapper.PaymentMapper;
import com.zheagri.order.service.serviceinterface.PaymentService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for Payment.
 */
@Service
public class PaymentServiceImpl implements PaymentService
{
    private final PaymentMapper mapper;

    public PaymentServiceImpl(PaymentMapper mapper)
    {
        this.mapper = mapper;
    }

    @Override
    public TableDataInfo list(Map<String, String> params)
    {
        Map<String, String> filters = params == null ? Collections.emptyMap() : params;
        return table(mapper.selectActiveList(filters.get("keyword"), filters));
    }

    @Override
    public AjaxResult detail(Long id)
    {
        Payment row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("Payment not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(Payment body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("Payment created", body);
    }

    @Override
    public AjaxResult update(Long id, Payment body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("Payment not found");
        }
        body.setPaymentId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("Payment not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("Payment removed");
    }

    private QueryWrapper<Payment> activeById(Long id)
    {
        return new QueryWrapper<Payment>()
                .eq("payment_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<Payment> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
