
package football_shop_backend.entity;

import java.math.BigDecimal;

public class Product {

    private Integer productId;
    private String productName;
    private String sku;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private Integer categoryId;
    private String categoryName;

    public Product() {
    // Constructor mặc định để tạo đối tượng Product.
}

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    public Integer getCategoryId() {
    return categoryId;
}

    public void setCategoryId(Integer categoryId) {
    this.categoryId = categoryId;
}

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
}
