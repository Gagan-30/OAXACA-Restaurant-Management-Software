package uk.ac.rhul.cs2810.team28.dto;

import java.util.List;

/**
 * DTO for aggregated analytics data.
 */
public class AnalyticsDTO {
    private List<DailySummaryDTO> dailyStats;
    private List<CategoryProfitDTO> categoryStats;
    private List<ItemProfitDTO> topItems;

    public AnalyticsDTO(List<DailySummaryDTO> dailyStats, List<CategoryProfitDTO> categoryStats, List<ItemProfitDTO> topItems) {
        this.dailyStats = dailyStats;
        this.categoryStats = categoryStats;
        this.topItems = topItems;
    }

    // Getters and setters
    public List<DailySummaryDTO> getDailyStats() {
        return dailyStats;
    }

    public List<CategoryProfitDTO> getCategoryStats() {
        return categoryStats;
    }

    public List<ItemProfitDTO> getTopItems() {
        return topItems;
    }

    public static class DailySummaryDTO {
        private String date;
        private double revenue;
        private double profit;

        public DailySummaryDTO(String date, double revenue, double profit) {
            this.date = date;
            this.revenue = revenue;
            this.profit = profit;
        }

        public String getDate() { return date; }
        public double getRevenue() { return revenue; }
        public double getProfit() { return profit; }
    }

    public static class CategoryProfitDTO {
        private String category;
        private double profit;

        public CategoryProfitDTO(String category, double profit) {
            this.category = category;
            this.profit = profit;
        }

        public String getCategory() { return category; }
        public double getProfit() { return profit; }
    }

    public static class ItemProfitDTO {
        private String name;
        private double profit;
        private int quantity;

        public ItemProfitDTO(String name, double profit, int quantity) {
            this.name = name;
            this.profit = profit;
            this.quantity = quantity;
        }

        public String getName() { return name; }
        public double getProfit() { return profit; }
        public int getQuantity() { return quantity; }
    }
}
