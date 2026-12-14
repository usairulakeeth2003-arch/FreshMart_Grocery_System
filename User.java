public abstract class User {
    private final String username;
    private String password;
    protected String fullName;
    protected String contactNumber;
    protected String email;

    protected User(String username, String password, String fullName, String contactNumber, String email) {
        if (blank(username) || password == null || password.length() < 6 || blank(fullName))
            throw new IllegalArgumentException("Username, full name and a password of at least 6 characters are required.");
        this.username = username.trim();
        this.password = password;
        this.fullName = fullName.trim();
        this.contactNumber = contactNumber == null ? "" : contactNumber.trim();
        this.email = email == null ? "" : email.trim();
    }

    private boolean blank(String value) { return value == null || value.trim().isEmpty(); }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public boolean authenticate(String password) { return this.password.equals(password); }
    public void changePassword(String newPassword) {
        if (newPassword == null || newPassword.length() < 6) throw new IllegalArgumentException("Password must contain at least 6 characters.");
        password = newPassword;
    }
}
