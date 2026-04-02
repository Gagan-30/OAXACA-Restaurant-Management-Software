package uk.ac.rhul.cs2810.team28.model.payment;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Test class for BillStatus Enum
public class BillStatusTest {
  
  // TEST 1: verify Enum values are accesible
  @Test
  void enumValuesTest() {
    assertNotNull(BillStatus.OPEN);
    assertNotNull(BillStatus.READY_TO_PAY);
    assertNotNull(BillStatus.PAID);
  }
  
}
