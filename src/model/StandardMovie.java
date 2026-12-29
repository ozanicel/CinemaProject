package model;

/** @author Aarish Ahmed */
public class StandardMovie extends Movie {

    public StandardMovie(String movieId, String title, String genre, int durationMinutes)
            throws InvalidMovieException {
        super(movieId, title, genre, durationMinutes);
    }

    @Override
    public double calculateTicketBasePrice() {
        double base = 120.0;
        if (getDurationMinutes() > 150) {
            return base + 20.0;
        }
        return base;
    }

    @Override
    public String toCsv() {
        return "STANDARD;" + getMovieId() + ";" + getTitle() + ";" + getGenre() + ";" + getDurationMinutes();
    }
}