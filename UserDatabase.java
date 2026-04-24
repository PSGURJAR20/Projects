// UserDatabase.java
// Normal Class - acts as our "database" (stores users in HashMap)
// OOP Concept: ENCAPSULATION
// In real apps this would be MySQL - here we use HashMap as storage

import java.util.HashMap;

public class UserDatabase {

    // HashMap stores → username → Student object
    // username is the KEY, Student object is the VALUE
    private HashMap<String, Student> users;

    // HashMap stores → username → password
    private HashMap<String, String> passwords;

    // CONSTRUCTOR
    public UserDatabase() {
        users = new HashMap<>();
        passwords = new HashMap<>();

        // Add one default user for testing
        // So we don't have to register every time we run
        addDefaultUser();
    }

    // DEFAULT USER for testing
    private void addDefaultUser() {
        String defaultUsername = "rahul";
        String defaultPassword = "1234";
        Student defaultStudent = new Student("Rahul Sharma", 5000, "CS101");

        users.put(defaultUsername, defaultStudent);
        passwords.put(defaultUsername, defaultPassword);

        System.out.println("[INFO] Default user loaded: rahul / 1234");
    }

    // ==========================================
    // METHOD 1: addUser()
    // Saves new user to both HashMaps
    // ==========================================
    public boolean addUser(String username, String password,
                           String name, String rollNo, double budget) {

        // Check if username already exists
        if (users.containsKey(username)) {
            return false; // username taken
        }

        // Create new Student object
        Student newStudent = new Student(name, budget, rollNo);

        // Save in both maps
        users.put(username, newStudent);
        passwords.put(username, password);

        return true; // success
    }

    // ==========================================
    // METHOD 2: validateLogin()
    // Checks if username + password match
    // ==========================================
    public boolean validateLogin(String username, String password) {

        // Step 1: Does username exist?
        if (!users.containsKey(username)) {
            return false; // no such user
        }

        // Step 2: Does password match?
        String storedPassword = passwords.get(username);
        return storedPassword.equals(password);
    }

    // ==========================================
    // METHOD 3: getStudent()
    // Returns Student object for logged in user
    // ==========================================
    public Student getStudent(String username) {
        return users.get(username); // returns null if not found
    }

    // ==========================================
    // METHOD 4: usernameExists()
    // Check if username is already taken
    // ==========================================
    public boolean usernameExists(String username) {
        return users.containsKey(username);
    }

    // ==========================================
    // METHOD 5: getTotalUsers()
    // How many users registered
    // ==========================================
    public int getTotalUsers() {
        return users.size();
    }
}
