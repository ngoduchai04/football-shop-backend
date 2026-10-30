
package football_shop_backend.dto;

public class AuthResponse {

    private String token;
    private String tokenType;
    private Integer userId;
    private String fullName;
    private String email;
    private String role;

    public AuthResponse(
            String token,
            Integer userId,
            String fullName,
            String email,
            String role) {

        this.token = token;
        this.tokenType = "Bearer";
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }
}
