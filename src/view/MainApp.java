package view;

import java.io.IOException;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import model.DataStore;
import model.FileManager;

/**
 * Main JavaFX application for the Cinema Management System.
 * @author Aarish Ahmed
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        DataStore store = DataStore.getInstance();

        // Açılışta tüm verileri dosyalardan yükle
        FileManager.loadAll(store);

        TabPane tabPane = new TabPane();
        tabPane.getTabs().add(new MovieTab());
        tabPane.getTabs().add(new HallTab());
        tabPane.getTabs().add(new SnackTab());
        tabPane.getTabs().add(new TicketTab());

        Scene scene = new Scene(tabPane, 950, 650);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        // Pencere kapanırken tüm verileri kaydet
        primaryStage.setOnCloseRequest(e -> saveData(store));
        primaryStage.setTitle("Cinema Management System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void saveData(DataStore store) {
        try {
            FileManager.saveAll(store);
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}