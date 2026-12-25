package model;

/** @author Kadir Efe Bulut */
public abstract class Snack implements Billable {
    private static final int MAX_TEXT_LENGTH = 50;
    private static final double MAX_UNIT_PRICE = 10000;
    private static final int MAX_QUANTITY = 1000;
    
    private String itemID;
    private String name;
    private double unitPrice;
    private int quantity;
    
    public Snack(String itemID, String name, double unitPrice, int quantity) throws InvalidSnackException {
        setItemId(itemID);
        setName(name);
        setUnitPrice(unitPrice);
        setQuantity(quantity);
    	
    }
    
    //protected = alt sınıflarda mesela popcornun size alanı kullanabilsin diye
    protected static String validateText(String value, String fieldName) throws InvalidSnackException {
    	
    	if(value == null || value.trim().isEmpty()) {
    		throw new InvalidSnackException(fieldName + " cannot be empty.");
    	}
    	String trimmed = value.trim();
    	
    	if(trimmed.contains(";")) {
    		throw new InvalidSnackException(fieldName + " cannot contain ';'.");
    	}
    	
    	if(trimmed.length() > MAX_TEXT_LENGTH) {
    		throw new InvalidSnackException(fieldName + " cannot exceed 50 characters.");
    	}
    	return trimmed;
    }
    
    public void setItemId(String itemID) throws InvalidSnackException {
    	this.itemID = validateText(itemID, "Item ID");
    }
    
    public void setName(String name) throws InvalidSnackException {
    	this.name = validateText(name, "Name");
    }
    
    public void setUnitPrice(double unitPrice) throws InvalidSnackException {
        if (Double.isNaN(unitPrice) || unitPrice <= 0 || unitPrice > MAX_UNIT_PRICE) {
            throw new InvalidSnackException("Unit price must be between 0 and 10000.");
        }
        this.unitPrice = unitPrice;
    }

    public void setQuantity(int quantity) throws InvalidSnackException {
        if (quantity <= 0 || quantity > MAX_QUANTITY) {
            throw new InvalidSnackException("Quantity must be between 1 and 1000.");
        }
        this.quantity = quantity;
    }

    public String getItemId() {
    	return itemID; 
    }

    public String getName() {
    	return name; 
    }

    public double getUnitPrice() {
    	return unitPrice;
    }

    public int getQuantity() {
    	return quantity; 
    }

    @Override
    public abstract double calculateTotalCost();

    public abstract String toCsv();
}