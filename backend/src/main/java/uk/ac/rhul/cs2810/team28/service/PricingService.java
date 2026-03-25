package uk.ac.rhul.cs2810.team28.service;

import org.springframework.stereotype.Service;

@Service
public class PricingService {
  
  /**
   * Calculates the cost of manufacture per unit.
   * 
   * @param costPrice         the cost of a bulk purchase of a menu item.
   * @param quantityPerBulk   quantity received in a bulk buy.
   * @return the calculated unit cost.
   */
  public double calculateUnitCost(double costPrice, int quantityPerBulk) {
    return costPrice / quantityPerBulk;
  }
  
  /**
   * Calculates profit margin from unit cost and selling price.
   * @param unitCost          the cost of manufacture per unit.
   * @param sellingPrice      the current selling price of the menu item.
   * @return the calculated profit margin.
   */
  public double calculateProfitMargin(double unitCost, double sellingPrice) {
    return (sellingPrice - unitCost) / sellingPrice;
  }
  
  /**
   * Validates profit margin by checking if it is above 60%.
   * @param unitCost          the cost of manufacture per unit.
   * @param sellingPrice      the current selling price of the menu item.
   */
  public void validateMinimumMargin(double unitCost, double sellingPrice) {
    double margin = calculateProfitMargin(unitCost, sellingPrice);
      if (margin < 0.60) {
        throw new IllegalArgumentException("Profit margin must be at least 60%");
      }
  }
}

