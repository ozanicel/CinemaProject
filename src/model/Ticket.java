package model;

/** @author Ozan İçel */
public abstract class Ticket implements Billable {    
    private String ticketId;
    private String movieTitle;
    private String seatNumber;
    private double basePrice;
    
 // Doğrudan atama yerine setter çağırıyoruz ki tüm doğrulamalar tek yerde çalışsın.
    public Ticket(String ticketId,String movieTitle,String seatNumber, double basePrice) throws InvalidTicketException{
    	setTicketId(ticketId);
    	setMovieTitle(movieTitle);
    	setSeatNumber(seatNumber);
    	setBasePrice(basePrice);
    }
    
 // validateText -> 1) Boş olamaz  2) CSV ayracı ';' içeremez  3) En fazla 50 karakter olabilir.
 // throw -> burada geçersiz bir şey var, hata fırlat! der ve GUI de hatayı yakalayıp kullanıcıya alert penceresi açar
    private String validateText(String value, String fieldName) throws InvalidTicketException {
    	if (value == null || value.trim().isEmpty()) {
    		throw  new InvalidTicketException(fieldName + " cannot be empty.");
    }
    String trimmed = value.trim(); // value.trim() şu işe yarar : kullanıcı "  Ozan   "   yazarsa "Ozan" yapar.
    
    if(trimmed.contains(";")) {
    	throw new InvalidTicketException(fieldName +" cannot contain ';'.");
    }
    if (trimmed.length()>50) {
    	throw new InvalidTicketException(fieldName + " cannot exceed 50 characters.");
    }
    return trimmed;
    }
    
 // Her değeri kontrol eder, geçerliyse private alana atar.
    
    public void setTicketId(String ticketId) throws InvalidTicketException {
    	this.ticketId = validateText(ticketId, "Ticket ID");
    }
    
    public void setMovieTitle(String movieTitle) throws InvalidTicketException {
        this.movieTitle = validateText(movieTitle, "Movie title");
    }

    public void setSeatNumber(String seatNumber) throws InvalidTicketException {
        this.seatNumber = validateText(seatNumber, "Seat number");
    }
    
    // Fiyat NaN/Infinity olamaz ve 0'dan büyük olmalıdır.
    public void setBasePrice(double basePrice) throws InvalidTicketException {
    	if(Double.isNaN(basePrice) || Double.isInfinite(basePrice) || basePrice <=0) {
    		throw new InvalidTicketException("Base price must be a positive number.");
    	}
    	this.basePrice = basePrice;
    }
    
    
    // Private alanları dışarıdan sadece OKUMAK için getter'lar (R1: Encapsulation)
    public String getTicketId() {
        return ticketId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public double getBasePrice() {
        return basePrice;
    }
    
 // Her alt sınıf (StudentTicket, AdultTicket) kendi fiyat kuralını yazacak
    public abstract double calculatePrice();
    
 // Billable arayüzünden gelen zorunlu metot
 // Fiyat hesabını doğrudan calculatePrice()'a devreder (delegation).
    
    @Override
    public double calculateTotalCost() {
    	return calculatePrice();
    }
 // CSV dosyasına ';' ayraçlı satır yazmak için her alt sınıf bunu override edecek
    public abstract String toCsv();
    
               
}
    
    
    