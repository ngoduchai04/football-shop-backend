
package football_shop_backend.service;

import football_shop_backend.entity.Product;
import football_shop_backend.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    public Product getProductById(Integer productId) {
        Product product = productRepository.findById(productId);

        if (product == null) {
            throw new ResourceNotFoundException(
                "Sản phẩm không tồn tại"
            );
        }

        return product;
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Integer productId, Product product) {
    Product updatedProduct = productRepository.update(productId, product);

    if (updatedProduct == null) {
        throw new ResourceNotFoundException(
            "Sản phẩm không tồn tại"
        );
    }

    return updatedProduct;
}

    public boolean deleteProduct(Integer productId) {
    boolean deleted = productRepository.delete(productId);

    if (!deleted) {
        throw new ResourceNotFoundException(
            "Sản phẩm không tồn tại"
        );
    }

    return true;
}
}
