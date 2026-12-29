package model;

/** @author Kadir Efe Bulut */
public class Beverage extends Snack {

    private static final int MIN_VOLUME = 100;
    private static final int MAX_VOLUME = 2000;

    private int volumeMl;

    public Beverage(String itemId, String name, double unitPrice, int quantity,
            int volumeMl) throws InvalidSnackException {
        super(itemId, name, unitPrice, quantity);
        setVolumeMl(volumeMl);
    }

    public int getVolumeMl() { return volumeMl; }

    public void setVolumeMl(int volumeMl) throws InvalidSnackException {
        if (volumeMl < MIN_VOLUME || volumeMl > MAX_VOLUME) {
            throw new InvalidSnackException("Volume must be between 100 and 2000 ml.");
        }
        this.volumeMl = volumeMl;
    }

    @Override
    public double calculateTotalCost() {
        double total = getUnitPrice() * getQuantity();
        if (volumeMl >= 500) {
            total = total * 1.15; // buyuk boy zammi
        }
        if (getQuantity() >= 3) {
            total = total * 0.90; // toplu alim indirimi
        }
        return total;
    }

    @Override
    public String toCsv() {
        return "BEVERAGE;" + getItemId() + ";" + getName() + ";" + getUnitPrice() + ";"
                + getQuantity() + ";" + volumeMl;
    }
}
