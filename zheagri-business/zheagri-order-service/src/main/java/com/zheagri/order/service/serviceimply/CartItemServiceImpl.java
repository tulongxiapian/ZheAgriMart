package com.zheagri.order.service.serviceimply;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.order.domain.CartItem;
import com.zheagri.order.mapper.CartItemMapper;
import com.zheagri.order.service.serviceinterface.CartItemService;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * MyBatis-Plus service for CartItem.
 */
@Service
public class CartItemServiceImpl implements CartItemService
{
    private final CartItemMapper mapper;

    public CartItemServiceImpl(CartItemMapper mapper)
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
        CartItem row = mapper.selectOne(activeById(id));
        return row == null ? AjaxResult.error("CartItem not found") : AjaxResult.success(row);
    }

    @Override
    public AjaxResult create(CartItem body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        body.setIsDeleted(0);
        mapper.insert(body);
        return AjaxResult.success("CartItem created", body);
    }

    @Override
    public AjaxResult update(Long id, CartItem body)
    {
        if (body == null)
        {
            return AjaxResult.error("Request body cannot be empty");
        }
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("CartItem not found");
        }
        body.setCartItemId(id);
        body.setUpdateTime(LocalDateTime.now());
        mapper.updateById(body);
        return detail(id);
    }

    @Override
    public AjaxResult remove(Long id)
    {
        if (mapper.selectOne(activeById(id)) == null)
        {
            return AjaxResult.error("CartItem not found");
        }
        mapper.deleteById(id);
        return AjaxResult.success("CartItem removed");
    }

    private QueryWrapper<CartItem> activeById(Long id)
    {
        return new QueryWrapper<CartItem>()
                .eq("cart_item_id", id)
                .eq("is_deleted", 0)
                .last("limit 1");
    }

    private TableDataInfo table(List<CartItem> rows)
    {
        TableDataInfo data = new TableDataInfo();
        data.setCode(HttpStatus.SUCCESS);
        data.setMsg("query success");
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
