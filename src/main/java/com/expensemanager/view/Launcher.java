package com.expensemanager.view;

/**
 * Lớp mồi đóng vai trò điểm neo để khởi động phần mềm.
 * Kỹ thuật này giúp vòng tránh lỗi thiếu cấu hình thư viện module của JavaFX trên các máy tính khác nhau.
 */
public class Launcher {

    /**
     * Điểm mồi khởi chạy chương trình chính.
     */
    public static void main(String[] args) {
        MainApp.main(args);
    }
}