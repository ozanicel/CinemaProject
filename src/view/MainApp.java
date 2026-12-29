package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/** @author Aarish Ahmed */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // FileManager eklendiğinde açılacak:
        // FileManager.loadAll(DataStore.getInstance());

        TabPane tabPane = new TabPane();
        tabPane.getTabs().addAll(
                new MovieTab(),
                new TicketTab()
               
                // new HallTab(), new SnackTab()
        );

        Scene scene = new Scene(tabPane, 850, 560);
        primaryStage.setTitle("Cinema Management System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}