package app;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.model.MenuItem;
import app.model.OrderItem;

public class Order {
	
	private ArrayList<OrderItem> items = new ArrayList<>();
	private String orderNumber;
	private LocalDateTime orderTime;
	private static final double TAX_RATE = 0.12; // 12% tax
	private String serverName;
	private int tableNumber;

	public Order(String serverName, int tableNumber) {
		this.orderTime = LocalDateTime.now();
		this.orderNumber = generateOrderNumber();
		this.serverName = serverName;
		this.tableNumber = tableNumber;
	}

	private String generateOrderNumber() {
		return orderTime.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" +
				String.format("%04d", (int)(Math.random() * 10000));
	}

	public void addItem(MenuItem item, int quantity) {
		items.add(new OrderItem(item, quantity));
	}

	public double calculateSubtotal() {
		return items.stream().mapToDouble(OrderItem::getSubtotal).sum();
	}

	public double calculateTax() {
		return calculateSubtotal() * TAX_RATE;
	}

	public double calculateTotal() {
		return calculateSubtotal() + calculateTax();
	}

	/**
	 * Prints a formatted restaurant bill including order details, items by category,
	 * and payment calculations.
	 * The bill includes restaurant information, order details, itemized list of orders,
	 * tax calculations, and tip suggestions.
	 */
	public void printBill() {
		// Table formatting constants
		final int TABLE_WIDTH = 48;
		final int ITEM_NAME_WIDTH = 20;
		final int QTY_WIDTH = 4;
		final int PRICE_WIDTH = 8;
		final int TOTAL_WIDTH = 8;

		// Formatting elements
		String separator = "=".repeat(TABLE_WIDTH);
		String dashedLine = "-".repeat(TABLE_WIDTH);

		// Print restaurant header
		System.out.println("\n" + separator);
		printCentered("JALIBI RESTAURANT", TABLE_WIDTH);
		printCentered("123 Pabili Street", TABLE_WIDTH);
		printCentered("City, State 12345", TABLE_WIDTH);
		printCentered("Tel: 02-123-4567", TABLE_WIDTH);
		System.out.println(separator);

		// Print order information
		System.out.printf("Order #: %-20s Table: %d%n", orderNumber, tableNumber);
		System.out.printf("Server: %-20s%n", serverName);
		System.out.printf("Date: %s%n",
				orderTime.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
		System.out.printf("Time: %s%n",
				orderTime.format(DateTimeFormatter.ofPattern("hh:mm:ss a")));

		// Print column headers
		System.out.println(dashedLine);
		System.out.printf("%-" + QTY_WIDTH + "s %-" + ITEM_NAME_WIDTH + "s %" +
				PRICE_WIDTH + "s %" + TOTAL_WIDTH + "s%n", "Qty", "Item", "Price", "Total");
		System.out.println(dashedLine);

		// Categorize items
		Map<String, List<OrderItem>> categorizedItems = new HashMap<>();
		for (OrderItem item : items) {
		    String category = item.getItem().getCategory();
		    
		    // Check if category exists, if not create new list
		    if (!categorizedItems.containsKey(category)) {
		        categorizedItems.put(category, new ArrayList<>());
		    }
		    
		    // Add item to its category's list
		    categorizedItems.get(category).add(item);
		}

		// Print items by category
		for (Map.Entry<String, List<OrderItem>> entry : categorizedItems.entrySet()) {
		    String category = entry.getKey();
		    List<OrderItem> itemsInCategory = entry.getValue();
		    
		    // Print category header
		    System.out.println("\n" + category.toUpperCase());
		    
		    // Print each item in the category
		    for (OrderItem item : itemsInCategory) {
		        String name = item.getItem().getName();
		        int quantity = item.getQuantity();
		        double price = item.getItem().getPrice();
		        double subtotal = item.getSubtotal();
		        
		        System.out.printf("%-4d %-20s $%7.2f $%7.2f%n",
		            quantity, name, price, subtotal);
		    }
		}

		// Print totals
		System.out.println(dashedLine);
		System.out.printf("Subtotal:%33.2f%n", calculateSubtotal());
		System.out.printf("Tax (%.0f%%):%32.2f%n", TAX_RATE * 100, calculateTax());
		System.out.println(dashedLine);
		System.out.printf("Total:%36.2f%n", calculateTotal());

		// Print tip suggestions
		double total = calculateTotal();
		System.out.println("\nSuggested Service Tip:");
		System.out.printf("5%%: ₱%-6.2f 8%%: ₱%-6.2f 10%%: ₱%-6.2f%n",
				total * 0.05, total * 0.08, total * 0.10);

		// Print footer
		System.out.println(separator);
		printCentered("Thank you for dining with us!", TABLE_WIDTH);
		printCentered("Please come again!", TABLE_WIDTH);
		System.out.println(separator + "\n");
	}

	private void printCentered(String text, int width) {
		int padding = (width - text.length()) / 2;
		System.out.println(" ".repeat(padding) + text);
	}

}
