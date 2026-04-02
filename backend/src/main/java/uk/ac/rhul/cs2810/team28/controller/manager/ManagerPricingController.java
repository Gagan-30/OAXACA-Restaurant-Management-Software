package uk.ac.rhul.cs2810.team28.controller.manager;

import org.springframework.web.bind.annotation.*;
import uk.ac.rhul.cs2810.team28.service.manager.PricingService;

/**
 * Controller for managing pricing configurations, specifically the minimum profit margin.
 */
@RestController
@RequestMapping("/api/manager/pricing")
public class ManagerPricingController {

    private final PricingService pricingService;

    /**
     * Initializes the controller with the required pricing service.
     * 
     * @param pricingService the service handling pricing logic.
     */
    public ManagerPricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    /**
     * Fetches the current minimum profit margin.
     * 
     * @return the currently set minimum profit margin (e.g., 0.60).
     */
    @GetMapping("/margin")
    public double getMinimumMargin() {
        return pricingService.getMinimumMargin();
    }

    /**
     * Updates the minimum profit margin used for validating menu items.
     * 
     * @param margin the new margin to apply (e.g., 0.60 for 60%).
     */
    @PostMapping("/margin")
    public void setMinimumMargin(@RequestBody double margin) {
        pricingService.setMinimumMargin(margin);
    }
}
