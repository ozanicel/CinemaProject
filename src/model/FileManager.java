package model;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * FileManager for loading and saving cinema halls.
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

					String type = parts[0];
					String id = parts[1];
					String name = parts[2];
					int totalSeats = Integer.parseInt(parts[3]);
					boolean open = Boolean.parseBoolean(parts[5]);

					Hall hall;
					if ("REGULAR".equalsIgnoreCase(type)) {
						int maintenanceSeats = Integer.parseInt(parts[4]);
						hall = new RegularHall(id, name, totalSeats, maintenanceSeats);
					} else if ("VIP".equalsIgnoreCase(type)) {
						int brokenSofas = Integer.parseInt(parts[4]);
						hall = new VipHall(id, name, totalSeats, brokenSofas);
					} else {
						continue;
					}

					hall.setOpen(open);
					halls.add(hall);

				} catch (NumberFormatException | InvalidHallException e) {
					// Bad line skip it
					continue;
				}
			}
		} catch (IOException e) {
			// Missing file return an empty list
		}

		return halls;
	}

	public static void saveHalls(List<Hall> halls, String filePath) throws IOException {
		File file = new File(filePath);
		File dir = file.getParentFile();
		if (dir != null) {
			dir.mkdirs();
		}

		try (PrintWriter writer = new PrintWriter(file)) {
			for (Hall hall : halls) {
				int broken = 0;
				if (hall instanceof RegularHall) {
					broken = ((RegularHall) hall).getMaintenanceSeats();
				} else if (hall instanceof VipHall) {
					broken = ((VipHall) hall).getBrokenSofas();
				}

				writer.println(hall.getHallType() + ";" + hall.getHallId() + ";"
						+ hall.getHallName() + ";" + hall.getTotalSeats() + ";"
						+ broken + ";" + hall.isOpen());
			}
		}
	}
}