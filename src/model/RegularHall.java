package model;

/** @author Ulughbek Dustov */

public class RegularHall extends Hall {

	private int maintenanceSeats;

	public RegularHall(String hallId, String hallName, int totalSeats, int maintenanceSeats) throws InvalidHallException {
		super(hallId, hallName, totalSeats);
		setMaintenanceSeats(maintenanceSeats);

		
	}
	public int getMaintenanceSeats(){
		return maintenanceSeats;
	}

	
	public void setMaintenanceSeats(int maintenanceSeats) throws InvalidHallException{
		if (maintenanceSeats < 0 || maintenanceSeats > getTotalSeats()) { 
			throw new InvalidHallException("Maintenance seats can not be less than 0 or more than total seats");
			
		}
		
		this.maintenanceSeats = maintenanceSeats;
		
	}
	
	
	@Override
	public void setTotalSeats(int totalSeats) throws InvalidHallException {
		if (totalSeats < maintenanceSeats) {
			throw new InvalidHallException("Total seats can not be less than Maintenance seats");
		}
		super.setTotalSeats(totalSeats);
		
	}
	
	@Override
	
	public int calculateAvailableCapacity() {
		if (!isOpen()) {
			return 0;
		}
		return getTotalSeats() - maintenanceSeats;
	}


	@Override
	public String getHallType() {
		
		return "Regular";
	}
	
	@Override
	public boolean supports3D() {
		return false;
	}


}
