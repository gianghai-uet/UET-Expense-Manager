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

    // Thiết lập đường dẫn cố định để lưu trữ file dữ liệu người dùng.
    private static final String USERS_FILE = "data/users.json";
    private final Gson gson = new Gson();
    private List<User> users;

    public AuthService() {
        // Tải danh sách người dùng ngay khi dịch vụ xác thực được khởi tạo.
        this.users = loadUsers();
    }

    private List<User> loadUsers() {
        try {
            File file = new File(USERS_FILE);
            // Nếu file chưa tồn tại thì trả về một danh sách rỗng để tránh lỗi.
            if (!file.exists()) {
                return new ArrayList<>();
            }

            try (Reader reader = new FileReader(file)) {
                Type listType = new TypeToken<ArrayList<User>>() {}.getType();
                List<User> result = gson.fromJson(reader, listType);
                return result != null ? result : new ArrayList<>();
            }
        } catch (IOException e) {
            // Trả về danh sách rỗng nếu quá trình đọc file gặp sự cố.
            return new ArrayList<>();
        }
    }

    // Xử lý logic đăng ký tài khoản cho người dùng mới.
    public boolean register(String username, String rawPassword) {
        // Chặn các trường hợp người dùng cố tình nhập toàn khoảng trắng.
        if (username == null || username.trim().isEmpty() || rawPassword == null || rawPassword.trim().isEmpty()) {
            return false;
        }

        String safeUsername = username.trim();

        // Kiểm tra xem tên đăng nhập này đã có ai sử dụng hay chưa.
        if (findUser(safeUsername) != null) {
            return false;
        }

        // Tạo chuỗi muối ngẫu nhiên và tiến hành băm mật khẩu để bảo mật.
        String salt = generateSalt();
        String hash = hashPassword(rawPassword, salt);

        // Thêm người dùng vào danh sách và ghi xuống ổ cứng.
        users.add(new User(safeUsername, hash, salt));
        saveUsers();

        return true;
    }

    // Thuật toán sinh ra một chuỗi byte ngẫu nhiên (salt) để chống tấn công dò mật khẩu.
    private String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    // Thực hiện băm mật khẩu thô kết hợp với muối bằng thuật toán SHA-256.
    private String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Base64.getDecoder().decode(salt));
            byte[] hashedBytes = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hashedBytes);
        } catch (Exception e) {
            // Báo lỗi nghiêm trọng nếu hệ thống không hỗ trợ thuật toán băm này.
            throw new RuntimeException("Lỗi khi băm mật khẩu.", e);
        }
    }

    // Tìm kiếm thông tin người dùng trong danh sách bằng tên đăng nhập.
    private User findUser(String username) {
        return users.stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }

    // Lưu toàn bộ danh sách tài khoản hiện có xuống file JSON.
    private void saveUsers() {
        try {
            // Tạo thư mục data nếu nó chưa tồn tại trên máy tính.
            Files.createDirectories(Paths.get("data"));

            try (Writer writer = new FileWriter(USERS_FILE)) {
                gson.toJson(users, writer);
            }
        } catch (IOException e) {
            throw new RuntimeException("Không thể lưu file người dùng.", e);
        }
    }

    // Xử lý logic đăng nhập, trả về true nếu tài khoản và mật khẩu khớp hoàn toàn.
    public boolean login(String username, String rawPassword) {
        if (username == null || rawPassword == null) {
            return false;
        }

        String safeUsername = username.trim();
        User user = findUser(safeUsername);

        // Nếu không tìm thấy người dùng thì từ chối truy cập.
        if (user == null) {
            return false;
        }

        // Băm thử mật khẩu người dùng vừa nhập với muối trong hệ thống để so sánh.
        String hash = hashPassword(rawPassword, user.getSalt());
        return hash.equals(user.getPasswordHash());
    }

    // Cung cấp đường dẫn tới file dữ liệu thu chi riêng biệt của từng tài khoản.
    public String getUserDataFile(String username) {
        return "data/" + username.trim() + "_transactions.csv";
    }
}