
package football_shop_backend.service;

import football_shop_backend.entity.Category;
import football_shop_backend.repository.CategoryRepository;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    public boolean updateCategory(Integer categoryId, Category category) {
        boolean updated = categoryRepository.update(categoryId, category);

        if (!updated) {
            throw new ResourceNotFoundException(
                "Danh mục không tồn tại"
            );
        }

        return true;
    }

    public boolean deleteCategory(Integer categoryId) {
        boolean deleted = categoryRepository.delete(categoryId);

        if (!deleted) {
            throw new ResourceNotFoundException(
                "Danh mục không tồn tại"
            );
        }

        return true;
    }
}
