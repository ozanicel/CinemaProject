package model;

/** @author Ulughbek Dustov */
public class VipHall extends Hall {

	private int brokenSofas;

	public VipHall(String hallId, String hallName, int totalSeats, int brokenSofas)
			throws InvalidHallException {
		super(hallId, hallName, totalSeats);
		setBrokenSofas(brokenSofas);
	}

	public int getBrokenSofas() {
		return brokenSofas;
	}

	public void setBrokenSofas(int brokenSofas) throws InvalidHallException {
		int totalSofas = getTotalSeats() / 2;
		if (brokenSofas < 0 || brokenSofas > totalSofas) {
			throw new InvalidHallException(
					"Broken sofas must be between 0 and " + totalSofas + ".");
		}
		this.brokenSofas = brokenSofas;
	}

	@Override
	public void setTotalSeats(int totalSeats) throws InvalidHallException {
		if (totalSeats % 2 != 0) {
			throw new InvalidHallException("VIP hall total seats must be an even number.");
		}
		if (totalSeats / 2 < brokenSofas) {
			throw new InvalidHallException("Total sofas cannot be less than broken sofas.");
		}
		super.setTotalSeats(totalSeats);
	}
	// A broken sofa removes two seats
	@Override
	// Closed hall means there's no available seats
	public int calculateAvailableCapacity() {
		if (!isOpen()) {
			return 0;
		}
		return (getTotalSeats() / 2 - brokenSofas) * 2;
	}

	@Override
	public String getHallType() {
		return "VIP";
	}
// Vip halls support 3d
	@Override
	public boolean supports3D() {
		return true;
	}
}
