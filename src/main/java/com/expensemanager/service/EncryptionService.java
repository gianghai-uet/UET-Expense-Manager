package com.expensemanager.service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Base64;

public class EncryptionService {

    // Đưa các thuật toán mã hóa lên làm hằng số để dễ quản lý và nâng cấp sau này.
    private static final String ALGORITHM_AES = "AES";
    private static final String HASH_SHA256 = "SHA-256";

    // Khoá mã hoá được tạo ra một cách độc lập từ mật khẩu của từng người dùng.
    private SecretKeySpec buildKey(String password) throws Exception {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu dùng để tạo khóa không được để trống.");
        }

        MessageDigest sha = MessageDigest.getInstance(HASH_SHA256);
        byte[] key = sha.digest(password.getBytes(StandardCharsets.UTF_8));
        byte[] key16 = new byte[16];

        // Cắt lấy 16 byte đầu tiên từ mã băm để làm khóa chuẩn cho thuật toán AES.
        System.arraycopy(key, 0, key16, 0, 16);
        return new SecretKeySpec(key16, ALGORITHM_AES);
    }

    public void encryptToFile(String plainText, String password, String filePath) throws Exception {
        if (plainText == null || filePath == null) {
            throw new IllegalArgumentException("Dữ liệu cần mã hóa và đường dẫn file không được để trống.");
        }

        Cipher cipher = Cipher.getInstance(ALGORITHM_AES);
        cipher.init(Cipher.ENCRYPT_MODE, buildKey(password));

        // Thực hiện mã hóa dữ liệu, sau đó chuyển sang định dạng Base64 để lưu file an toàn.
        byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        Files.write(Paths.get(filePath), Base64.getEncoder().encode(encrypted));
    }

    public String decryptFromFile(String password, String filePath) throws Exception {
        if (filePath == null || !Files.exists(Paths.get(filePath))) {
            throw new IllegalArgumentException("File không tồn tại hoặc đường dẫn không hợp lệ.");
        }

        // Đọc toàn bộ nội dung trong ổ cứng và giải mã ngược từ chuẩn Base64.
        byte[] fileContent = Files.readAllBytes(Paths.get(filePath));
        byte[] decoded = Base64.getDecoder().decode(fileContent);

        Cipher cipher = Cipher.getInstance(ALGORITHM_AES);
        cipher.init(Cipher.DECRYPT_MODE, buildKey(password));

        // Tiến hành giải mã mảng byte và dựng lại thành chuỗi văn bản nguyên thủy.
        byte[] decrypted = cipher.doFinal(decoded);
        return new String(decrypted, StandardCharsets.UTF_8);
    }
}