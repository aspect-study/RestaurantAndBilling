package app;

import java.io.IOException;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

import app.model.MenuItem;

// Main RestaurantBilling class
public class RestaurantBilling {

	private static ArrayList<MenuItem> menu = new ArrayList<>();
	private static Scanner scanner = new Scanner(System.in);
	private static int nextId = 1;

	public static void initializeMenu() {
		// Chicken Joy
		addMenuItem("1pc Chickenjoy Solo", 89.00, "Chicken Joy", "1pc Chickenjoy with rice");
		addMenuItem("2pc Chickenjoy Solo", 165.00, "Chicken Joy", "2pc Chickenjoy with rice");

		// Jolly Spaghetti
		addMenuItem("Jolly Spaghetti Solo", 55.00, "Spaghetti", "Sweet-style spaghetti with ground meat and hotdog");
		addMenuItem("Jolly Spaghetti Family", 175.00, "Spaghetti", "Family pan of our signature sweet-style spaghetti");

		// Yumburger
		addMenuItem("Yumburger", 45.00, "Burgers", "Classic Jollibee burger with patty and special dressing");
		addMenuItem("Cheesy Yumburger", 65.00, "Burgers", "Yumburger with added cheese slice");

		// Desserts
		addMenuItem("Peach Mango Pie", 45.00, "Desserts", "Crispy pie filled with peach and mango");
		addMenuItem("Chocolate Sundae", 39.00, "Desserts", "Vanilla soft serve with chocolate syrup");

		// Beverages
		addMenuItem("Pineapple Juice", 45.00, "Beverages", "Fresh pineapple juice");
		addMenuItem("Soft Drinks", 40.00, "Beverages", "Coca-Cola, Sprite, or Royal");
		addMenuItem("Coffee", 35.00, "Beverages", "Hot premium coffee");

		displayMenu();
	}

	private static void processNewOrder() {
	    try {
	        System.out.print("Enter server name: ");
	        String serverName = scanner.nextLine().trim();
	        if (serverName.isEmpty()) {
	            throw new IllegalArgumentException("Server name cannot be empty");
	        }

	        System.out.print("Enter table number: ");
	        int tableNumber = scanner.nextInt();
	        if (tableNumber <= 0) {
	            throw new IllegalArgumentException("Table number must be greater than 0");
	        }
	        scanner.nextLine(); // Clear buffer

	        Order order = new Order(serverName, tableNumber);

	        while (true) {
	            displayMenu();
	            System.out.println("\nAdd items to order (enter 0 to finish):");
	            System.out.print("Enter item ID: ");
	            int itemId = scanner.nextInt();

	            if (itemId == 0) {
	                if (order.calculateSubtotal() == 0) {
	                    System.out.println("Order must contain at least one item.");
	                    continue;
	                }
	                break;
	            }

	            MenuItem item = findMenuItem(itemId);
	            if (item == null) {
	                System.out.println("Invalid item ID. Please try again.");
	                continue;
	            }

	            System.out.print("Enter quantity: ");
	            int quantity = scanner.nextInt();
	            scanner.nextLine(); // Clear buffer

	            if (quantity <= 0) {
	                System.out.println("Invalid quantity. Please enter a positive number.");
	                continue;
	            }

	            order.addItem(item, quantity);
	            System.out.println("Item added to order.");
	        }

	        order.printBill();
	    } catch (InputMismatchException e) {
	        System.out.println("Invalid input. Please enter numeric values where required.");
	        scanner.nextLine(); // Clear the invalid input
	    } catch (IllegalArgumentException e) {
	        System.out.println("Error: " + e.getMessage());
	    } catch (Exception e) {
	        System.out.println("An error occurred: " + e.getMessage());
	    }
	}
	
	public static void clearSceen(){
		//Clears Screen in java
		try {
			if (System.getProperty("os.name").contains("Windows")) {
				new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
			}
		} catch (IOException | InterruptedException ex) {}
	}

