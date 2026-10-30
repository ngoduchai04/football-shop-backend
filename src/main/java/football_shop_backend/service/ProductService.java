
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
    return productRepository.findById(productId);
}

public Product createProduct(Product product) {
    return productRepository.save(product);
}

public Product updateProduct(Integer productId, Product product) {
    return productRepository.update(productId, product);
}
public boolean deleteProduct(Integer productId) {
    return productRepository.delete(productId);
}


}

