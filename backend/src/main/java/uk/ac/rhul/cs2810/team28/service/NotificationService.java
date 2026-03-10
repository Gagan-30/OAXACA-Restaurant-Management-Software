package uk.ac.rhul.cs2810.team28.service;

import org.springframework.stereotype.Service;
import uk.ac.rhul.cs2810.team28.model.Order;

/**
 * Service class handles sending notifications related to orders.
 */
@Service
public class NotificationService {
	
	/**
	   * Sends a notification when an order is ready.
	   *
	   * @param order the order that is ready
	   */
	  public void notifyWaiterOrderReady(Order order) {
	    System.out.println("Notification: Order " + order.getId() + " is ready for delivery.");
	  }
}
