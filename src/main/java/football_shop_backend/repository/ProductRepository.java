
package football_shop_backend.repository;

import football_shop_backend.entity.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;

import java.util.List;

@Repository
public class ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Product> findAll() {

        String sql = """
                SELECT
                    p.ProductId,
                    p.ProductName,
                    p.SKU,
                    p.Description,
                    p.Price,
                    p.ImageUrl,
                    c.CategoryName
                FROM dbo.Products p
                INNER JOIN dbo.Categories c
                    ON p.CategoryId = c.CategoryId
                WHERE p.IsActive = 1
                ORDER BY p.ProductId
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Product product = new Product();

            product.setProductId(rs.getInt("ProductId"));
            product.setProductName(rs.getString("ProductName"));
            product.setSku(rs.getString("SKU"));
            product.setDescription(rs.getString("Description"));
            product.setPrice(rs.getBigDecimal("Price"));
            product.setImageUrl(rs.getString("ImageUrl"));
            product.setCategoryName(rs.getString("CategoryName"));

            return product;
        });
    }
    
public Product findById(Integer productId) {
    String sql = """
            SELECT
                p.ProductId,
                p.ProductName,
                p.SKU,
                p.Description,
                p.Price,
                p.ImageUrl,
                c.CategoryName
            FROM dbo.Products p
            INNER JOIN dbo.Categories c
                ON p.CategoryId = c.CategoryId
            WHERE p.ProductId = ?
              AND p.IsActive = 1
            """;

    List<Product> products = jdbcTemplate.query(
            sql,
            (rs, rowNum) -> {
                Product product = new Product();

                product.setProductId(rs.getInt("ProductId"));
                product.setProductName(rs.getString("ProductName"));
                product.setSku(rs.getString("SKU"));
                product.setDescription(rs.getString("Description"));
                product.setPrice(rs.getBigDecimal("Price"));
                product.setImageUrl(rs.getString("ImageUrl"));
                product.setCategoryName(rs.getString("CategoryName"));

                return product;
            },
            productId
    );

    return products.isEmpty() ? null : products.get(0);
}

public Product save(Product product) {
    String sql = """
            INSERT INTO dbo.Products
                (CategoryId, ProductName, SKU, Description,
                 Price, ImageUrl, IsActive)
            VALUES (?, ?, ?, ?, ?, ?, 1)
            """;

    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcTemplate.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(
                sql,
                Statement.RETURN_GENERATED_KEYS
        );

        ps.setInt(1, product.getCategoryId());
        ps.setString(2, product.getProductName());
        ps.setString(3, product.getSku());
        ps.setString(4, product.getDescription());
        ps.setBigDecimal(5, product.getPrice());
        ps.setString(6, product.getImageUrl());

        return ps;
    }, keyHolder);

    Number generatedId = keyHolder.getKey();

    if (generatedId == null) {
        throw new IllegalStateException(
                "Không lấy được ProductId vừa tạo."
        );
    }

    return findById(generatedId.intValue());
}

public Product update(Integer productId, Product product) {
    String sql = """
            UPDATE dbo.Products
            SET CategoryId = ?,
                ProductName = ?,
                SKU = ?,
                Description = ?,
                Price = ?,
                ImageUrl = ?,
                UpdatedAt = SYSDATETIME()
            WHERE ProductId = ?
              AND IsActive = 1
            """;

    int rowsAffected = jdbcTemplate.update(
            sql,
            product.getCategoryId(),
            product.getProductName(),
            product.getSku(),
            product.getDescription(),
            product.getPrice(),
            product.getImageUrl(),
            productId
    );

    if (rowsAffected == 0) {
        return null;
    }

    return findById(productId);
}
public boolean delete(Integer productId) {
    String sql = """
            UPDATE dbo.Products
            SET IsActive = 0,
                UpdatedAt = SYSDATETIME()
            WHERE ProductId = ?
              AND IsActive = 1
            """;

    int rowsAffected = jdbcTemplate.update(sql, productId);

    return rowsAffected > 0;
}
}
