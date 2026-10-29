package domain;

public class User {
	private String username;
    private String password;
    private String role; 
    private String email;
    
    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
    public User(String username, String password, String role, String email) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
    }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getEmail() { return email; }
    
    public void setEmail(String email) { this.email = email; }
    /**
     * Returns the address notifications should be sent to.
     * Uses the email if available, otherwise falls back to the username.
     *
     * @return the email if set, otherwise the username
     */
    public String getContactAddress() {
        return (email != null && !email.isEmpty()) ? email : username;
    }
}
