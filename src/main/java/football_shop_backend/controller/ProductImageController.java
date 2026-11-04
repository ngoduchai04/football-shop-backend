package football_shop_backend.controller;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Ảnh đại diện vẫn nằm ở Products.ImageUrl; bảng này chỉ lưu ảnh bổ sung. */
@RestController
public class ProductImageController {
    private final JdbcTemplate jdbc;

    public ProductImageController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record ProductImage(Integer imageId, Integer productId,
                               String imageUrl, Integer sortOrder) {}
    public record ImageRequest(String imageUrl, Integer sortOrder) {}

    // Public: danh sách ảnh bổ sung, không bao gồm ảnh đại diện.
    @GetMapping("/api/products/{productId}/images")
    public List<ProductImage> getImages(@PathVariable Integer productId) {
        requireProduct(productId);
        return jdbc.query("""
            SELECT ImageId, ProductId, ImageUrl, SortOrder
            FROM dbo.ProductImages
            WHERE ProductId = ?
            ORDER BY SortOrder ASC, ImageId ASC
            """, (rs, rowNum) -> new ProductImage(
                rs.getInt("ImageId"), rs.getInt("ProductId"),
                rs.getString("ImageUrl"), rs.getInt("SortOrder")), productId);
    }

    // Admin: thêm ảnh phụ. Phải bảo vệ /api/admin/** bằng Spring Security.
    @PostMapping("/api/admin/products/{productId}/images")
    public ResponseEntity<ProductImage> addImage(
            @PathVariable Integer productId,
            @RequestBody ImageRequest request) {
        requireProduct(productId);
        if (request == null || request.imageUrl() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thiếu đường dẫn ảnh");
        }
        String url = request.imageUrl().trim();
        if (url.isBlank() || url.length() > 2048 ||
                !(url.startsWith("/images/") || url.startsWith("https://") || url.startsWith("http://"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "URL ảnh không hợp lệ");
        }
        int sortOrder = request.sortOrder() == null ? 0 : request.sortOrder();
        if (sortOrder < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "SortOrder không hợp lệ");
        }
        Integer imageId = jdbc.queryForObject("""
            INSERT INTO dbo.ProductImages (ProductId, ImageUrl, SortOrder)
            OUTPUT INSERTED.ImageId
            VALUES (?, ?, ?)
            """, Integer.class, productId, url, sortOrder);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new ProductImage(imageId, productId, url, sortOrder));
    }

    @DeleteMapping("/api/admin/products/{productId}/images/{imageId}")
    public ResponseEntity<Void> deleteImage(
            @PathVariable Integer productId, @PathVariable Integer imageId) {
        requireProduct(productId);
        int affected = jdbc.update("""
            DELETE FROM dbo.ProductImages
            WHERE ProductId = ? AND ImageId = ?
            """, productId, imageId);
        if (affected == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy ảnh");
        }
        return ResponseEntity.noContent().build();
    }

    private void requireProduct(Integer productId) {
        Integer count = jdbc.queryForObject("""
            SELECT COUNT(*) FROM dbo.Products
            WHERE ProductId = ? AND IsActive = 1
            """, Integer.class, productId);
        if (count == null || count == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm");
        }
    }
}
