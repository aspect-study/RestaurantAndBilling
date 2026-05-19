package app.model;

public class MenuItem {
	
	private String name;
	private double price;
	private int id;
	private String category;
	private String description;

	public MenuItem(int id, String name, double price, String category, String description) {
		this.id = id;
		this.name = name;
		this.price = price;
		this.category = category;
		this.description = description;
	}

	public int getId() { return id; }
	public String getName() { return name; }
	public double getPrice() { return price; }
	public String getCategory() { return category; }
	public String getDescription() { return description; }

	public void updatePrice(double newPrice) { this.price = newPrice; }
	public void updateName(String newName) { this.name = newName; }
	public void updateDescription(String newDescription) { this.description = newDescription; }
	public void updateCategory(String newCategory) { this.category = newCategory; }
	
}
