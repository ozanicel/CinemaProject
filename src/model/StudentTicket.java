package model;

// öğrenci bileti alt sınıfı. %40 indirim ve 150 tl üzeri ekstra 10 tl kampanya uygular.

/** @author Ozan İçel */
public class StudentTicket extends Ticket {
	
	private String studentId;
	
	// önce super ile Ticket alarını doğrular, sonrada studentId yi kontrol eder
	public StudentTicket(String ticketId, String movieTitle, String seatNumber, double basePrice, String studentId) throws InvalidTicketException{
		super(ticketId, movieTitle, seatNumber, basePrice);
		setStudentId(studentId);
	}
	public void setStudentId(String studentId) throws InvalidTicketException{
		if(studentId == null || studentId.trim().isEmpty()){
			throw new InvalidTicketException("Student ID cannot be empty.");
		}
		String trimmed = studentId.trim();
		if(trimmed.contains(";")) {
			throw new InvalidTicketException("Student ID cannot contain ';'.");
		}
		
		if (trimmed.length() > 50) {
            throw new InvalidTicketException("Student ID cannot exceed 50 characters.");
        }
		this.studentId = trimmed;
	}
	
	public String getStudent() {
		return studentId;
	}
	
	// %40 indirim (basePrice * 0.60); 150 TL üzeri ekstra 10 TL indirim
	@Override
	public double calculatePrice() {
		double discounted = getBasePrice() * 0.60;
		if(getBasePrice()>150) {
			discounted -=10.0;
		}
		return discounted;
	}
	// CSV formatı: STUDENT;ticketId;movieTitle;seatNumber;basePrice;studentId
	@Override
	public String toCsv() { 
		return "STUDENT;"  //FileManager dosyayı okurken satırın "STUDENT" olduğunu anlar
				+ getTicketId() + ";"
				+ getMovieTitle() + ";"  // , yerine ; koyuyoruz çünkü film adında , olabilir örn:"Love, Rosie"
				+ getSeatNumber() + ";"
				+ getBasePrice() + ";"
				+ studentId;
	}
}
