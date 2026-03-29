package uk.ac.rhul.cs2810.team28.service.manager;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Simple tests for PricingService.
 */
public class PricingServiceTest {
	
	private PricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new PricingService();
    }

    // test valid pricing inputs do not throw exception
    @Test
    void validatePricingInputs_validInputs_noException() {
        assertDoesNotThrow(() -> {
            pricingService.validatePricingInputs(20.0, 5, 10.0);
        });
    }

    // test cost price less than or equal to zero throws exception
    @Test
    void validatePricingInputs_invalidCostPrice_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            pricingService.validatePricingInputs(0.0, 5, 10.0);
        });
    }

    // test quantity per bulk less than or equal to zero throws exception
    @Test
    void validatePricingInputs_invalidQuantityPerBulk_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            pricingService.validatePricingInputs(20.0, 0, 10.0);
        });
    }

    // test selling price less than or equal to zero throws exception
    @Test
    void validatePricingInputs_invalidSellingPrice_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            pricingService.validatePricingInputs(20.0, 5, 0.0);
        });
    }

    // test calculate unit cost returns correct result
    @Test
    void calculateUnitCost_returnsCorrectValue() {
        double result = pricingService.calculateUnitCost(20.0, 5);

        assertEquals(4.0, result);
    }

    // test calculate profit margin returns correct result
    @Test
    void calculateProfitMargin_returnsCorrectValue() {
        double result = pricingService.calculateProfitMargin(2.0, 10.0);

        assertEquals(0.8, result);
    }

    // test minimum margin above sixty percent does not throw exception
    @Test
    void validateMinimumMargin_validMargin_noException() {
        assertDoesNotThrow(() -> {
            pricingService.validateMinimumMargin(2.0, 10.0);
        });
    }

    // test minimum margin exactly sixty percent does not throw exception
    @Test
    void validateMinimumMargin_exactlySixtyPercent_noException() {
        assertDoesNotThrow(() -> {
            pricingService.validateMinimumMargin(4.0, 10.0);
        });
    }

    // test minimum margin below sixty percent throws exception
    @Test
    void validateMinimumMargin_belowSixtyPercent_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            pricingService.validateMinimumMargin(5.0, 10.0);
        });
    }
    
    

}
