
package football_shop_backend.controller;

import football_shop_backend.entity.Category;
import football_shop_backend.service.CategoryService;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<Category> getAllCategories() {
        return categoryService.getAllCategories();
    }
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Category createCategory(@RequestBody Category category) {
    return categoryService.createCategory(category);
}
    @PutMapping("/{id}")
public ResponseEntity<String> updateCategory(
        @PathVariable Integer id,
        @RequestBody Category category) {

    boolean updated = categoryService.updateCategory(id, category);

    if (!updated) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok("Cập nhật danh mục thành công");
}

@DeleteMapping("/{id}")
public ResponseEntity<String> deleteCategory(@PathVariable Integer id) {

    boolean deleted = categoryService.deleteCategory(id);

    if (!deleted) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok("Xóa danh mục thành công");
}

}
