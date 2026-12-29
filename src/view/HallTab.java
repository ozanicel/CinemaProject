package view;

import java.util.List;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.DataChangeListener;
import model.DataStore;
import model.Hall;
import model.InvalidHallException;
import model.RegularHall;
import model.VipHall;

/**
 * JavaFX tab for managing cinema halls (Girne Cinema model).
 * 
 * @author Ulughbek Dustov
 */
public class HallTab extends Tab implements DataChangeListener {

	private final DataStore dataStore = DataStore.getInstance();
	private final ObservableList<Hall> tableItems = FXCollections.observableArrayList();

	private final TextField idField = new TextField();
	private final TextField nameField = new TextField();
	private final TextField seatsField = new TextField();
	private final ComboBox<String> typeCombo = new ComboBox<>();
	private final CheckBox openCheckBox = new CheckBox("Hall Open");

	private final Label maintenanceLabel = new Label("Maintenance Seats:");
	private final TextField maintenanceField = new TextField();

	private final Label brokenSofasLabel = new Label("Broken Sofas:");
	private final TextField brokenSofasField = new TextField();

	private final TableView<Hall> tableView = new TableView<>();
	private final Label totalCapacityLabel = new Label("Total Available Seats: 0");

	public HallTab() {
		super("Halls");
		setClosable(false);

		VBox root = new VBox(12);
		root.setPadding(new Insets(15));

		GridPane form = buildForm();
		HBox buttons = buildButtons();
		buildTable();
		VBox.setVgrow(tableView, Priority.ALWAYS);

		totalCapacityLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

		root.getChildren().addAll(form, buttons, tableView, totalCapacityLabel);
		setContent(root);

		dataStore.addListener(this);
		updateFormFields();
		refreshData();
	}

	private GridPane buildForm() {
		GridPane grid = new GridPane();
		grid.setHgap(10);
		grid.setVgap(8);

		idField.setPromptText("e.g., H01");
		nameField.setPromptText("e.g., Hall 1");
		seatsField.setPromptText("10 - 500");
		maintenanceField.setPromptText("0 - total seats");
		brokenSofasField.setPromptText("0 - total sofas");

		typeCombo.getItems().addAll("Regular", "VIP");
		typeCombo.setValue("Regular");
		typeCombo.setOnAction(e -> updateFormFields());

		openCheckBox.setSelected(true);

		grid.add(new Label("Hall ID:"), 0, 0);
		grid.add(idField, 1, 0);
		grid.add(new Label("Hall Name:"), 2, 0);
		grid.add(nameField, 3, 0);

		grid.add(new Label("Total Seats:"), 0, 1);
		grid.add(seatsField, 1, 1);
		grid.add(new Label("Hall Type:"), 2, 1);
		grid.add(typeCombo, 3, 1);

		grid.add(maintenanceLabel, 0, 2);
		grid.add(maintenanceField, 1, 2);

		grid.add(brokenSofasLabel, 0, 2);
		grid.add(brokenSofasField, 1, 2);

		grid.add(openCheckBox, 2, 2, 2, 1);

		return grid;
	}

	private HBox buildButtons() {
		Button addButton = new Button("Add Hall");
		Button deleteButton = new Button("Delete Selected");

		addButton.setOnAction(e -> onAdd());
		deleteButton.setOnAction(e -> onDelete());

		return new HBox(10, addButton, deleteButton);
	}

	@SuppressWarnings("unchecked")
	private void buildTable() {
		TableColumn<Hall, String> idCol = new TableColumn<>("ID");
		idCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getHallId()));
		idCol.setPrefWidth(70);

		TableColumn<Hall, String> nameCol = new TableColumn<>("Name");
		nameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getHallName()));
		nameCol.setPrefWidth(150);

		TableColumn<Hall, String> typeCol = new TableColumn<>("Type");
		typeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getHallType()));
		typeCol.setPrefWidth(100);

		TableColumn<Hall, Integer> totalCol = new TableColumn<>("Total Seats");
		totalCol.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getTotalSeats()).asObject());
		totalCol.setPrefWidth(90);

		TableColumn<Hall, Boolean> statusCol = new TableColumn<>("Open");
		statusCol.setCellValueFactory(cell -> new SimpleBooleanProperty(cell.getValue().isOpen()).asObject());
		statusCol.setPrefWidth(70);

		TableColumn<Hall, Boolean> threedCol = new TableColumn<>("3D");
		threedCol.setCellValueFactory(cell -> new SimpleBooleanProperty(cell.getValue().supports3D()).asObject());
		threedCol.setPrefWidth(60);

		TableColumn<Hall, Integer> availableCol = new TableColumn<>("Available Capacity");
		availableCol.setCellValueFactory(
				cell -> new SimpleIntegerProperty(cell.getValue().calculateAvailableCapacity()).asObject());
		availableCol.setPrefWidth(130);

		tableView.getColumns().addAll(idCol, nameCol, typeCol, totalCol, statusCol, threedCol, availableCol);
		tableView.setItems(tableItems);
	}

	private void updateFormFields() {
		boolean isRegular = "Regular".equals(typeCombo.getValue());

		maintenanceLabel.setVisible(isRegular);
		maintenanceLabel.setManaged(isRegular);
		maintenanceField.setVisible(isRegular);
		maintenanceField.setManaged(isRegular);

		brokenSofasLabel.setVisible(!isRegular);
		brokenSofasLabel.setManaged(!isRegular);
		brokenSofasField.setVisible(!isRegular);
		brokenSofasField.setManaged(!isRegular);
	}

	private void onAdd() {
		try {
			String id = idField.getText();
			String name = nameField.getText();
			int totalSeats = Integer.parseInt(seatsField.getText().trim());
			boolean open = openCheckBox.isSelected();

			Hall hall;
			if ("Regular".equals(typeCombo.getValue())) {
				int maintenanceSeats = Integer.parseInt(maintenanceField.getText().trim());
				hall = new RegularHall(id, name, totalSeats, maintenanceSeats);
			} else {
				int brokenSofas = Integer.parseInt(brokenSofasField.getText().trim());
				hall = new VipHall(id, name, totalSeats, brokenSofas);
			}

			hall.setOpen(open);
			dataStore.addHall(hall);
			clearForm();

		} catch (NumberFormatException ex) {
			showAlert(Alert.AlertType.ERROR, "Invalid Input",
					"Please enter valid numbers for seats and maintenance/sofas.");
		} catch (InvalidHallException ex) {
			showAlert(Alert.AlertType.ERROR, "Validation Error", ex.getMessage());
		}
	}

	private void onDelete() {
		Hall selected = tableView.getSelectionModel().getSelectedItem();
		if (selected == null) {
			showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a hall to delete.");
			return;
		}
		dataStore.removeHall(selected);
	}

	@Override
	public void onDataChanged() {
		refreshData();
	}

	private void refreshData() {
		List<Hall> halls = dataStore.getHalls();
		tableItems.setAll(halls);
		updateTotalAvailableCapacity(halls);
	}

	private void updateTotalAvailableCapacity(List<Hall> halls) {
		int totalAvailable = 0;
		for (Hall h : halls) {
			totalAvailable += h.calculateAvailableCapacity();
		}
		totalCapacityLabel.setText("Total Available Seats: " + totalAvailable);
	}

	private void clearForm() {
		idField.clear();
		nameField.clear();
		seatsField.clear();
		maintenanceField.clear();
		brokenSofasField.clear();
		openCheckBox.setSelected(true);
	}

	private void showAlert(Alert.AlertType type, String title, String message) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
	}
}
