package view;

import java.io.IOException;
import java.util.List;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import model.DataStore;
import model.FileManager;
import model.Hall;
import model.InvalidHallException;

/**
 * Main JavaFX application for the Cinema Management System.
 * @author Aarish Ahmed
 */
public class MainApp extends Application {

    private static final String HALLS_FILE = "data/halls.csv";

    @Override
    public void start(Stage primaryStage) {
        DataStore store = DataStore.getInstance();

        // Açılışta mevcut salonları dosyadan yükle
        List<Hall> loadedHalls = FileManager.loadHalls(HALLS_FILE);
        for (Hall hall : loadedHalls) {
            try {
                store.addHall(hall);
            } catch (InvalidHallException e) {
                System.err.println("Skipped hall: " + e.getMessage());
            }
        }

        TabPane tabPane = new TabPane();
        tabPane.getTabs().add(new MovieTab());
        tabPane.getTabs().add(new HallTab());
        tabPane.getTabs().add(new SnackTab());
        tabPane.getTabs().add(new TicketTab());

        // Pencere kapanırken salonları kaydet
        primaryStage.setOnCloseRequest(e -> saveData(store));

        Scene scene = new Scene(tabPane, 950, 650);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        primaryStage.setTitle("Cinema Management System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void saveData(DataStore store) {
        try {
            FileManager.saveHalls(store.getHalls(), HALLS_FILE);
        } catch (IOException e) {
            System.err.println("Error saving halls: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}