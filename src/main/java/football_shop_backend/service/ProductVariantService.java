package football_shop_backend.service;

import football_shop_backend.entity.ProductVariant;
import football_shop_backend.repository.ProductVariantRepository;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;


import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductVariantService {

    private final ProductVariantRepository productVariantRepository;

    public ProductVariantService(
            ProductVariantRepository productVariantRepository) {
        this.productVariantRepository = productVariantRepository;
    }

    // Lấy danh sách biến thể theo sản phẩms
    public List<ProductVariant> getVariantsByProductId(Integer productId) {
        return productVariantRepository.findByProductId(productId);
    }

    // Tạo biến thể sản phẩm
public ProductVariant createVariant(ProductVariant variant) {

    try {
        return productVariantRepository.save(variant);

    } catch (DuplicateKeyException exception) {

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Size hoặc SKU đã tồn tại",
                exception
        );
    }
}

    // Cập nhật thông tin biến thể sản phẩm
    public void updateVariant(
            Integer productId,
            Integer variantId,
            ProductVariant variant) {

        try {
            boolean updated = productVariantRepository.update(
                    productId,
                    variantId,
                    variant.getSize(),
                    variant.getSku()
            );

            if (!updated) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy biến thể sản phẩm"
                );
            }

        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Size hoặc SKU đã tồn tại",
                    exception
            );
        }
    }


    // Cập nhật số lượng tồn kho
public void updateStock(Integer variantId, Integer stockQuantity) {

    // Không cho phép số lượng tồn kho âm
    if (stockQuantity == null || stockQuantity < 0) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Số lượng tồn kho không hợp lệ"
        );
    }

    // Kiểm tra biến thể có tồn tại và cập nhật tồn kho
    boolean updated = productVariantRepository.updateStock(
            variantId,
            stockQuantity
    );

    if (!updated) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Không tìm thấy biến thể sản phẩm"
        );
    }
}

    // Xóa biến thể sản phẩm
    public void deleteVariant(Integer productId, Integer variantId) {

        boolean deleted = productVariantRepository.delete(
                productId,
                variantId
        );

        if (!deleted) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Không tìm thấy biến thể sản phẩm"
            );
        }
    }

}