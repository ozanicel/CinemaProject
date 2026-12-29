package view;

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
import javafx.scene.layout.VBox;
import model.Beverage;
import model.DataChangeListener;
import model.DataStore;
import model.InvalidSnackException;
import model.Popcorn;
import model.Snack;

/** @author Kadir Efe Bulut */
public class SnackTab extends Tab implements DataChangeListener {

    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField priceField = new TextField();
    private final TextField quantityField = new TextField();

    // Sadece Popcorn icin
    private final Label sizeLabel = new Label("Size:");
    private final ComboBox<String> sizeBox = new ComboBox<>();
    private final CheckBox caramelBox = new CheckBox("Caramel (+25 TL per item)");

    // Sadece Beverage icin
    private final Label volumeLabel = new Label("Volume (ml):");
    private final TextField volumeField = new TextField();

    private final TableView<Snack> table = new TableView<>();
    private final ObservableList<Snack> items = FXCollections.observableArrayList();
    private final Label totalLabel = new Label();

    public SnackTab() {
        super("Snacks");
        setClosable(false);

        typeBox.getItems().addAll("Popcorn", "Beverage");
        typeBox.setValue("Popcorn");
        typeBox.setOnAction(e -> updateTypeFields());
        sizeBox.getItems().addAll("S", "M", "L");
        sizeBox.setValue("S");

        setupTable();
        buildLayout();
        updateTypeFields();

        DataStore.getInstance().addListener(this); // Observer kaydi
        onDataChanged(); // mevcut veriyi goster
    }

    private void setupTable() {
        addColumn("ID", s -> s.getItemId());
        addColumn("Name", s -> s.getName());
        addColumn("Type", s -> s.getClass().getSimpleName());
        addColumn("Quantity", s -> String.valueOf(s.getQuantity()));
        addColumn("Total", s -> String.format("%.2f TL", s.calculateTotalCost()));
        table.setItems(items);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    // Her sutun icin ayni kodu tekrar yazmamak icin
    private void addColumn(String title, java.util.function.Function<Snack, String> value) {
        TableColumn<Snack, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleStringProperty(value.apply(data.getValue())));
        table.getColumns().add(column);
    }

    private void buildLayout() {
    	
        idField.setPromptText("e.g. P1");
        nameField.setPromptText("e.g. Large Popcorn");
        priceField.setPromptText("price of one item, e.g. 100");
        quantityField.setPromptText("e.g. 2");
        volumeField.setPromptText("100 - 2000, e.g. 500");
        
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("Type:"), typeBox);
        form.addRow(1, new Label("Item ID:"), idField);
        form.addRow(2, new Label("Name:"), nameField);
        form.addRow(3, new Label("Unit Price:"), priceField);
        form.addRow(4, new Label("Quantity:"), quantityField);
        form.addRow(5, sizeLabel, sizeBox);
        form.add(caramelBox, 1, 6);
        form.addRow(7, volumeLabel, volumeField);

        Button addButton = new Button("Add Snack");
        addButton.setOnAction(e -> onAdd());
        Button deleteButton = new Button("Delete Selected");
        deleteButton.setOnAction(e -> onDelete());

        VBox root = new VBox(12, form, new HBox(10, addButton, deleteButton), table, totalLabel);
        root.setPadding(new Insets(15));
        setContent(root);
    }

    // Secilen ture ait alanlari gosterir, digerlerini gizler
    private void updateTypeFields() {
        boolean popcorn = "Popcorn".equals(typeBox.getValue());
        sizeLabel.setVisible(popcorn);
        sizeLabel.setManaged(popcorn);
        sizeBox.setVisible(popcorn);
        sizeBox.setManaged(popcorn);
        caramelBox.setVisible(popcorn);
        caramelBox.setManaged(popcorn);
        volumeLabel.setVisible(!popcorn);
        volumeLabel.setManaged(!popcorn);
        volumeField.setVisible(!popcorn);
        volumeField.setManaged(!popcorn);
    }

    private void onAdd() {
        try {
            String id = idField.getText();
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());

            Snack snack;
            if ("Popcorn".equals(typeBox.getValue())) {
                snack = new Popcorn(id, name, price, quantity,
                        sizeBox.getValue(), caramelBox.isSelected());
            } else {
                int volume = Integer.parseInt(volumeField.getText().trim());
                snack = new Beverage(id, name, price, quantity, volume);
            }
            DataStore.getInstance().addSnack(snack); // ayni ID varsa exception firlatir
            clearForm();
        } catch (NumberFormatException ex) {
            showError("Price, quantity and volume must be numbers (use a dot for decimals).");
        } catch (InvalidSnackException ex) {
            showError(ex.getMessage());
        }
    }

    private void onDelete() {
        Snack selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a snack to delete.");
            return;
        }
        DataStore.getInstance().removeSnack(selected);
    }

    @Override
    public void onDataChanged() {
        items.setAll(DataStore.getInstance().getSnacks());
        double total = 0;
        for (Snack s : DataStore.getInstance().getSnacks()) {
            total += s.calculateTotalCost(); // polymorphism
        }
        totalLabel.setText(String.format("Total Snack Sales: %.2f TL", total));
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearForm() {
        idField.clear();
        nameField.clear();
        priceField.clear();
        quantityField.clear();
        volumeField.clear();
        caramelBox.setSelected(false);
    }
}
