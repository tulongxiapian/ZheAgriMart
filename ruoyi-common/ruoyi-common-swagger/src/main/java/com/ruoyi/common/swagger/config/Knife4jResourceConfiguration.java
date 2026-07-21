package com.ruoyi.common.swagger.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Knife4j static resource configuration.
 *
 * <p>When requests pass through the gateway, /agri/product/doc.html is forwarded
 * to a business service as /product/doc.html. Knife4j resources are stored under
 * /doc.html and /webjars, so prefixed document requests are forwarded back to the
 * real static resource paths.</p>
 */
@Configuration
@ConditionalOnProperty(name = "springdoc.api-docs.enabled", havingValue = "true", matchIfMissing = true)
public class Knife4jResourceConfiguration implements WebMvcConfigurer
{
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry)
    {
        registry.addResourceHandler("/doc.html")
            .addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**")
            .addResourceLocations("classpath:/META-INF/resources/webjars/");
        registry.addResourceHandler("/img/**")
            .addResourceLocations("classpath:/META-INF/resources/img/");
    }

    @Controller
    public static class Knife4jGatewayForwardController
    {
        @GetMapping("/{service}/doc.html")
        public String docHtml()
        {
            return "forward:/doc.html";
        }

        @GetMapping("/{service}/webjars/**")
        public String webjars(HttpServletRequest request)
        {
            return forwardToResource(request, "/webjars/");
        }

        @GetMapping("/{service}/img/**")
        public String img(HttpServletRequest request)
        {
            return forwardToResource(request, "/img/");
        }

        @GetMapping("/favicon.ico")
        public ResponseEntity<Void> favicon()
        {
            return ResponseEntity.noContent().build();
        }

        private String forwardToResource(HttpServletRequest request, String marker)
        {
            String path = request.getRequestURI();
            String contextPath = request.getContextPath();
            if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath))
            {
                path = path.substring(contextPath.length());
            }
            int index = path.indexOf(marker);
            if (index < 0)
            {
                return "forward:/doc.html";
            }
            return "forward:" + path.substring(index);
        }
    }

    @Controller
    @ConditionalOnExpression("'${springdoc.api-docs.path:/v3/api-docs}' != '/v3/api-docs'")
    public static class Knife4jApiDocsForwardController
    {
        @Value("${springdoc.api-docs.path:/v3/api-docs}")
        private String apiDocsPath;

        @GetMapping("/v3/api-docs")
        public String apiDocs()
        {
            return "forward:" + normalizeApiDocsPath();
        }

        @GetMapping("/v3/api-docs/**")
        public String apiDocsSubPath(HttpServletRequest request)
        {
            String path = request.getRequestURI();
            String contextPath = request.getContextPath();
            if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath))
            {
                path = path.substring(contextPath.length());
            }
            String suffix = path.substring("/v3/api-docs".length());
            return "forward:" + normalizeApiDocsPath() + suffix;
        }

        @GetMapping("/v3/api-docs.yaml")
        public String apiDocsYaml()
        {
            return "forward:" + normalizeApiDocsPath() + ".yaml";
        }

        private String normalizeApiDocsPath()
        {
            if (apiDocsPath == null || apiDocsPath.isBlank())
            {
                return "/v3/api-docs";
            }
            return apiDocsPath.startsWith("/") ? apiDocsPath : "/" + apiDocsPath;
        }
    }
}