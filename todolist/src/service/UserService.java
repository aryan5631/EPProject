package service;

import model.User;
import util.CustomExceptions.*;
import util.FileManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class UserService {
    private static final String USERS_FILE = "data/users.csv";
    private HashMap<String, User> users;
    private int nextId;

    public UserService() {
        users = new HashMap<>();
        nextId = 1;
        loadUsers();
    }

    private void loadUsers() {
        try {
            List<String> lines = FileManager.readFile(USERS_FILE);
            for (String line : lines) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    int id = Integer.parseInt(parts[0]);
                    User user = new User(id, parts[1], parts[2], parts[3]);
                    users.put(parts[1], user);
                    if (id >= nextId) {
                        nextId = id + 1;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
    }

    private void saveUsers() throws IOException {
        List<String> lines = new ArrayList<>();
        for (User user : users.values()) {
            lines.add(user.toCSV());
        }
        FileManager.writeFile(USERS_FILE, lines);
    }

    public User registerUser(String username, String password, String email) 
            throws DuplicateUserException {
        if (users.containsKey(username)) {
            throw new DuplicateUserException("Username already exists");
        }
        
        User user = new User(nextId++, username, password, email);
        users.put(username, user);
        try {
            saveUsers();
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
        return user;
    }

    public User login(String username, String password) throws UserNotFoundException {
        User user = users.get(username);
        if (user == null || !user.getPassword().equals(password)) {
            throw new UserNotFoundException("Invalid username or password");
        }
        return user;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }
}
