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

    // Tỷ giá dự phòng (1 VND = ... Ngoại tệ) dùng khi rớt mạng
    private static final Map<String, Double> fallbackRates = Map.of(
            "VND", 1.0,
            "EUR", 0.000038,
            "USD", 0.000039,
            "JPY", 0.0064,
            "KRW", 0.054
    );

    /**
     * Hàm quy đổi trực tiếp số tiền từ Ngoại tệ sang VND
     */
    public static double convertToVND(double amount, String currency) {
        String currencyUpper = currency.toUpperCase();
        if (currencyUpper.equals("VND")) return amount;

        double rate = getRateFromAPI(currencyUpper);
        if (rate == -1.0) {
            System.err.println("Mất kết nối mạng! Dùng tỷ giá dự phòng.");
            rate = fallbackRates.getOrDefault(currencyUpper, -1.0);
        }
        if (rate == -1.0) {
            System.err.println("Không hỗ trợ loại tiền tệ: " + currencyUpper);
            return amount;
        }
        return amount / rate;
    }

    /**
     * Hàm lấy tỷ giá quy đổi (1 Ngoại tệ = bao nhiêu VND) để Controller sử dụng
     */
    public static double getRate(String fromCurrency, String toCurrency) throws Exception {
        if (fromCurrency.equalsIgnoreCase(toCurrency)) return 1.0;

        // Gọi hàm convertToVND cho 1 đơn vị ngoại tệ để lấy ra tỷ giá thực tế
        double converted = convertToVND(1.0, fromCurrency);
        return converted;
    }

    /**
     * Hàm ngầm định gọi API lấy tỷ giá
     */
    private static double getRateFromAPI(String currency) {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(3))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonObject rates = JsonParser.parseString(response.body())
                        .getAsJsonObject()
                        .getAsJsonObject("rates");

                if (rates != null && rates.has(currency)) {
                    return rates.get(currency).getAsDouble();
                }
            }
        } catch (Exception e) {
            System.err.println("Lỗi khi call API: " + e.getMessage());
        }
        return -1.0;
    }
}