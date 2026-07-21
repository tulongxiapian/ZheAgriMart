package com.zheagri.adminbff.aspect;

import com.ruoyi.common.core.utils.ServletUtils;
import com.ruoyi.common.core.utils.ip.IpUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.zheagri.adminbff.service.serviceinterface.AdminUsageLogService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AdminUsageRecordAspect
{
    private final AdminUsageLogService adminUsageLogService;

    public AdminUsageRecordAspect(AdminUsageLogService adminUsageLogService)
    {
        this.adminUsageLogService = adminUsageLogService;
    }

    @Around("within(com.zheagri.adminbff.controller..*)")
    public Object recordUsage(ProceedingJoinPoint joinPoint) throws Throwable
    {
        HttpServletRequest request = currentRequest();
        if (request == null || request.getRequestURI().endsWith("/ping"))
        {
            return joinPoint.proceed();
        }

        long start = System.currentTimeMillis();
        Object result = null;
        Throwable error = null;
        try
        {
            result = joinPoint.proceed();
            return result;
        }
        catch (Throwable e)
        {
            error = e;
            throw e;
        }
        finally
        {
            saveRecord(joinPoint, request, result, error, System.currentTimeMillis() - start);
        }
    }

    private void saveRecord(ProceedingJoinPoint joinPoint, HttpServletRequest request, Object result, Throwable error, long costTime)
    {
        try
        {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Map<String, Object> record = new LinkedHashMap<>();
            record.put("userName", userName());
            record.put("requestMethod", text(request.getMethod()));
            record.put("requestUri", truncate(text(request.getRequestURI()), 500));
            record.put("controllerMethod", truncate(signature.getDeclaringTypeName() + "." + signature.getMethod().getName(), 300));
            record.put("requestIp", truncate(IpUtils.getIpAddr(request), 128));
            record.put("userAgent", truncate(text(request.getHeader("User-Agent")), 500));
            record.put("requestParams", truncate(requestParams(request, joinPoint.getArgs()), 2000));
            record.put("responseSummary", truncate(result == null ? "" : String.valueOf(result), 2000));
            record.put("status", error == null ? "0" : "1");
            record.put("errorMessage", truncate(error == null ? "" : error.getMessage(), 2000));
            record.put("costTime", costTime);
            adminUsageLogService.record(record);
        }
        catch (RuntimeException ignored)
        {
        }
    }

    private HttpServletRequest currentRequest()
    {
        try
        {
            return ServletUtils.getRequest();
        }
        catch (RuntimeException e)
        {
            return null;
        }
    }

    private String userName()
    {
        try
        {
            String username = SecurityUtils.getUsername();
            return text(username).isBlank() ? "anonymous" : username;
        }
        catch (RuntimeException e)
        {
            return "anonymous";
        }
    }

    private String requestParams(HttpServletRequest request, Object[] args)
    {
        if (request.getParameterMap() != null && !request.getParameterMap().isEmpty())
        {
            return request.getParameterMap().toString();
        }
        return Arrays.deepToString(args == null ? new Object[0] : args);
    }

    private String truncate(String value, int maxLength)
    {
        String text = text(value);
        return text.length() <= maxLength ? text : text.substring(0, maxLength);
    }

    private String text(Object value)
    {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
