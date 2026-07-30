package com.expensemanager.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.util.Map;

public class ExchangeRateService {
    private static final String API_URL = "https://open.er-api.com/v6/latest/VND";

    private static final Map<String, Double> fallbackRates = Map.of(
            "VND", 1.0, "EUR", 0.000038, "USD", 0.000041, "JPY", 0.0064
    );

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

    private static double getRateFromAPI(String currency) {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .timeout(java.time.Duration.ofSeconds(3))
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