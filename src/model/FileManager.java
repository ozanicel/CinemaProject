package model;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * FileManager for loading and saving cinema data (halls, movies, snacks, tickets).
 * @author Ulughbek Dustov
 */
public class FileManager {

	public static List<Hall> loadHalls(String filePath) {
		List<Hall> halls = new ArrayList<>();

		try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
			String line;
			while ((line = reader.readLine()) != null) {
				try {
					String[] parts = line.split(";", -1);
					if (parts.length < 6) {
						continue;
					}

					String type = parts[0].trim();
					String id = parts[1];
					String name = parts[2];
					int totalSeats = Integer.parseInt(parts[3].trim());
					boolean open = Boolean.parseBoolean(parts[5].trim());

					Hall hall;
					if ("REGULAR".equalsIgnoreCase(type)) {
						int maintenanceSeats = Integer.parseInt(parts[4].trim());
						hall = new RegularHall(id, name, totalSeats, maintenanceSeats);
					} else if ("VIP".equalsIgnoreCase(type)) {
						int brokenSofas = Integer.parseInt(parts[4].trim());
						hall = new VipHall(id, name, totalSeats, brokenSofas);
					} else {
						continue;
					}

					hall.setOpen(open);
					halls.add(hall);

				} catch (NumberFormatException | InvalidHallException e) {
					continue;
				}
			}
		} catch (IOException e) {
			// Missing file -> return empty list
		}

		return halls;
	}

	public static void saveHalls(List<Hall> halls, String filePath) throws IOException {
		prepareParentDir(filePath);
		try (PrintWriter writer = new PrintWriter(new File(filePath))) {
			for (Hall hall : halls) {
				int extra = 0;
				if (hall instanceof RegularHall) {
					extra = ((RegularHall) hall).getMaintenanceSeats();
				} else if (hall instanceof VipHall) {
					extra = ((VipHall) hall).getBrokenSofas();
				}

				writer.println(hall.getHallType() + ";" + hall.getHallId() + ";"
						+ hall.getHallName() + ";" + hall.getTotalSeats() + ";"
						+ extra + ";" + hall.isOpen());
			}
		}
	}

	public static List<Movie> loadMovies(String filePath) {
		List<Movie> movies = new ArrayList<>();

		try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
			String line;
			while ((line = reader.readLine()) != null) {
				try {
					String[] parts = line.split(";", -1);
					if (parts.length < 5) {
						continue;
					}

					String type = parts[0].trim();
					String movieId = parts[1];
					String title = parts[2];
					String genre = parts[3];
					int durationMinutes = Integer.parseInt(parts[4].trim());

					if ("STANDARD".equalsIgnoreCase(type)) {
						movies.add(new StandardMovie(movieId, title, genre, durationMinutes));
					} else if ("THREED".equalsIgnoreCase(type)) {
						if (parts.length < 6) {
							continue;
						}
						double glassesFee = Double.parseDouble(parts[5].trim());
						movies.add(new ThreeDMovie(movieId, title, genre, durationMinutes, glassesFee));
					}
				} catch (NumberFormatException | InvalidMovieException e) {
					continue;
				}
			}
		} catch (IOException e) {
			// Missing file -> return empty list
		}

		return movies;
	}

	public static void saveMovies(List<Movie> movies, String filePath) throws IOException {
		prepareParentDir(filePath);
		try (PrintWriter writer = new PrintWriter(new File(filePath))) {
			for (Movie movie : movies) {
				writer.println(movie.toCsv());
			}
		}
	}

	public static List<Snack> loadSnacks(String filePath) {
		List<Snack> snacks = new ArrayList<>();

		try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
			String line;
			while ((line = reader.readLine()) != null) {
				try {
					String[] parts = line.split(";", -1);
					if (parts.length < 6) {
						continue;
					}

					String type = parts[0].trim();
					String itemId = parts[1];
					String name = parts[2];
					double unitPrice = Double.parseDouble(parts[3].trim());
					int quantity = Integer.parseInt(parts[4].trim());

					if ("POPCORN".equalsIgnoreCase(type)) {
						if (parts.length < 7) {
							continue;
						}
						String size = parts[5].trim();
						boolean caramel = Boolean.parseBoolean(parts[6].trim());
						snacks.add(new Popcorn(itemId, name, unitPrice, quantity, size, caramel));
					} else if ("BEVERAGE".equalsIgnoreCase(type)) {
						int volumeMl = Integer.parseInt(parts[5].trim());
						snacks.add(new Beverage(itemId, name, unitPrice, quantity, volumeMl));
					}
				} catch (NumberFormatException | InvalidSnackException e) {
					continue;
				}
			}
		} catch (IOException e) {
			// Missing file -> return empty list
		}

		return snacks;
	}

	public static void saveSnacks(List<Snack> snacks, String filePath) throws IOException {
		prepareParentDir(filePath);
		try (PrintWriter writer = new PrintWriter(new File(filePath))) {
			for (Snack snack : snacks) {
				writer.println(snack.toCsv());
			}
		}
	}

	public static List<Ticket> loadTickets(String filePath) {
		List<Ticket> tickets = new ArrayList<>();

		try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
			String line;
			while ((line = reader.readLine()) != null) {
				try {
					String[] parts = line.split(";", -1);
					if (parts.length < 6) {
						continue;
					}

					String type = parts[0].trim();
					String ticketId = parts[1];
					String movieTitle = parts[2];
					String seatNumber = parts[3];
					double basePrice = Double.parseDouble(parts[4].trim());

					if ("STUDENT".equalsIgnoreCase(type)) {
						String studentId = parts[5];
						tickets.add(new StudentTicket(ticketId, movieTitle, seatNumber, basePrice, studentId));
					} else if ("ADULT".equalsIgnoreCase(type)) {
						boolean includes3DGlasses = Boolean.parseBoolean(parts[5].trim());
						tickets.add(new AdultTicket(ticketId, movieTitle, seatNumber, basePrice, includes3DGlasses));
					}
				} catch (NumberFormatException | InvalidTicketException e) {
					continue;
				}
			}
		} catch (IOException e) {
			// Missing file -> return empty list
		}

		return tickets;
	}

	public static void saveTickets(List<Ticket> tickets, String filePath) throws IOException {
		prepareParentDir(filePath);
		try (PrintWriter writer = new PrintWriter(new File(filePath))) {
			for (Ticket ticket : tickets) {
				writer.println(ticket.toCsv());
			}
		}
	}

	public static void loadAll(DataStore store) {
		if (store == null) {
			return;
		}
		store.getHalls().clear();
		store.getHalls().addAll(loadHalls("data/halls.csv"));

		store.getMovies().clear();
		store.getMovies().addAll(loadMovies("data/movies.csv"));

		store.getSnacks().clear();
		store.getSnacks().addAll(loadSnacks("data/snacks.csv"));

		store.getTickets().clear();
		store.getTickets().addAll(loadTickets("data/tickets.csv"));

		store.notifyListeners();
	}

	public static void saveAll(DataStore store) throws IOException {
		if (store == null) {
			return;
		}
		saveHalls(store.getHalls(), "data/halls.csv");
		saveMovies(store.getMovies(), "data/movies.csv");
		saveSnacks(store.getSnacks(), "data/snacks.csv");
		saveTickets(store.getTickets(), "data/tickets.csv");
	}

	private static void prepareParentDir(String filePath) {
		File file = new File(filePath);
		File dir = file.getParentFile();
		if (dir != null) {
			dir.mkdirs();
		}
	}
}
