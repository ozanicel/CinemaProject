package model;

/** @author Kadir Efe Bulut */
public class Popcorn extends Snack {

    private static final double MEDIUM_MULTIPLIER = 1.3;
    private static final double LARGE_MULTIPLIER = 1.6;
    private static final double CARAMEL_FEE = 25;

    private String size;
    private boolean caramel;

    public Popcorn(String itemId, String name, double unitPrice, int quantity,
            String size, boolean caramel) throws InvalidSnackException {
        super(itemId, name, unitPrice, quantity); // ortak alanlari Snack kontrol eder
        setSize(size);
        setCaramel(caramel);
    }

    public String getSize() { return size; }

    public boolean isCaramel() { return caramel; }

    public void setSize(String size) throws InvalidSnackException {
        if (!"S".equals(size) && !"M".equals(size) && !"L".equals(size)) {
            throw new InvalidSnackException("Size must be S, M or L.");
        }
        this.size = size;
    }

    public void setCaramel(boolean caramel) {
        this.caramel = caramel;
    }

    @Override
    public double calculateTotalCost() {
        double price = getUnitPrice();
        if (size.equals("M")) {
            price = price * MEDIUM_MULTIPLIER;
        } else if (size.equals("L")) {
            price = price * LARGE_MULTIPLIER;
        }
        if (caramel) {
            price = price + CARAMEL_FEE; // urun basina
        }
        return price * getQuantity();
    }

    @Override
    public String toCsv() {
        return "POPCORN;" + getItemId() + ";" + getName() + ";" + getUnitPrice() + ";"
                + getQuantity() + ";" + size + ";" + caramel;
    }
}
