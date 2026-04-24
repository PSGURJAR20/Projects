// AuthUser.java
// INTERFACE - defines what authentication must do
// OOP Concept: ABSTRACTION via Interface
// Any class that implements this MUST override login() and register()

public interface AuthUser {

    // Abstract methods - no body, must be implemented
    boolean login(String username, String password);
    boolean register(String username, String password, String name,
                     String rollNo, double budget);
    boolean isLoggedIn();
    void logout();
}
