
package football_shop_backend.controller;

import football_shop_backend.entity.Product;
import football_shop_backend.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }
    
@GetMapping("/{id}")
public Product getProductById(@PathVariable Integer id) {
    Product product = productService.getProductById(id);

    if (product == null) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Không tìm thấy sản phẩm với ID: " + id
        );
    }

    return product;
}

@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public Product createProduct(@RequestBody Product product) {
    return productService.createProduct(product);
}

@PutMapping("/{id}")
public Product updateProduct(
        @PathVariable Integer id,
        @RequestBody Product product) {

    Product updatedProduct = productService.updateProduct(id, product);

    if (updatedProduct == null) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Không tìm thấy sản phẩm với ID: " + id
        );
    }

    return updatedProduct;
}
@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteProduct(@PathVariable Integer id) {
    boolean deleted = productService.deleteProduct(id);

    if (!deleted) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Không tìm thấy sản phẩm với ID: " + id
        );
    }

    return ResponseEntity.noContent().build();
}


}
