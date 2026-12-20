package model;

import java.util.ArrayList;
import java.util.List;

/** @author Ozan İçel */
public class DataStore {
    private static DataStore instance;

    private final List<Movie> movies = new ArrayList<>();
    private final List<Hall> halls = new ArrayList<>();
    private final List<Ticket> tickets = new ArrayList<>();
    private final List<Snack> snacks = new ArrayList<>();
    private final List<DataChangeListener> listeners = new ArrayList<>();

    private DataStore() { }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public void addListener(DataChangeListener l) {
        if (l != null && !listeners.contains(l)) {
            listeners.add(l);
        }
    }

    public void notifyListeners() {
        for (DataChangeListener l : listeners) {
            l.onDataChanged();
        }
    }

    // --- Movie ---
    public void addMovie(Movie m) throws InvalidMovieException {
        if (m == null) {
            throw new InvalidMovieException("Movie cannot be null.");
        }
        for (Movie existing : movies) {
            if (existing.getMovieId().equalsIgnoreCase(m.getMovieId())) {
                throw new InvalidMovieException("Duplicate movie ID: " + m.getMovieId());
            }
        }
        movies.add(m);
        notifyListeners();
    }

    public void removeMovie(Movie m) {
        if (movies.remove(m)) {
            notifyListeners();
        }
    }

    public List<Movie> getMovies() {
        return movies;
    }

    // --- Hall ---
    public void addHall(Hall h) throws InvalidHallException {
        if (h == null) {
            throw new InvalidHallException("Hall cannot be null.");
        }
        for (Hall existing : halls) {
            if (existing.getHallId().equalsIgnoreCase(h.getHallId())) {
                throw new InvalidHallException("Duplicate hall ID: " + h.getHallId());
            }
        }
        halls.add(h);
        notifyListeners();
    }

    public void removeHall(Hall h) {
        if (halls.remove(h)) {
            notifyListeners();
        }
    }

    public List<Hall> getHalls() {
        return halls;
    }

    // --- Ticket ---
    public void addTicket(Ticket t) throws InvalidTicketException {
        if (t == null) {
            throw new InvalidTicketException("Ticket cannot be null.");
        }
        for (Ticket existing : tickets) {
            if (existing.getTicketId().equalsIgnoreCase(t.getTicketId())) {
                throw new InvalidTicketException("Duplicate ticket ID: " + t.getTicketId());
            }
        }
        tickets.add(t);
        notifyListeners();
    }

    public void removeTicket(Ticket t) {
        if (tickets.remove(t)) {
            notifyListeners();
        }
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    // --- Snack ---
    public void addSnack(Snack s) throws InvalidSnackException {
        if (s == null) {
            throw new InvalidSnackException("Snack cannot be null.");
        }
        for (Snack existing : snacks) {
            if (existing.getItemId().equalsIgnoreCase(s.getItemId())) {
                throw new InvalidSnackException("Duplicate snack ID: " + s.getItemId());
            }
        }
        snacks.add(s);
        notifyListeners();
    }

    public void removeSnack(Snack s) {
        if (snacks.remove(s)) {
            notifyListeners();
        }
    }

    public List<Snack> getSnacks() {
        return snacks;
    }
}