
package football_shop_backend.controller;

import football_shop_backend.service.ProductVariantService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/variants")
public class ProductVariantStockController {

    private final ProductVariantService productVariantService;

    public ProductVariantStockController(
            ProductVariantService productVariantService) {
        this.productVariantService = productVariantService;
    }

    // Cập nhật số lượng tồn kho
    @PutMapping("/{variantId}/stock")
    public ResponseEntity<Map<String, String>> updateStock(
            @PathVariable Integer variantId,
            @RequestBody Map<String, Integer> request) {

        Integer stockQuantity = request.get("stockQuantity");

        productVariantService.updateStock(
                variantId,
                stockQuantity
        );

        return ResponseEntity.ok(
                Map.of("message", "Cập nhật tồn kho thành công")
        );
    }
}
