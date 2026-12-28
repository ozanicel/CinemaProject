package model;

// yetişkin bilet alt sınıfı. tam bilet fiyatına ek olarak isteğe bağlı 3D gözlük ücreti ekler.

/** @author Ozan İçel */
public class AdultTicket extends Ticket{
	
	private boolean includes3DGlasses;
	
	private static final double GLASSES_FEE =25.0;
	
	public AdultTicket(String ticketId, String movieTitle, String seatNumber, double basePrice, boolean includes3DGlasses) throws InvalidTicketException{
		super(ticketId, movieTitle, seatNumber, basePrice);
        this.includes3DGlasses = includes3DGlasses;
	}
	
	public boolean isInclude3DGlasses() {
		return includes3DGlasses;
	}
	
	
	public void setIncludes3DGlasses(boolean includes3DGlasses) {
		this.includes3DGlasses = includes3DGlasses;
	}
	
	// Yetişkin fiyat kuralı: basePrice + (3D gözlük varsa +25 TL)
	@Override
	public double calculatePrice() {
		if (includes3DGlasses) {
            return getBasePrice() + GLASSES_FEE;
        }
		return getBasePrice();
	}
	
	// CSV formatı: ADULT;ticketId;movieTitle;seatNumber;basePrice;includes3DGlasses
	@Override
    public String toCsv() {
        return "ADULT;"
                + getTicketId() + ";"
                + getMovieTitle() + ";"
                + getSeatNumber() + ";"
                + getBasePrice() + ";"
                + includes3DGlasses;
    }

}
