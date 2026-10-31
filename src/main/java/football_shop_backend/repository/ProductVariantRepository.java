package football_shop_backend.repository;

import football_shop_backend.entity.ProductVariant;
import java.sql.PreparedStatement;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class ProductVariantRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProductVariantRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Lấy danh sách biến thể theo sản phẩm
    public List<ProductVariant> findByProductId(Integer productId) {

        String sql = """
                SELECT VariantId, ProductId, Size, SKU, StockQuantity
                FROM dbo.ProductVariants
                WHERE ProductId = ?
                ORDER BY VariantId
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            ProductVariant variant = new ProductVariant();

            variant.setVariantId(rs.getInt("VariantId"));
            variant.setProductId(rs.getInt("ProductId"));
            variant.setSize(rs.getString("Size"));
            variant.setSku(rs.getString("SKU"));
            variant.setStockQuantity(rs.getInt("StockQuantity"));

            return variant;
        }, productId);
    }

    // Thêm biến thể sản phẩm
    public ProductVariant save(ProductVariant variant) {

        String sql = """
                INSERT INTO dbo.ProductVariants
                (ProductId, Size, SKU, StockQuantity)
                VALUES (?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql,
                    new String[]{"VariantId"}
            );

            ps.setInt(1, variant.getProductId());
            ps.setString(2, variant.getSize());
            ps.setString(3, variant.getSku());
            ps.setInt(4, variant.getStockQuantity());

            return ps;
        }, keyHolder);

        Number generatedKey = keyHolder.getKey();

         if (generatedKey == null) {
             throw new IllegalStateException(
            "Không thể lấy VariantId sau khi tạo biến thể"
    );
}

        variant.setVariantId(generatedKey.intValue());

        return variant;
    }
    // Cập nhật số lượng tồn kho
    public boolean updateStock(Integer variantId, Integer stockQuantity) {

    String sql = """
            UPDATE dbo.ProductVariants
            SET StockQuantity = ?
            WHERE VariantId = ?
            """;

    int rowsAffected = jdbcTemplate.update(
            sql,
            stockQuantity,
            variantId
    );

    return rowsAffected > 0;
}

    // Cập nhật thông tin biến thể sản phẩm
    public boolean update(
            Integer productId,
            Integer variantId,
            String size,
            String sku) {

        String sql = """
                UPDATE dbo.ProductVariants
                SET Size = ?, SKU = ?
                WHERE ProductId = ? AND VariantId = ?
                """;

        int rowsAffected = jdbcTemplate.update(
                sql,
                size,
                sku,
                productId,
                variantId
        );

        return rowsAffected > 0;
    }
    
    // Xóa biến thể sản phẩm
    public boolean delete(Integer productId, Integer variantId) {

        String sql = """
                DELETE FROM dbo.ProductVariants
                WHERE ProductId = ? AND VariantId = ?
                """;

        int rowsAffected = jdbcTemplate.update(
                sql,
                productId,
                variantId
        );

        return rowsAffected > 0;
    }

    // Trừ tồn kho an toàn khi đặt hàng
    public boolean decreaseStock(
            Integer variantId,
            Integer quantity) {

        String sql = """
            UPDATE dbo.ProductVariants
            SET StockQuantity = StockQuantity - ?
            WHERE VariantId = ?
              AND StockQuantity >= ?
            """;

        int rowsAffected = jdbcTemplate.update(
            sql,
            quantity,
            variantId,
            quantity
        );

        return rowsAffected > 0;
    }


}