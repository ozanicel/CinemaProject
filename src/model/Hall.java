package model;

/** @author Ulughbek Dustov */
public abstract class Hall {

	private String hallId;
	private String hallName;
	private int totalSeats;
	private boolean open;

	public Hall(String hallId, String hallName, int totalSeats) throws InvalidHallException {
		setHallId(hallId);
		setHallName(hallName);
		setTotalSeats(totalSeats);
		this.open = true;

	}

	public String getHallId() {
		return hallId;
	}

	public String getHallName() {
		return hallName;
	}

	public int getTotalSeats() {
		return totalSeats;
	}

	public void setHallId(String hallId) throws InvalidHallException {
		if (hallId == null || hallId.trim().isEmpty()) {
			throw new InvalidHallException("Hall ID can not be empty");
		}

		if (hallId.contains(";")) {
			throw new InvalidHallException("Hall Id can not contain ; ");
		}

		if (hallId.trim().length() > 50) {
			throw new InvalidHallException("Hall Id must  at most 50 characters");
		}

		this.hallId = hallId.trim();

	}

	public void setHallName(String hallName) throws InvalidHallException {
		if (hallName == null || hallName.trim().isEmpty()) {
			throw new InvalidHallException("Hall name can not be empty");
		}

		if (hallName.contains(";")) {
			throw new InvalidHallException("Hall Name can not contain ; ");
		}

		if (hallName.trim().length() > 50) {
			throw new InvalidHallException("Hall Name must be   at most 50 characters");
		}

		this.hallName = hallName.trim();

	}

	public void setTotalSeats(int totalSeats) throws InvalidHallException {
		if (totalSeats < 10 || totalSeats > 500) {
			throw new InvalidHallException("Total seats must be from  10 to 500");
		}

		this.totalSeats = totalSeats;
	}
	

	public boolean isOpen() {
		return open;
	}

	public void setOpen(boolean open) {
		this.open = open;
	}

	public abstract int calculateAvailableCapacity();

	public abstract String getHallType();

	public abstract boolean supports3D();

}