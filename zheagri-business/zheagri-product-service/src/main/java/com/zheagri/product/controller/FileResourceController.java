package com.zheagri.product.controller;

import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.zheagri.product.domain.FileResource;
import com.zheagri.product.service.serviceinterface.FileResourceService;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 商品文件资源接口。
 *
 * 负责农产品图片等业务文件的上传、预览、元数据查询和软删除。
 */
@RestController
@RequestMapping("/product/file-resources")
public class FileResourceController
{
    private static final long MAX_UPLOAD_SIZE = 5 * 1024 * 1024;

    private static final List<String> ALLOWED_IMAGE_TYPES = List.of("image/jpeg", "image/png", "image/webp", "image/gif");

    private final FileResourceService fileResourceService;

    @Value("${zheagri.upload-dir:uploads/zam}")
    private String uploadDir;

    public FileResourceController(FileResourceService fileResourceService)
    {
        this.fileResourceService = fileResourceService;
    }

    /**
     * 查询文件资源列表，供后台或业务页面按业务类型、上传人等条件检索。
     */
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, String> params)
    {
        return fileResourceService.list(params);
    }

    /**
     * 查询单个文件资源详情。
     */
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id)
    {
        return fileResourceService.detail(id);
    }

    /**
     * 上传农产品图片，并返回可直接用于前端展示的网关访问地址。
     */
    @PostMapping("/upload")
    public AjaxResult upload(@RequestParam("file") MultipartFile file) throws IOException
    {
        if (file == null || file.isEmpty())
        {
            return AjaxResult.error("上传文件不能为空");
        }
        if (file.getSize() > MAX_UPLOAD_SIZE)
        {
            return AjaxResult.error("图片大小不能超过5MB");
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "product-image" : file.getOriginalFilename());
        String extension = StringUtils.getFilenameExtension(originalName);
        String contentType = StringUtils.hasText(file.getContentType()) ? file.getContentType() : fallbackImageContentType(extension);
        if (!isAllowedImage(contentType, extension))
        {
            return AjaxResult.error("仅支持jpg、png、webp、gif图片");
        }

        String storedName = UUID.randomUUID().toString().replace("-", "") + (StringUtils.hasText(extension) ? "." + extension.toLowerCase() : ".jpg");
        Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);
        Path target = root.resolve(storedName).normalize();
        if (!target.startsWith(root))
        {
            return AjaxResult.error("文件路径非法");
        }
        file.transferTo(target);

        String url = "/agri/product/file-resources/raw/" + storedName;
        FileResource resource = new FileResource();
        resource.setBusinessType("product-image");
        resource.setBusinessId(0L);
        resource.setFileName(originalName);
        resource.setFileUrl(url);
        resource.setFileType(contentType);
        resource.setFileSize(file.getSize());
        resource.setUploaderId(0L);
        resource.setRemark(target.toString());
        resource.setCreateTime(LocalDateTime.now());
        resource.setUpdateTime(LocalDateTime.now());
        resource.setIsDeleted(0);

        boolean metadataSaved = true;
        try
        {
            fileResourceService.create(resource);
        }
        catch (RuntimeException e)
        {
            metadataSaved = false;
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("fileId", resource.getFileId());
        data.put("fileName", originalName);
        data.put("url", url);
        data.put("fileUrl", url);
        data.put("metadataSaved", metadataSaved);
        return AjaxResult.success(data);
    }

    /**
     * 预览上传后的本地文件，前端图片地址通过网关访问该入口。
     */
    @GetMapping("/raw/{fileName:.+}")
    public ResponseEntity<Resource> raw(@PathVariable String fileName) throws MalformedURLException
    {
        Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path file = root.resolve(fileName).normalize();
        if (!file.startsWith(root) || !Files.exists(file))
        {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new UrlResource(file.toUri());
        String contentType = contentType(file);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }

    /**
     * 新增文件资源元数据，适用于外部对象存储已完成上传后的登记。
     */
    @PostMapping
    public AjaxResult create(@RequestBody FileResource body)
    {
        return fileResourceService.create(body);
    }

    /**
     * 更新文件资源元数据。
     */
    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody FileResource body)
    {
        return fileResourceService.update(id, body);
    }

    /**
     * 软删除文件资源元数据。
     */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return fileResourceService.remove(id);
    }

    private boolean isAllowedImage(String contentType, String extension)
    {
        String type = contentType == null ? "" : contentType.toLowerCase();
        String ext = extension == null ? "" : extension.toLowerCase();
        return ALLOWED_IMAGE_TYPES.contains(type) || List.of("jpg", "jpeg", "png", "webp", "gif").contains(ext);
    }

    private String fallbackImageContentType(String extension)
    {
        String ext = extension == null ? "" : extension.toLowerCase();
        if ("png".equals(ext))
        {
            return "image/png";
        }
        if ("webp".equals(ext))
        {
            return "image/webp";
        }
        if ("gif".equals(ext))
        {
            return "image/gif";
        }
        return "image/jpeg";
    }

    private String contentType(Path file)
    {
        try
        {
            String detected = Files.probeContentType(file);
            return StringUtils.hasText(detected) ? detected : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
        catch (IOException e)
        {
            return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
    }
}
