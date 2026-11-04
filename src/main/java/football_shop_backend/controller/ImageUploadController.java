package football_shop_backend.controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.Duration;

@RestController
@RequestMapping
public class ImageUploadController {

    private static final long MAX_FILE_BYTES = 5L * 1024 * 1024;
    private static final Pattern SAFE_FILE_NAME = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|webp)");

    private final Path uploadDirectory;

    // Nên cấu hình app.upload.dir bằng đường dẫn tuyệt đối, nằm ngoài thư mục Git.
    public ImageUploadController(@Value("${app.upload.dir:uploads}") String uploadDir) {
        this.uploadDirectory = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public record UploadResponse(String imageUrl, String fileName) {}

    // Admin upload file. Spring Security PHẢI bảo vệ /api/admin/**.
    @PostMapping(value = "/api/admin/uploads/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UploadResponse> uploadImage(@RequestPart("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chưa chọn ảnh");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Ảnh tối đa 5 MB");
        }

        String originalName = file.getOriginalFilename();
        String extension = extensionOf(originalName);

        if (!extension.equals("jpg") && !extension.equals("jpeg")
                && !extension.equals("png") && !extension.equals("webp")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chỉ hỗ trợ JPG, PNG, WebP");
        }
        if (!validImageSignature(file, extension)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nội dung file không phải ảnh hợp lệ");
        }
        if (extension.equals("jpeg")) extension = "jpg";

        String newName = UUID.randomUUID().toString() + "." + extension;
        Path target = uploadDirectory.resolve(newName).normalize();
        if (!target.startsWith(uploadDirectory)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên file không hợp lệ");
        }

        try {
            Files.createDirectories(uploadDirectory);
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, target);
            }
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Không thể lưu file ảnh trên server", ex);
        }

        // URL tuyệt đối giúp Vite (5173) đọc ảnh từ Spring Boot (8080).
        String imageUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/uploads/images/")
                .path(newName)
                .toUriString();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UploadResponse(imageUrl, newName));
    }

    // Public: trình duyệt xem ảnh bằng URL được lưu trong SQL Server.
    @GetMapping("/api/uploads/images/{fileName:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        if (!SAFE_FILE_NAME.matcher(fileName).matches()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy ảnh");
        }
        Path filePath = uploadDirectory.resolve(fileName).normalize();
        if (!filePath.startsWith(uploadDirectory) || !Files.isRegularFile(filePath)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy ảnh");
        }
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.isReadable()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không đọc được ảnh");
            }
            MediaType contentType = fileName.endsWith(".png")
                    ? MediaType.IMAGE_PNG
                    : fileName.endsWith(".webp")
                        ? MediaType.parseMediaType("image/webp")
                        : MediaType.IMAGE_JPEG;

            return ResponseEntity.ok()
                    .contentType(contentType)
                    .header("X-Content-Type-Options", "nosniff")
                    .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePublic())
                    .body(resource);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Không thể đọc ảnh", ex);
        }
    }

    private static String extensionOf(String name) {
        if (name == null) return "";
        int dot = name.lastIndexOf('.');
        if (dot < 0) return "";
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    // Không tin MIME do client gửi; kiểm tra chữ ký file JPEG / PNG / WebP.
    private static boolean validImageSignature(MultipartFile file, String extension) {
        byte[] head = new byte[12];
        try (InputStream stream = file.getInputStream()) {
            if (stream.readNBytes(head, 0, head.length) < head.length) return false;
        } catch (IOException ex) {
            return false;
        }
        if (extension.equals("jpg") || extension.equals("jpeg")) {
            return (head[0] & 0xff) == 0xff && (head[1] & 0xff) == 0xd8
                    && (head[2] & 0xff) == 0xff;
        }
        if (extension.equals("png")) {
            int[] magic = {137, 80, 78, 71, 13, 10, 26, 10};
            for (int i = 0; i < magic.length; i++) {
                if ((head[i] & 0xff) != magic[i]) return false;
            }
            return true;
        }
        return head[0] == 'R' && head[1] == 'I' && head[2] == 'F'
                && head[3] == 'F' && head[8] == 'W' && head[9] == 'E'
                && head[10] == 'B' && head[11] == 'P';
    }
}
