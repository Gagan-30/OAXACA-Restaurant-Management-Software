package uk.ac.rhul.cs2810.team28.dto;

import java.util.List;

/**
 * Data Transfer Object (DTO) for aggregated analytics data.
 */
public class AnalyticsDTO {
    private List<DailySummaryDTO> dailyStats;
    private List<CategoryProfitDTO> categoryStats;
    private List<ItemProfitDTO> topItems;

    /**
     * Creates a new analytics DTO.
     *
     * @param dailyStats    list of daily statistics
     * @param categoryStats list of category statistics
     * @param topItems      list of top items
     */
    public AnalyticsDTO(List<DailySummaryDTO> dailyStats, List<CategoryProfitDTO> categoryStats,
            List<ItemProfitDTO> topItems) {
        this.dailyStats = dailyStats;
        this.categoryStats = categoryStats;
        this.topItems = topItems;
    }

    /**
     * Gets the daily statistics.
     *
     * @return list of daily statistics
     */
    public List<DailySummaryDTO> getDailyStats() {
        return dailyStats;
    }

    /**
     * Gets the category statistics.
     *
     * @return list of category statistics
     */
    public List<CategoryProfitDTO> getCategoryStats() {
        return categoryStats;
    }

    /**
     * Gets the top items.
     *
     * @return list of top items
     */
    public List<ItemProfitDTO> getTopItems() {
        return topItems;
    }

    /**
     * Data Transfer Object (DTO) for daily summary statistics.
     */
    public static class DailySummaryDTO {
        private String date;
        private double revenue;
        private double profit;

        /**
         * Creates a new daily summary DTO.
         *
         * @param date    date of the summary
         * @param revenue revenue for the day
         * @param profit  profit for the day
         */
        public DailySummaryDTO(String date, double revenue, double profit) {
            this.date = date;
            this.revenue = revenue;
            this.profit = profit;
        }

        /**
         * Gets the date.
         *
         * @return date of the summary
         */
        public String getDate() {
            return date;
        }

        /**
         * Gets the revenue.
         *
         * @return revenue for the day
         */
        public double getRevenue() {
            return revenue;
        }

        /**
         * Gets the profit.
         *
         * @return profit for the day
         */
        public double getProfit() {
            return profit;
        }
    }

    /**
     * Data Transfer Object (DTO) for category profit statistics.
     */
    public static class CategoryProfitDTO {
        private String category;
        private double profit;

        /**
         * Creates a new category profit DTO.
         *
         * @param category category name
         * @param profit   profit for the category
         */
        public CategoryProfitDTO(String category, double profit) {
            this.category = category;
            this.profit = profit;
        }

        /**
         * Gets the category.
         *
         * @return category name
         */
        public String getCategory() {
            return category;
        }

        /**
         * Gets the profit.
         *
         * @return profit for the category
         */
        public double getProfit() {
            return profit;
        }
    }

    /**
     * Data Transfer Object (DTO) for item profit statistics.
     */
    public static class ItemProfitDTO {
        private String name;
        private double profit;
        private int quantity;

        /**
         * Creates a new item profit DTO.
         *
         * @param name     item name
         * @param profit   profit for the item
         * @param quantity quantity sold
         */
        public ItemProfitDTO(String name, double profit, int quantity) {
            this.name = name;
            this.profit = profit;
            this.quantity = quantity;
        }

        /**
         * Gets the item name.
         *
         * @return item name
         */
        public String getName() {
            return name;
        }

        /**
         * Gets the profit.
         *
         * @return profit for the item
         */
        public double getProfit() {
            return profit;
        }

        /**
         * Gets the quantity sold.
         *
         * @return quantity sold
         */
        public int getQuantity() {
            return quantity;
        }
    }
}
