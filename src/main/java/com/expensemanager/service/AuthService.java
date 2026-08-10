package com.expensemanager.service;

import com.expensemanager.model.User;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;

public class AuthService {
    // thiết lập tham số đầu vào
    private static final String USERS_FILE = "data/users.json"; //
    private final Gson gson = new Gson();
    private List<User> users;

    public AuthService() {
        this.users = loadUsers();
    }

    private List<User> loadUsers() {
    try {
        File file = new File(USERS_FILE);
        if (!file.exists()) return new ArrayList<>();

        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<User>>() {
            }.getType();
            List<User> result = gson.fromJson(reader, listType);
            return result != null ? result : new ArrayList<>();
        }
    } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    // Đăng ký user mới
    public boolean register(String username, String rawPassword) {
        if (findUser(username) != null) {
            return false;
        }

        String salt = generateSalt();
        String hash = hashPassword(rawPassword, salt);
        users.add(new User(username, hash, salt));
        saveUsers();
        return true;
    }

    private String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    private  String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Base64.getDecoder().decode(salt));
            byte[] hashedBytes = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hashedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi hh mật khẩu", e);
        }
    }

    private User findUser(String username) {
        return users.stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }

    private void saveUsers() {
        try {
            Files.createDirectories(Paths.get("data"));
            try (Writer writer = new FileWriter(USERS_FILE)) {
                gson.toJson(users, writer);
            }
        } catch (IOException e) {
            throw new RuntimeException("Không thể lưu file người dùng", e);
        }
    }

    // Đăng nhập tài khoản , hàm boolean trả về true nếu đúng tài khoản và mật khẩu
    public boolean login(String username, String rawPassword) {
        User user = findUser(username);
        if (user == null) return false;
        String hash = hashPassword(rawPassword, user.getSalt());
        return hash.equals(user.getPasswordHash());
    }

    public String getUserDataFile(String username) {
        return "data/" + username + "_transactions.csv";
    }
}



