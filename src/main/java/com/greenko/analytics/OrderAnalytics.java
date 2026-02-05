package com.greenko.analytics;

import com.greenko.model.Order;
import com.greenko.model.OrderStatus;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class OrderAnalytics {

    private final List<Order> orders;

    public OrderAnalytics(List<Order> orders) {
        this.orders = orders;
    }

    /* ---------------- Milestone 1 ---------------- */

    public double getTotalDeliveredRevenue() {
        return orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .mapToDouble(Order::getAmount)
                .sum();
    }

    public Map<String, Double> getRevenuePerCity() {
        return orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .collect(Collectors.groupingBy(
                        Order::getCity,
                        Collectors.summingDouble(Order::getAmount)
                ));
    }

    public Map<String, Double> getTop3CategoriesByRevenue() {
        return orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERED)
                .collect(Collectors.groupingBy(
                        Order::getCategory,
                        Collectors.summingDouble(Order::getAmount)
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(3)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a,b)->a,
                        LinkedHashMap::new
                ));
    }

    public AnalyticsResult computeAnalyticsInParallel()
            throws ExecutionException, InterruptedException {

        ExecutorService executor = Executors.newFixedThreadPool(3);

        try {
            Future<Double> totalRevenueFuture =
                    executor.submit(this::getTotalDeliveredRevenue);

            Future<Map<String, Double>> revenuePerCityFuture =
                    executor.submit(this::getRevenuePerCity);

            Future<Map<String, Double>> topCategoryFuture =
                    executor.submit(this::getTop3CategoriesByRevenue);

            return new AnalyticsResult(
                    totalRevenueFuture.get(),
                    revenuePerCityFuture.get(),
                    topCategoryFuture.get()
            );

        } finally {
            executor.shutdown();
        }
    }

    public static class AnalyticsResult {
        public final double totalRevenue;
        public final Map<String, Double> revenuePerCity;
        public final Map<String, Double> topCategories;

        public AnalyticsResult(double totalRevenue,
                               Map<String, Double> revenuePerCity,
                               Map<String, Double> topCategories) {
            this.totalRevenue = totalRevenue;
            this.revenuePerCity = revenuePerCity;
            this.topCategories = topCategories;
        }
    }
}
