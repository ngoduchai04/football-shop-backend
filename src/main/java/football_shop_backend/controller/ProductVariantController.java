package football_shop_backend.controller;

import football_shop_backend.entity.ProductVariant;
import football_shop_backend.service.ProductVariantService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/api/products/{productId}/variants")
public class ProductVariantController {

    private final ProductVariantService productVariantService;

    public ProductVariantController(
            ProductVariantService productVariantService) {
        this.productVariantService = productVariantService;
    }

    // Lấy danh sách biến thể của sản phẩm
    @GetMapping
    public List<ProductVariant> getVariants(
            @PathVariable Integer productId) {

        return productVariantService.getVariantsByProductId(productId);
    }

    // Tạo biến thể mới
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductVariant createVariant(
            @PathVariable Integer productId,
            @RequestBody ProductVariant variant) {

        variant.setProductId(productId);

        return productVariantService.createVariant(variant);
    }
    
    // Cập nhật thông tin biến thể sản phẩm
    @PutMapping("/{variantId}")
    public ResponseEntity<Map<String, String>> updateVariant(
            @PathVariable Integer productId,
            @PathVariable Integer variantId,
            @RequestBody ProductVariant variant) {

        productVariantService.updateVariant(
                productId,
                variantId,
                variant
        );

        return ResponseEntity.ok(
                Map.of("message", "Cập nhật biến thể thành công")
        );
    }
    
    // Xóa biến thể sản phẩm
    @DeleteMapping("/{variantId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVariant(
            @PathVariable Integer productId,
            @PathVariable Integer variantId) {

        productVariantService.deleteVariant(
                productId,
                variantId
        );
    }


}