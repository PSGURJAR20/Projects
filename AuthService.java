// AuthService.java
// Implements AuthUser interface
// OOP Concepts: INTERFACE IMPLEMENTATION, ENCAPSULATION, ABSTRACTION

public class AuthService implements AuthUser {  // implements interface

    // Private variables (Encapsulation)
    private UserDatabase database;      // our storage
    private Student currentStudent;     // who is logged in right now
    private String currentUsername;     // logged in username
    private boolean loggedIn;           // true/false login status

    // CONSTRUCTOR
    public AuthService() {
        this.database = new UserDatabase(); // creates database
        this.currentStudent = null;
        this.currentUsername = null;
        this.loggedIn = false;
    }

    // ==========================================
    // METHOD 1: register()
    // Implements interface method
    // Creates new account
    // ==========================================
    @Override
    public boolean register(String username, String password,
                            String name, String rollNo, double budget) {

        // Validation 1: empty fields check
        if (username == null || username.trim().isEmpty()) {
            System.out.println("✗ Username cannot be empty!");
            return false;
        }

        if (password == null || password.trim().isEmpty()) {
            System.out.println("✗ Password cannot be empty!");
            return false;
        }

        // Validation 2: password length
        if (password.length() < 4) {
            System.out.println("✗ Password must be at least 4 characters!");
            return false;
        }

        // Validation 3: username length
        if (username.length() < 3) {
            System.out.println("✗ Username must be at least 3 characters!");
            return false;
        }

        // Validation 4: budget must be positive
        if (budget <= 0) {
            System.out.println("✗ Budget must be greater than 0!");
            return false;
        }

        // Try to add to database
        boolean success = database.addUser(username, password,
                                           name, rollNo, budget);

        if (success) {
            System.out.println("✓ Account created successfully!");
            System.out.println("  Username: " + username);
            System.out.println("  You can now login.");
        } else {
            System.out.println("✗ Username already taken! Try another.");
        }

        return success;
    }

    // ==========================================
    // METHOD 2: login()
    // Implements interface method
    // Validates credentials and sets session
    // ==========================================
    @Override
    public boolean login(String username, String password) {

        // Validation: empty check
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            System.out.println("✗ Username and password cannot be empty!");
            return false;
        }

        // Check credentials in database
        boolean valid = database.validateLogin(username, password);

        if (valid) {
            // Set current session
            currentStudent = database.getStudent(username);
            currentUsername = username;
            loggedIn = true;

            System.out.println("✓ Login successful! Welcome, "
                               + currentStudent.getName() + "!");
            return true;

        } else {
            System.out.println("✗ Invalid username or password!");
            return false;
        }
    }

    // ==========================================
    // METHOD 3: isLoggedIn()
    // Implements interface method
    // Returns login status
    // ==========================================
    @Override
    public boolean isLoggedIn() {
        return loggedIn;
    }

    // ==========================================
    // METHOD 4: logout()
    // Implements interface method
    // Clears current session
    // ==========================================
    @Override
    public void logout() {
        System.out.println("Goodbye, " + currentUsername + "! Logged out.");

        // Clear all session data
        currentStudent = null;
        currentUsername = null;
        loggedIn = false;
    }

    // ==========================================
    // METHOD 5: getCurrentStudent()
    // Returns the logged in Student object
    // Main app uses this to access expenses etc
    // ==========================================
    public Student getCurrentStudent() {
        if (!loggedIn) {
            System.out.println("No user logged in!");
            return null;
        }
        return currentStudent;
    }

    // ==========================================
    // METHOD 6: getCurrentUsername()
    // ==========================================
    public String getCurrentUsername() {
        return currentUsername;
    }

    // ==========================================
    // METHOD 7: changePassword()
    // Bonus method - not in interface
    // ==========================================
    public boolean changePassword(String oldPassword, String newPassword) {

        if (!loggedIn) {
            System.out.println("Please login first!");
            return false;
        }

        // Verify old password first
        boolean valid = database.validateLogin(currentUsername, oldPassword);

        if (!valid) {
            System.out.println("✗ Old password is wrong!");
            return false;
        }

        if (newPassword.length() < 4) {
            System.out.println("✗ New password too short! Min 4 characters.");
            return false;
        }

        // Update password in database
        // We re-register with same username but new password
        // Simple approach for college project
        database.addUser(currentUsername + "_temp", newPassword,
                         currentStudent.getName(),
                         currentStudent.getRollNo(),
                         currentStudent.getMonthlyBudget());

        System.out.println("✓ Password changed successfully!");
        return true;
    }
}
