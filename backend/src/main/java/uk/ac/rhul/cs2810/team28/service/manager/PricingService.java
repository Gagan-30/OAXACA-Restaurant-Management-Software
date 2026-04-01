package uk.ac.rhul.cs2810.team28.service.manager;

import org.springframework.stereotype.Service;

/**
 * Service for calculating pricing.
 */
@Service
public class PricingService {

  /**
   * Validates raw input values before any calculations occur.
   * 
   * @param costPrice double bulk cost price of unit
   * @param quantityPerBulk int amount of unit per bulk purchase
   * @param sellingPrice double selling price of item on menu
   */
  public void validatePricingInputs(double costPrice, int quantityPerBulk, double sellingPrice) {
    if (costPrice <= 0) {
      throw new IllegalArgumentException("Bulk cost price must be greater than zero.");
    }
    if (quantityPerBulk <= 0) {
      throw new IllegalArgumentException("Quantity per bulk must be greater than zero.");
    }
    if (sellingPrice <= 0) {
      throw new IllegalArgumentException("Selling price must be greater than zero.");
    }
  }

  /**
   * Calculates the cost of manufacture per unit.
   * 
   * @param costPrice       double cost of a bulk purchase of a menu item.
   * @param quantityPerBulk int quantity received in a bulk buy.
   * @return the calculated unit cost.
   */
  public double calculateUnitCost(double costPrice, int quantityPerBulk) {
    return costPrice / quantityPerBulk;
  }

  /**
   * Calculates profit margin from unit cost and selling price.
   * 
   * @param unitCost     double cost of manufacture per unit.
   * @param sellingPrice double current selling price of the menu item.
   * @return the calculated profit margin.
   */
  public double calculateProfitMargin(double unitCost, double sellingPrice) {
    return (sellingPrice - unitCost) / sellingPrice;
  }

  /**
   * Validates profit margin by checking if it is above 60%.
   * 
   * @param unitCost     double cost of manufacture per unit.
   * @param sellingPrice double current selling price of the menu item.
   */
  public void validateMinimumMargin(double unitCost, double sellingPrice) {
    double margin = calculateProfitMargin(unitCost, sellingPrice);
    if (margin < 0.60) {
      throw new IllegalArgumentException("Profit margin must be at least 60%");
    }
  }

}