	/**
	 * Displays the restaurant menu organized by categories.
	 * Each menu item shows its ID, name, price, and description.
	 */
	public static void displayMenu() {
		clearSceen();
		final int TABLE_WIDTH = 50;
		final String SEPARATOR = "=".repeat(TABLE_WIDTH);
		final String SUBSEPARATOR = "-".repeat(TABLE_WIDTH);
		final String CURRENCY = "₱";

		// Header formatting
		System.out.println("\n" + SEPARATOR);
		printCentered("JALIBI MENU", TABLE_WIDTH);
		System.out.println(SEPARATOR);

		// Format specifications for consistent column widths
		final String ITEM_FORMAT = "%-3d %-20s %s%-7.2f %s%n";
		final String HEADER_FORMAT = "%-3s %-20s %-8s %s%n";

		String currentCategory = "";

		// Group menu items by category and display
		for (MenuItem item : menu) {
			String category = item.getCategory();

			// Print category header when category changes
			if (!category.equals(currentCategory)) {
				currentCategory = category;
				System.out.println("\n" + category.toUpperCase());
				System.out.println(SUBSEPARATOR);
				System.out.printf(HEADER_FORMAT, 
						"ID", "Item", "Price", "Description");
				System.out.println(SUBSEPARATOR);
			}

			// Print formatted item details
			System.out.printf(ITEM_FORMAT,
					item.getId(),
					item.getName(),
					CURRENCY,
					item.getPrice(),
					item.getDescription());
		}

		// Footer
		System.out.println("\n" + SEPARATOR);
	}

	/**
	 * Helper method to center text within a given width.
	 * @param text The text to center
	 * @param width The total width to center within
	 */
	private static void printCentered(String text, int width) {
		int padding = (width - text.length()) / 2;
		String format = "%" + padding + "s%s%" + padding + "s%n";
		System.out.printf(format, "", text, "");
	}

	/**
	 * Manages the restaurant menu system, providing options to add, update, delete,
	 * and view menu items.
	 */
	private static void manageMenu() {
	    final String PROMPT = "Enter your choice: ";
	    
	    while (true) {
	        try {
	            displayMenuOptions();
	            int choice = getUserChoice(PROMPT);
	            
	            if (processMenuChoice(choice)) {
	                return;  // Exit if user chose to return to main menu
	            }
	        } catch (InputMismatchException e) {
	            handleInputError("Invalid input. Please enter a number.");
	        } catch (Exception e) {
	            handleInputError("An error occurred: " + e.getMessage());
	        }
	    }
	}

	/**
	 * Displays the menu management options.
	 */
	private static void displayMenuOptions() {
	    final String[] options = {
	        "Menu Management",
	        "1. Add new item",
	        "2. Update existing item",
	        "3. Delete item",
	        "4. View menu",
	        "5. Return to main menu"
	    };
	    
	    System.out.println("\n" + options[0]);
	    for (int i = 1; i < options.length; i++) {
	        System.out.println(options[i]);
	    }
	}

	/**
	 * Gets the user's menu choice.
	 * 
	 * @param prompt The prompt to display to the user
	 * @return The user's choice as an integer
	 * @throws InputMismatchException if input is not a valid integer
	 */
	private static int getUserChoice(String prompt) {
	    System.out.print(prompt);
	    int choice = scanner.nextInt();
	    scanner.nextLine(); // Clear buffer
	    return choice;
	}

	/**
	 * Processes the user's menu choice and executes the corresponding action.
	 * 
	 * @param choice The user's menu choice
	 * @return true if returning to main menu, false otherwise
	 */
	private static boolean processMenuChoice(int choice) {
	    switch (choice) {
	        case 1:
	            displayMenu();
	            addNewMenuItem();
				displayMenu();
	            break;
	        case 2:
	            displayMenu();
	            updateMenuItem();
				displayMenu();
	            break;
	        case 3:
	            displayMenu();
	            deleteMenuItem();
				displayMenu();
	            break;
	        case 4:
	            displayMenu();
	            break;
	        case 5:
	            return true;  // Return to main menu
	        default:
	            System.out.println("Invalid choice. Please try again.");
	    }
	    return false;
	}

	/**
	 * Handles input errors by displaying an error message and clearing the input buffer.
	 * 
	 * @param errorMessage The error message to display
	 */
	private static void handleInputError(String errorMessage) {
	    System.out.println(errorMessage);
	    scanner.nextLine(); // Clear invalid input
	}

	private static void addNewMenuItem() {
	    try {
	        System.out.println("\nAdd New Menu Item");
	        System.out.print("Enter item name: ");
	        String name = scanner.nextLine().trim();
	        if (name.isEmpty()) {
	            throw new IllegalArgumentException("Item name cannot be empty");
	        }

	        System.out.print("Enter price: ");
	        double price = scanner.nextDouble();
	        if (price <= 0) {
	            throw new IllegalArgumentException("Price must be greater than 0");
	        }
	        scanner.nextLine();

	        System.out.print("Enter category: ");
	        String category = scanner.nextLine().trim();
	        if (category.isEmpty()) {
	            throw new IllegalArgumentException("Category cannot be empty");
	        }

	        System.out.print("Enter description: ");
	        String description = scanner.nextLine().trim();
	        if (description.isEmpty()) {
	            throw new IllegalArgumentException("Description cannot be empty");
	        }

	        addMenuItem(name, price, category, description);
	        System.out.println("Item added successfully!");
	    } catch (InputMismatchException e) {
	        System.out.println("Invalid input. Please enter correct data types.");
	        scanner.nextLine();
	    } catch (IllegalArgumentException e) {
	        System.out.println("Error: " + e.getMessage());
	    }
	}

