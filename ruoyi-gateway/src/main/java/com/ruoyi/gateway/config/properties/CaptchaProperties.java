package com.ruoyi.gateway.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * 验证码配置。
 *
 * 缺少 Nacos 配置或本地配置尚未刷新时，使用默认值避免登录请求直接抛出 500。
 */
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "security.captcha")
public class CaptchaProperties
{
    /**
     * 验证码开关。
     */
    private Boolean enabled = Boolean.TRUE;

    /**
     * 验证码类型（math 数字计算，char 字符）。
     */
    private String type = "math";

    public Boolean getEnabled()
    {
        return enabled == null ? Boolean.TRUE : enabled;
    }

    public void setEnabled(Boolean enabled)
    {
        this.enabled = enabled;
    }

    public String getType()
    {
        return type == null || type.isBlank() ? "math" : type;
    }

    public void setType(String type)
    {
        this.type = type;
    }
}