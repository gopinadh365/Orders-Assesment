package com.greenko;

import com.greenko.analytics.OrderAnalytics;
import com.greenko.model.Order;
import com.greenko.util.OrderLoader;

import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {

        List<Order> orders = OrderLoader.loadOrders("orders.csv");

        OrderAnalytics analytics = new OrderAnalytics(orders);

        System.out.println("Total Delivered Revenue: "
                + analytics.getTotalDeliveredRevenue());

        System.out.println("Revenue Per City: "
                + analytics.getRevenuePerCity());

        System.out.println("Top 3 Categories: "
                + analytics.getTop3CategoriesByRevenue());

        OrderAnalytics.AnalyticsResult result =
                analytics.computeAnalyticsInParallel();

        System.out.println("\nParallel Result:");
        System.out.println(result.totalRevenue);
        System.out.println(result.revenuePerCity);
        System.out.println(result.topCategories);
    }
}
