package com.expensemanager.service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.Base64;

public class EncryptionService {
    // Khoá mã hoá mật khẩu người dùng, mỗi 1 người có 1 khoá riêng
    private SecretKeySpec buildKey(String password) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] key = sha.digest(password.getBytes(StandardCharsets.UTF_8));
        byte[] key16 = new byte[16];
        System.arraycopy(key,0,key16,0,16);
        return new SecretKeySpec(key16,"AES");
    }

    public void encryptToFile(String plainText, String password, String filePath) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE,buildKey(password));
        byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        Files.write(Paths.get(filePath), Base64.getEncoder().encode(encrypted));
    }

    public String decryptFromFile(String password, String filePath) throws Exception {
        byte[] fileContent = Files.readAllBytes(Paths.get(filePath));
        byte[] decoded = Base64.getDecoder().decode(fileContent);
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE,buildKey(password));
        byte[] decrypted = cipher.doFinal(decoded);
        return new String(decrypted, StandardCharsets.UTF_8);
    }
}
