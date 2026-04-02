package uk.ac.rhul.cs2810.team28.controller.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.rhul.cs2810.team28.service.manager.PricingService;

/**
 * Unit tests for ManagerPricingController using Mockito.
 */
@ExtendWith(MockitoExtension.class)
public class ManagerPricingControllerTest {

    @Mock
    private PricingService pricingService;

    @InjectMocks
    private ManagerPricingController managerPricingController;

    /**
     * Verifies that getMinimumMargin correctly delegates to the PricingService.
     */
    @Test
    void getMinimumMargin_callsServiceAndReturnsValue() {
        when(pricingService.getMinimumMargin()).thenReturn(0.6);
        
        double result = managerPricingController.getMinimumMargin();
        
        assertEquals(0.6, result);
        verify(pricingService).getMinimumMargin();
    }

    /**
     * Verifies that setMinimumMargin correctly delegates to the PricingService.
     */
    @Test
    void setMinimumMargin_callsServiceWithCorrectValue() {
        managerPricingController.setMinimumMargin(0.45);
        
        verify(pricingService).setMinimumMargin(0.45);
    }
}
