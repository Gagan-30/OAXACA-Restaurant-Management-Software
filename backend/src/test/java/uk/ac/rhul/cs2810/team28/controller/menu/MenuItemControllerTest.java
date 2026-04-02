package uk.ac.rhul.cs2810.team28.controller.menu;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import uk.ac.rhul.cs2810.team28.model.menu.MenuItem;
import uk.ac.rhul.cs2810.team28.repository.menu.MenuItemRepository;
import uk.ac.rhul.cs2810.team28.service.manager.PricingService;
import uk.ac.rhul.cs2810.team28.service.notification.NotificationService;

@ExtendWith(MockitoExtension.class)
class MenuItemControllerTest {

    @Mock private MenuItemRepository menuItemRepository;
    @Mock private SimpMessagingTemplate messagingTemplate;
    @Mock private PricingService pricingService;
    @Mock private NotificationService notificationService;

    @InjectMocks
    private MenuItemController menuItemController;

    private MenuItem testItem;

    @BeforeEach
    void setUp() {
        testItem = new MenuItem();
        testItem.setId(1L);
        testItem.setName("Burger");
        testItem.setCostPrice(5.0);
        testItem.setQuantityPerBulk(10);
        testItem.setSellingPrice(15.0);
        testItem.setQuantity(50);
        testItem.setAvailable(true);
    }

    // ==========================================
    // GET ALL MENU ITEMS TESTS
    // ==========================================

    @Test
    void getMenuItems_ReturnsList() {
        when(menuItemRepository.findAll()).thenReturn(List.of(testItem));

        List<MenuItem> result = menuItemController.getMenuItems();

        assertEquals(1, result.size());
        assertEquals("Burger", result.get(0).getName());
    }

    // ==========================================
    // GET IMAGE TESTS
    // ==========================================

    @Test
    void getImage_NullOrEmptyPath_ReturnsBadRequest() {
        assertEquals(HttpStatus.BAD_REQUEST, menuItemController.getImage(null).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, menuItemController.getImage("   ").getStatusCode());
    }

    @Test
    void getImage_FileDoesNotExist_ReturnsNotFound() {
        assertEquals(HttpStatus.NOT_FOUND, menuItemController.getImage("non_existent_file.png").getStatusCode());
    }

    @Test
    void getImage_ExceptionThrown_ReturnsNotFound() {
        // Passing an invalid path character (null byte) forces Path.of() to throw an exception
        assertEquals(HttpStatus.NOT_FOUND, menuItemController.getImage("invalid\u0000path").getStatusCode());
    }

    @Test
    void getImage_FileExists_ReturnsOkAndResource() throws Exception {
        // Create a temporary file to guarantee it exists and is readable
        Path tempFile = Files.createTempFile("test_image", ".png");
        Files.write(tempFile, "dummy content".getBytes());

        try {
            ResponseEntity<Resource> response = menuItemController.getImage(tempFile.toAbsolutePath().toString());

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            // It might detect as image/png or octet-stream depending on the OS, we just check it doesn't crash
            assertNotNull(response.getHeaders().getContentType());
        } finally {
            Files.deleteIfExists(tempFile); // Cleanup
        }
    }

