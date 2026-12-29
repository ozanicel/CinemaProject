package model;

/** @author Aarish Ahmed */
public abstract class Movie {
    private String movieId;
    private String title;
    private String genre;
    private int durationMinutes;

   
    public Movie(String movieId, String title, String genre, int durationMinutes) throws InvalidMovieException {
        setMovieId(movieId);
        setTitle(title);
        setGenre(genre);
        setDurationMinutes(durationMinutes);
    }

    // Metin doğrulama: boş olamaz, ';' içeremez, en fazla 50 karakter.
    private String validateText(String value, String fieldName) throws InvalidMovieException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidMovieException(fieldName + " cannot be empty.");
        }
        String trimmed = value.trim();
        if (trimmed.contains(";")) {
            throw new InvalidMovieException(fieldName + " cannot contain ';'.");
        }
        if (trimmed.length() > 50) {
            throw new InvalidMovieException(fieldName + " cannot exceed 50 characters.");
        }
        return trimmed;
    }

    public void setMovieId(String movieId) throws InvalidMovieException {
        this.movieId = validateText(movieId, "Movie ID");
    }

    public void setTitle(String title) throws InvalidMovieException {
        this.title = validateText(title, "Title");
    }

    public void setGenre(String genre) throws InvalidMovieException {
        this.genre = validateText(genre, "Genre");
    }

    // Süre 30 ile 300 dakika arasında olmalı
    public void setDurationMinutes(int durationMinutes) throws InvalidMovieException {
        if (durationMinutes < 30 || durationMinutes > 300) {
            throw new InvalidMovieException("Duration must be between 30 and 300 minutes.");
        }
        this.durationMinutes = durationMinutes;
    }

   
    public String getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    
    public abstract double calculateTicketBasePrice();

    
    public abstract String toCsv();
}