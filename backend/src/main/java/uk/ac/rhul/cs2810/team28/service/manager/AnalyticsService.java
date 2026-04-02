package uk.ac.rhul.cs2810.team28.service.manager;

import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.team28.dto.AnalyticsDTO;
import uk.ac.rhul.cs2810.team28.model.order.Order;
import uk.ac.rhul.cs2810.team28.model.order.OrderStatus;
import uk.ac.rhul.cs2810.team28.repository.order.OrderRepository;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Service for calculating analytics.
 */
@Service
public class AnalyticsService {
        private final OrderRepository orderRepository;

        /**
         * Constructor for AnalyticsService.
         * 
         * @param orderRepository the order repository
         */
        public AnalyticsService(OrderRepository orderRepository) {
                this.orderRepository = orderRepository;
        }

        /**
         * Gets analytics, including day profit and revenue, profit by catagory, and top performing items.
         * 
         * @return the analytics as dailyStats, catagoryStats and topItems
         */
        public AnalyticsDTO getAnalytics() {
                // get all orders
                Iterable<Order> allOrders = orderRepository.findAll();
                List<Order> orders = StreamSupport.stream(allOrders.spliterator(), false)
                                .filter(o -> o.getOrderStatus() == OrderStatus.SERVED || o.getTotalPrice() > 0)
                                .collect(Collectors.toList());

                // Group by day
                Map<String, List<Order>> ordersByDay = orders.stream()
                                .filter(o -> o.getCreatedAt() != null)
                                .collect(Collectors.groupingBy(
                                                o -> o.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE)));

                // calculate daily stats
                List<AnalyticsDTO.DailySummaryDTO> dailyStats = ordersByDay.entrySet().stream()
                                .map(entry -> {
                                        double dayRev = entry.getValue().stream().mapToDouble(Order::getTotalPrice)
                                                        .sum();
                                        double dayProfit = entry.getValue().stream()
                                                        .flatMap(o -> o.getOrderItems().stream())
                                                        .mapToDouble(item -> {
                                                            double price = item.getPriceAtOrderTime();
                                                            double cost = item.getCostPriceAtOrderTime();
                                                            
                                                            // Defensive: if cost snapshot is missing or obviously a bulk price, 
                                                            // use the current menu item unit cost
                                                            if (cost <= 0 || (item.getMenuItem() != null && cost >= item.getMenuItem().getCostPrice() && item.getMenuItem().getQuantityPerBulk() > 1)) {
                                                                cost = (item.getMenuItem() != null) ? item.getMenuItem().getUnitCostPrice() : cost;
                                                            }
                                                            
                                                            return (price - cost) * item.getQuantity();
                                                        })
                                                        .sum();
                                        return new AnalyticsDTO.DailySummaryDTO(entry.getKey(), dayRev, dayProfit);
                                })
                                .sorted(Comparator.comparing(AnalyticsDTO.DailySummaryDTO::getDate))
                                .collect(Collectors.toList());

                // Group by category
                Map<String, Double> profitByCategory = orders.stream()
                                .flatMap(o -> o.getOrderItems().stream())
                                .collect(Collectors.groupingBy(
                                                item -> item.getMenuItem().getCategory() != null
                                                                ? item.getMenuItem().getCategory().name()
                                                                : "OTHER",
                                                Collectors.summingDouble(item -> (item.getPriceAtOrderTime()
                                                                - item.getCostPriceAtOrderTime())
                                                                * item.getQuantity())));

                // calculate category stats
                List<AnalyticsDTO.CategoryProfitDTO> categoryStats = profitByCategory.entrySet().stream()
                                .map(e -> new AnalyticsDTO.CategoryProfitDTO(e.getKey(), e.getValue()))
                                .collect(Collectors.toList());

                // Top profitable items
                Map<String, AnalyticsDTO.ItemProfitDTO> itemMap = new HashMap<>();
                orders.stream().flatMap(o -> o.getOrderItems().stream()).forEach(item -> {
                        String name = item.getMenuItem().getName();
                        double price = item.getPriceAtOrderTime();
                        double cost = item.getCostPriceAtOrderTime();
                        
                        // Defensive check: ensure cost isn't accidentally a bulk price
                        if (cost <= 0 || (item.getMenuItem() != null && cost >= item.getMenuItem().getCostPrice() && item.getMenuItem().getQuantityPerBulk() > 1)) {
                            cost = (item.getMenuItem() != null) ? item.getMenuItem().getUnitCostPrice() : cost;
                        }
                        
                        double profit = (price - cost) * item.getQuantity();
                        int qty = item.getQuantity();
                        if (itemMap.containsKey(name)) {
                                AnalyticsDTO.ItemProfitDTO existing = itemMap.get(name);
                                itemMap.put(name, new AnalyticsDTO.ItemProfitDTO(name, existing.getProfit() + profit,
                                                existing.getQuantity() + qty));
                        } else {
                                itemMap.put(name, new AnalyticsDTO.ItemProfitDTO(name, profit, qty));
                        }
                });

                // calculate top items
                List<AnalyticsDTO.ItemProfitDTO> topItems = itemMap.values().stream()
                                .sorted(Comparator.comparingDouble(AnalyticsDTO.ItemProfitDTO::getProfit).reversed())
                                .limit(10)
                                .collect(Collectors.toList());

                return new AnalyticsDTO(dailyStats, categoryStats, topItems);
        }
}