    @Test
    void getImage_FileExistsButNoExtension_ReturnsOctetStream() throws Exception {
        // Temp file with no extension to force probeContentType to return null
        Path tempFile = Files.createTempFile("test_image_no_ext", "");
        Files.write(tempFile, "dummy content".getBytes());

        try {
            ResponseEntity<Resource> response = menuItemController.getImage(tempFile.toAbsolutePath().toString());

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(MediaType.APPLICATION_OCTET_STREAM, response.getHeaders().getContentType());
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    // ==========================================
    // ADD MENU ITEM (POST) TESTS
    // ==========================================

    @Test
    void addMenuItem_Success_QuantityGreaterThanZero() {
        when(pricingService.calculateUnitCost(5.0, 10)).thenReturn(0.5);
        when(pricingService.calculateProfitMargin(0.5, 15.0)).thenReturn(14.5);
        when(menuItemRepository.save(any(MenuItem.class))).thenReturn(testItem);

        ResponseEntity<?> response = menuItemController.addMenuItem(testItem);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(15.0, testItem.getPrice()); // Ensure price was synced with sellingPrice
        assertTrue(testItem.isAvailable());      // Quantity > 0, should remain true

        verify(messagingTemplate).convertAndSend(eq("/topic/menuitems"), any(MenuItem.class));
        verify(notificationService).notifyStockLevelUpdated(anyString());
    }

    @Test
    void addMenuItem_Success_QuantityIsZeroOrLess() {
        testItem.setQuantity(0); // Branch: quantity <= 0

        when(pricingService.calculateUnitCost(5.0, 10)).thenReturn(0.5);
        when(pricingService.calculateProfitMargin(0.5, 15.0)).thenReturn(14.5);
        when(menuItemRepository.save(any(MenuItem.class))).thenReturn(testItem);

        ResponseEntity<?> response = menuItemController.addMenuItem(testItem);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertFalse(testItem.isAvailable()); // Should be forced to false
    }

    @Test
    void addMenuItem_Success_QuantityIsNull() {
        testItem.setQuantity(null); // Branch: quantity != null (prevents NullPointerException)

        when(pricingService.calculateUnitCost(5.0, 10)).thenReturn(0.5);
        when(pricingService.calculateProfitMargin(0.5, 15.0)).thenReturn(14.5);
        when(menuItemRepository.save(any(MenuItem.class))).thenReturn(testItem);

        ResponseEntity<?> response = menuItemController.addMenuItem(testItem);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(testItem.isAvailable()); // Remains unchanged
    }

    @Test
    void addMenuItem_PricingValidationFails_ReturnsBadRequest() {
        doThrow(new IllegalArgumentException("Invalid Margin"))
                .when(pricingService).validatePricingInputs(anyDouble(), anyInt(), anyDouble());

        ResponseEntity<?> response = menuItemController.addMenuItem(testItem);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid Margin", response.getBody());
    }

    // ==========================================
    // UPDATE MENU ITEM (PUT) TESTS
    // ==========================================

    @Test
    void updateMenuItem_NotFound_ReturnsNotFound() {
        when(menuItemRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = menuItemController.updateMenuItem(99L, testItem);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void updateMenuItem_PricingValidationFails_ReturnsBadRequest() {
        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        doThrow(new IllegalArgumentException("Invalid Margin"))
                .when(pricingService).validatePricingInputs(anyDouble(), anyInt(), anyDouble());

        ResponseEntity<?> response = menuItemController.updateMenuItem(1L, testItem);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid Margin", response.getBody());
    }

    @Test
    void updateMenuItem_Success_QuantityGreaterThanZero() {
        MenuItem updateData = new MenuItem();
        updateData.setName("Updated Burger");
        updateData.setQuantity(20);
        updateData.setAvailable(true); // Should be copied over since quantity > 0

        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(pricingService.calculateUnitCost(anyDouble(), anyInt())).thenReturn(0.5);
        when(pricingService.calculateProfitMargin(anyDouble(), anyDouble())).thenReturn(14.5);
        when(menuItemRepository.save(any(MenuItem.class))).thenReturn(testItem);

        ResponseEntity<?> response = menuItemController.updateMenuItem(1L, updateData);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Updated Burger", testItem.getName());
        assertTrue(testItem.isAvailable());
        verify(messagingTemplate).convertAndSend(eq("/topic/menuitems"), any(MenuItem.class));
        verify(notificationService).notifyStockLevelUpdated(anyString());
    }

    @Test
    void updateMenuItem_Success_QuantityIsZeroOrLess() {
        MenuItem updateData = new MenuItem();
        updateData.setQuantity(0); // Branch: quantity <= 0
        updateData.setAvailable(true); // This should be ignored

        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(pricingService.calculateUnitCost(anyDouble(), anyInt())).thenReturn(0.5);
        when(pricingService.calculateProfitMargin(anyDouble(), anyDouble())).thenReturn(14.5);
        when(menuItemRepository.save(any(MenuItem.class))).thenReturn(testItem);

        ResponseEntity<?> response = menuItemController.updateMenuItem(1L, updateData);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertFalse(testItem.isAvailable()); // Forced to false despite updateData.isAvailable() being true
    }

    @Test
    void updateMenuItem_Success_QuantityIsNull() {
        MenuItem updateData = new MenuItem();
        updateData.setQuantity(null); // Branch: null check prevents NullPointerException
        updateData.setAvailable(true);

        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(pricingService.calculateUnitCost(anyDouble(), anyInt())).thenReturn(0.5);
        when(pricingService.calculateProfitMargin(anyDouble(), anyDouble())).thenReturn(14.5);
        when(menuItemRepository.save(any(MenuItem.class))).thenReturn(testItem);

        ResponseEntity<?> response = menuItemController.updateMenuItem(1L, updateData);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(testItem.isAvailable()); // Uses updatedData.isAvailable()
    }

    // ==========================================
    // DELETE MENU ITEM TESTS
    // ==========================================

    @Test
    void deleteMenuItem_NotFound_ReturnsNotFound() {
        when(menuItemRepository.existsById(99L)).thenReturn(false);

        ResponseEntity<Void> response = menuItemController.deleteMenuItem(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(menuItemRepository, never()).deleteById(anyLong());
    }

    @Test
    void deleteMenuItem_Exists_ReturnsNoContent() {
        when(menuItemRepository.existsById(1L)).thenReturn(true);

        ResponseEntity<Void> response = menuItemController.deleteMenuItem(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(menuItemRepository).deleteById(1L);
        verify(messagingTemplate).convertAndSend("/topic/menuitems/deleted", 1L);
        verify(notificationService).notifyStockLevelUpdated(anyString());
    }
}