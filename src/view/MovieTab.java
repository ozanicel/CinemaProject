package view;

import java.util.List;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.DataChangeListener;
import model.DataStore;
import model.InvalidMovieException;
import model.Movie;
import model.StandardMovie;
import model.ThreeDMovie;

/** @author Aarish Ahmed */
public class MovieTab extends Tab implements DataChangeListener {

    // Form alanları
    private final ComboBox<String> formatComboBox = new ComboBox<>();
    private final TextField idField = new TextField();
    private final TextField titleField = new TextField();
    private final TextField genreField = new TextField();
    private final TextField durationField = new TextField();

    // Sadece 3D film seçildiğinde görünen alan
    private final Label glassesFeeLabel = new Label("Glasses Fee (TL):");
    private final TextField glassesFeeField = new TextField();

    // Tablo ve veri listesi
    private final TableView<Movie> movieTable = new TableView<>();
    private final ObservableList<Movie> movieList = FXCollections.observableArrayList();

    // Ortalama fiyat etiketi
    private final Label avgPriceLabel = new Label("Average Base Ticket Price: 0.00 TL");

    public MovieTab() {
        super("Movies");
        setClosable(false);

        setupFormControls();
        setupTable();
        buildLayout();

        
        DataStore.getInstance().addListener(this);
        onDataChanged();
    }

    private void setupFormControls() {
        formatComboBox.getItems().addAll("Standard", "3D");
        formatComboBox.setValue("Standard");

        idField.setPromptText("e.g. M1");
        titleField.setPromptText("e.g. Interstellar");
        genreField.setPromptText("e.g. Sci-Fi");
        durationField.setPromptText("30 - 300");
        glassesFeeField.setPromptText("0 - 500");

        updateFormatFields();
        // Format değişince gözlük ücreti alanını göster/gizle
        formatComboBox.setOnAction(e -> updateFormatFields());
    }

    private void updateFormatFields() {
        boolean isThreeD = "3D".equals(formatComboBox.getValue());
        glassesFeeLabel.setVisible(isThreeD);
        glassesFeeLabel.setManaged(isThreeD);
        glassesFeeField.setVisible(isThreeD);
        glassesFeeField.setManaged(isThreeD);
    }

    
    private void setupTable() {
        TableColumn<Movie, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMovieId()));

        TableColumn<Movie, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTitle()));

        TableColumn<Movie, String> genreCol = new TableColumn<>("Genre");
        genreCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGenre()));

        TableColumn<Movie, String> durationCol = new TableColumn<>("Duration (min)");
        durationCol.setCellValueFactory(
                data -> new SimpleStringProperty(String.valueOf(data.getValue().getDurationMinutes())));

        TableColumn<Movie, String> formatCol = new TableColumn<>("Format");
        formatCol.setCellValueFactory(
                data -> new SimpleStringProperty(data.getValue() instanceof ThreeDMovie ? "3D" : "Standard"));

        TableColumn<Movie, String> priceCol = new TableColumn<>("Base Price");
        priceCol.setCellValueFactory(data -> new SimpleStringProperty(
                String.format("%.2f TL", data.getValue().calculateTicketBasePrice())));

        movieTable.getColumns().addAll(idCol, titleCol, genreCol, durationCol, formatCol, priceCol);
        movieTable.setItems(movieList);
        movieTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void buildLayout() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);

        form.add(new Label("Format:"), 0, 0);
        form.add(formatComboBox, 1, 0);

        form.add(new Label("Movie ID:"), 0, 1);
        form.add(idField, 1, 1);

        form.add(new Label("Title:"), 0, 2);
        form.add(titleField, 1, 2);

        form.add(new Label("Genre:"), 0, 3);
        form.add(genreField, 1, 3);

        form.add(new Label("Duration (min):"), 0, 4);
        form.add(durationField, 1, 4);

        form.add(glassesFeeLabel, 0, 5);
        form.add(glassesFeeField, 1, 5);

        Button addButton = new Button("Add Movie");
        addButton.setOnAction(e -> onAdd());

        Button deleteButton = new Button("Delete Selected");
        deleteButton.setOnAction(e -> onDelete());

        HBox buttons = new HBox(10, addButton, deleteButton);

        VBox root = new VBox(12, form, buttons, movieTable, avgPriceLabel);
        root.setPadding(new Insets(15));
        setContent(root);
    }

    
    private void updateTotal() {
        List<Movie> movies = DataStore.getInstance().getMovies();
        if (movies.isEmpty()) {
            avgPriceLabel.setText("Average Base Ticket Price: 0.00 TL");
            return;
        }

        double total = 0.0;
        for (Movie m : movies) {
            total += m.calculateTicketBasePrice();
        }
        double average = total / movies.size();
        avgPriceLabel.setText(String.format("Average Base Ticket Price: %.2f TL", average));
    }

    @Override
    public void onDataChanged() {
        movieList.setAll(DataStore.getInstance().getMovies());
        updateTotal();
    }

    private void onAdd() {
        try {
            String id = idField.getText();
            String title = titleField.getText();
            String genre = genreField.getText();
            int duration = Integer.parseInt(durationField.getText().trim());

            Movie movie;
            if ("3D".equals(formatComboBox.getValue())) {
                double glassesFee = Double.parseDouble(glassesFeeField.getText().trim());
                movie = new ThreeDMovie(id, title, genre, duration, glassesFee);
            } else {
                movie = new StandardMovie(id, title, genre, duration);
            }

            DataStore.getInstance().addMovie(movie);
            clearForm();
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Number",
                    "Duration must be an integer and glasses fee must be a valid number.");
        } catch (InvalidMovieException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Movie", ex.getMessage());
        }
    }

    private void onDelete() {
        Movie selected = movieTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a movie to delete.");
            return;
        }
        DataStore.getInstance().removeMovie(selected);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearForm() {
        idField.clear();
        titleField.clear();
        genreField.clear();
        durationField.clear();
        glassesFeeField.clear();
    }
}