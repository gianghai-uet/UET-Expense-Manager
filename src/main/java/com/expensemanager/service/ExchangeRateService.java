package com.expensemanager.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.time.Duration;
import java.util.Map;

public class ExchangeRateService {

    private static final String API_URL = "https://open.er-api.com/v6/latest/VND";
    private static final int TIMEOUT_SECONDS = 3;

    // Bảng tỷ giá dự phòng dùng để cứu cánh khi hệ thống bị mất kết nối Internet.
    private static final Map<String, Double> FALLBACK_RATES = Map.of(
            "VND", 1.0,
            "EUR", 0.000038,
            "USD", 0.000039,
            "JPY", 0.0064,
            "KRW", 0.054
    );

    /**
     * Hàm quy đổi trực tiếp số tiền từ ngoại tệ sang tiền Việt Nam Đồng.
     */
    public static double convertToVND(double amount, String currency) {
        if (currency == null || currency.trim().isEmpty()) {
            return amount;
        }

        String currencyUpper = currency.trim().toUpperCase();

        // Trả về nguyên giá trị gốc nếu đồng tiền đang xét đã là VND.
        if ("VND".equals(currencyUpper)) {
            return amount;
        }

        double rate = getRateFromAPI(currencyUpper);

        // Nếu việc gọi API thất bại, hệ thống tự động chuyển sang sử dụng bảng tỷ giá dự phòng.
        if (rate == -1.0) {
            System.err.println("Mất kết nối mạng! Dùng tỷ giá dự phòng.");
            rate = FALLBACK_RATES.getOrDefault(currencyUpper, -1.0);
        }

        // Nếu loại tiền tệ không được hỗ trợ ở cả hai nguồn, giữ nguyên số tiền gốc để tránh sai số.
        if (rate == -1.0) {
            System.err.println("Không hỗ trợ quy đổi loại tiền tệ: " + currencyUpper + ".");
            return amount;
        }

        return amount / rate;
    }

    /**
     * Hàm tính toán tỷ giá quy đổi chéo giữa hai loại tiền tệ bất kỳ để Controller sử dụng.
     */
    public static double getRate(String fromCurrency, String toCurrency) throws Exception {
        if (fromCurrency == null || toCurrency == null) {
            throw new IllegalArgumentException("Loại tiền tệ cần quy đổi không được để trống.");
        }

        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return 1.0;
        }

        // Lợi dụng hàm convertToVND để lấy tỷ giá thực tế của 1 đơn vị ngoại tệ.
        return convertToVND(1.0, fromCurrency);
    }

    /**
     * Hàm chạy ngầm định để gọi API lấy tỷ giá mới nhất từ máy chủ bên ngoài.
     */
    private static double getRateFromAPI(String currency) {
        try {
            // Thiết lập thời gian chờ tối đa nhằm tránh làm treo ứng dụng nếu mạng quá chậm.
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // Đọc và bóc tách dữ liệu JSON nếu máy chủ trả về trạng thái phản hồi thành công.
            if (response.statusCode() == 200) {
                JsonObject rates = JsonParser.parseString(response.body())
                        .getAsJsonObject()
                        .getAsJsonObject("rates");

                if (rates != null && rates.has(currency)) {
                    return rates.get(currency).getAsDouble();
                }
            }
        } catch (Exception e) {
            // Ghi log lỗi ra bảng điều khiển thay vì ném ngoại lệ làm gián đoạn luồng chính của phần mềm.
            System.err.println("Lỗi khi kết nối API tỷ giá: " + e.getMessage() + ".");
        }

        // Trả về -1.0 như một cờ báo hiệu việc lấy tỷ giá đã thất bại.
        return -1.0;
    }
}