	private static void addMenuItem(String name, double price, String category, String description) {
		menu.add(new MenuItem(nextId++, name, price, category, description));
	}

	private static void updateMenuItem() {
	    try {
	        displayMenu();
	        System.out.print("\nEnter ID of item to update: ");
	        int id = scanner.nextInt();
	        scanner.nextLine();

	        MenuItem item = findMenuItem(id);
	        if (item == null) {
	            System.out.println("Item not found.");
	            return;
	        }

	        // Fixed duplicate printf parameters
	        System.out.println("Current item details:");
	        System.out.printf("Name: %s\nPrice: %.2f\nCategory: %s\nDescription: %s\n",
	                item.getName(), item.getPrice(), item.getCategory(), item.getDescription());

	        System.out.println("\nWhat would you like to update?");
	        System.out.println("1. Name");
	        System.out.println("2. Price");
	        System.out.println("3. Category");
	        System.out.println("4. Description");
	        System.out.print("Enter choice: ");

	        int choice = scanner.nextInt();
	        scanner.nextLine();

	        switch (choice) {
	            case 1:
	                System.out.print("Enter new name: ");
	                item.updateName(scanner.nextLine());
	                break;
	            case 2:
	                System.out.print("Enter new price: ");
	                double newPrice = scanner.nextDouble();
	                if (newPrice <= 0) {
	                    throw new IllegalArgumentException("Price must be greater than 0");
	                }
	                item.updatePrice(newPrice);
	                scanner.nextLine();
	                break;
	            case 3:
	                System.out.print("Enter new category: ");
	                String newCategory = scanner.nextLine().trim();
	                if (newCategory.isEmpty()) {
	                    throw new IllegalArgumentException("Category cannot be empty");
	                }
	                item.updateCategory(newCategory);
	                break;
	            case 4:
	                System.out.print("Enter new description: ");
	                String newDescription = scanner.nextLine().trim();
	                if (newDescription.isEmpty()) {
	                    throw new IllegalArgumentException("Description cannot be empty");
	                }
	                item.updateDescription(newDescription);
	                break;
	            default:
	                System.out.println("Invalid choice.");
	                return;
	        }
	        System.out.println("Item updated successfully!");
	    } catch (InputMismatchException e) {
	        System.out.println("Invalid input. Please enter correct data types.");
	        scanner.nextLine();
	    } catch (IllegalArgumentException e) {
	        System.out.println("Error: " + e.getMessage());
	    }
	}

	private static void deleteMenuItem() {
		try {
			displayMenu();
			System.out.print("\nEnter ID of item to delete: ");
			int id = scanner.nextInt();
			scanner.nextLine();

			MenuItem item = findMenuItem(id);
			if (item == null) {
				System.out.println("Item not found.");
				return;
			}

			System.out.printf("Are you sure you want to delete '%s'? (y/n): ", item.getName());
			String confirm = scanner.nextLine();
			if (confirm.equalsIgnoreCase("y")) {
				menu.removeIf(menuItem -> menuItem.getId() == id);
				System.out.println("Item deleted successfully!");
			}
		} catch (InputMismatchException e) {
			System.out.println("Invalid input. Please enter a valid ID.");
			scanner.nextLine();
		}
	}

	public static MenuItem findMenuItem(int id) {
		return menu.stream()
				.filter(item -> item.getId() == id)
				.findFirst()
				.orElse(null);
	}

	public static void main(String[] args) {
		initializeMenu();

		while (true) {
			try {
				System.out.println("\nRestaurant Management System");
				System.out.println("1. New Order");
				System.out.println("2. Manage Menu");
				System.out.println("3. View Menu");
				System.out.println("4. Exit");
				System.out.print("Enter your choice: ");

				int choice = scanner.nextInt();
				scanner.nextLine(); // Clear buffer

				switch (choice) {
				case 1:
					processNewOrder();
					break;
				case 2:
					manageMenu();
					break;
				case 3:
					displayMenu();
					break;
				case 4:
					System.out.println("Thank you for using our system!");
					scanner.close();
					return;
				default:
					System.out.println("Invalid choice. Please try again.");
				}
			} catch (InputMismatchException e) {
				System.out.println("Invalid input. Please enter a number.");
				scanner.nextLine(); // Clear invalid input
			} catch (Exception e) {
				System.out.println("An error occurred: " + e.getMessage());
				scanner.nextLine();
			}
		}
	}
}