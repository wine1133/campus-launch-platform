package com.campus.launch.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.campus.launch.common.ApiResponse;
import com.campus.launch.common.AppException;
import com.campus.launch.common.RequestUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class UploadController {
    private static final Set<String> ALLOWED = Set.of("pdf","doc","docx","ppt","pptx","xls","xlsx","png","jpg","jpeg","webp","zip","txt");
    private final Path uploadDir;

    public UploadController(@Value("${app.upload-dir}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @GetMapping("/health")
    public ApiResponse<Map<String,Object>> health() {
        return ApiResponse.ok(Map.of("status","UP","service","campus-launch"));
    }

    @PostMapping("/upload")
    public ApiResponse<Map<String,Object>> upload(HttpServletRequest request,@RequestParam("file") MultipartFile file) {
        RequestUser.from(request);
        if (file == null || file.isEmpty()) throw new AppException(400,"请选择文件");
        String original = FileUtil.getName(file.getOriginalFilename());
        String ext = FileUtil.extName(original).toLowerCase();
        if (!ALLOWED.contains(ext)) throw new AppException(400,"不支持这种文件格式");
        if (file.getSize() > 20L * 1024 * 1024) throw new AppException(400,"文件不能超过 20MB");
        try {
            Files.createDirectories(uploadDir);
            String filename = IdUtil.fastSimpleUUID() + "." + ext;
            Path target = uploadDir.resolve(filename).normalize();
            if (!target.startsWith(uploadDir)) throw new AppException(400,"文件名不合法");
            file.transferTo(target);
            return ApiResponse.ok(Map.of(
                "fileName",original,
                "url","/uploads/"+filename,
                "size",file.getSize()
            ));
        } catch (Exception ex) {
            throw new AppException(500,"文件上传失败");
        }
    }
}
