
package football_shop_backend.repository;

import football_shop_backend.entity.Category;
import java.util.List;
import org.springframework.jdbc.support.GeneratedKeyHolder;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CategoryRepository {
    private static final String CATEGORY_ID_COLUMN = "CategoryId";

    private final JdbcTemplate jdbcTemplate;

    public CategoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Category> findAll() {
        String sql = """
                SELECT CategoryId, CategoryName, Description, IsActive
                FROM dbo.Categories
                WHERE IsActive = 1
                ORDER BY CategoryId
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Category category = new Category();

            category.setCategoryId(rs.getInt(CATEGORY_ID_COLUMN));
            category.setCategoryName(rs.getString("CategoryName"));
            category.setDescription(rs.getString("Description"));
            category.setIsActive(rs.getBoolean("IsActive"));

            return category;
        });
    }
    
public Category save(Category category) {
    String sql = """
            INSERT INTO dbo.Categories
                (CategoryName, Description, IsActive)
            VALUES (?, ?, 1)
            """;

    GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
            new org.springframework.jdbc.support.GeneratedKeyHolder();

    jdbcTemplate.update(connection -> {
    java.sql.PreparedStatement ps = connection.prepareStatement(
            sql,
            new String[] {CATEGORY_ID_COLUMN}
    );

        ps.setString(1, category.getCategoryName());
        ps.setString(2, category.getDescription());

        return ps;
    }, keyHolder);

    Number key = keyHolder.getKey();

    if (key == null) {
        throw new IllegalStateException(
                "Không lấy được CategoryId sau khi thêm danh mục"
        );
    }

    int categoryId = key.intValue();

    String selectSql = """
            SELECT CategoryId, CategoryName, Description, IsActive
            FROM dbo.Categories
            WHERE CategoryId = ?
            """;

    return jdbcTemplate.queryForObject(selectSql, (rs, rowNum) -> {
        Category result = new Category();

        result.setCategoryId(rs.getInt(CATEGORY_ID_COLUMN));
        result.setCategoryName(rs.getString("CategoryName"));
        result.setDescription(rs.getString("Description"));
        result.setIsActive(rs.getBoolean("IsActive"));

        return result;
    }, categoryId);
}
public boolean update(Integer categoryId, Category category) {
    String sql = """
            UPDATE dbo.Categories
            SET CategoryName = ?,
                Description = ?
            WHERE CategoryId = ?
              AND IsActive = 1
            """;

    int rowsAffected = jdbcTemplate.update(
            sql,
            category.getCategoryName(),
            category.getDescription(),
            categoryId
    );

    return rowsAffected > 0;
}

public boolean delete(Integer categoryId) {
    String sql = """
            UPDATE dbo.Categories
            SET IsActive = 0
            WHERE CategoryId = ?
              AND IsActive = 1
            """;

    int rowsAffected = jdbcTemplate.update(sql, categoryId);

    return rowsAffected > 0;
}

}
