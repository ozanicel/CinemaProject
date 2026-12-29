package model;

/** @author Aarish Ahmed */
public class ThreeDMovie extends Movie {
    private double glassesFee;

    public ThreeDMovie(String movieId, String title, String genre, int durationMinutes, double glassesFee)
            throws InvalidMovieException {
        super(movieId, title, genre, durationMinutes);
        setGlassesFee(glassesFee);
    }

    public void setGlassesFee(double glassesFee) throws InvalidMovieException {
        if (Double.isNaN(glassesFee) || Double.isInfinite(glassesFee) || glassesFee < 0 || glassesFee > 500) {
            throw new InvalidMovieException("Glasses fee must be between 0 and 500.");
        }
        this.glassesFee = glassesFee;
    }

    public double getGlassesFee() {
        return glassesFee;
    }

    @Override
    public double calculateTicketBasePrice() {
        return 160.0 + glassesFee + (getDurationMinutes() * 0.15);
    }

    @Override
    public String toCsv() {
        return "THREED;" + getMovieId() + ";" + getTitle() + ";" + getGenre() + ";"
                + getDurationMinutes() + ";" + glassesFee;
    }
}