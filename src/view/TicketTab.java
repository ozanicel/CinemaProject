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
import model.AdultTicket;
import model.DataChangeListener;
import model.DataStore;
import model.InvalidTicketException;
import model.StudentTicket;
import model.Ticket;

//Bilet yönetim sekmesi (JavaFX view)
//DataStore ile bağlantılı şekilde bilet tablosunu otomatik günceller

/** @author Ozan İçel */

// Tab JavaFX hazır bir sınıf --> tek bir sekme
public class TicketTab extends Tab implements DataChangeListener{
	
	//Form alanları
	private final ComboBox<String> typeComboBox = new ComboBox<>(); //ComboBox oluşturur.
	private final TextField idField = new TextField();
	private final TextField movieField = new TextField(); 
	private final TextField seatField = new TextField();
	private final TextField priceField = new TextField();
	
	// Alt sınıflara özel dinamik alanlar
	private final Label studentIdLabel = new Label("Student ID:");
	private final TextField studentIdField = new TextField();
	private final CheckBox glassesCheckBox = new CheckBox("Includes 3D Glasses (+25 TL)");
	
	// Tablo ve veri listesi
	private final TableView<Ticket> ticketTable = new TableView<>();
	private final ObservableList<Ticket> ticketList = FXCollections.observableArrayList();
	
	// Toplam gelir göstergesi
	private final Label totalLabel = new Label ("Total Ticket Revenue : 0.00 TL");
	
	public TicketTab() {
		super("Tickets");
		setClosable(false);
		
		setupFormControls();
		
		setupTable();
		buildLayout();
        DataStore.getInstance().addListener(this); // Observer olarak kayıt ol
        onDataChanged(); // Başlangıçta mevcut verileri yükle
        
     
	}
	
	private void setupFormControls() {
		typeComboBox.getItems().addAll("Student","Adult");
		typeComboBox.setValue("Student");
		
		idField.setPromptText("e.g T1");
		movieField.setPromptText("e.g John Wick");
		seatField.setPromptText("e.g. A5");
        priceField.setPromptText("e.g. 200");
        studentIdField.setPromptText("e.g. S12345");
        
     // Bilet tipine göre ilgili özel alanı göster/gizle
        updateTypeFields();
        typeComboBox.setOnAction(e -> updateTypeFields()); // kullanıcı Student veya Adut seçtiğinde lambda ile updateTypeFields() metodunu tetikler.
	}
	
	// bu metodun amacı : kullanıcı adult seçerse Student ID kutusunu fln görmez. yanlış veri girişini önler.
	private void updateTypeFields() {
		boolean isStudent = "Student".equals(typeComboBox.getValue());
		studentIdLabel.setVisible(isStudent);// Kullanıcı Student seçtiyse -> isStudent değeri true olur -> setVisible(true) ve "Student ID:" etiketi ekranda görünür
		studentIdLabel.setManaged(isStudent);
		
        studentIdField.setVisible(isStudent);
        studentIdField.setManaged(isStudent);
        
        glassesCheckBox.setVisible(!isStudent);
        glassesCheckBox.setManaged(!isStudent);
		
	}
	// Tablodaki 5 sütunu oluşturur ve her satırdaki Ticket nesnesinden hangi bilginin okunacağını lambda ile bağlar
	private void setupTable() {
		TableColumn<Ticket, String> idCol = new TableColumn<>("ID");
		idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTicketId()));
		
		TableColumn<Ticket, String> movieCol = new TableColumn<>("Movie");
        movieCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMovieTitle()));

        TableColumn<Ticket, String> seatCol = new TableColumn<>("Seat");
        seatCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSeatNumber()));

        TableColumn<Ticket, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getClass().getSimpleName()));

        TableColumn<Ticket, String> priceCol = new TableColumn<>("Final Price");
        priceCol.setCellValueFactory(data -> new SimpleStringProperty(String.format("%.2f TL", data.getValue().calculatePrice())));
        
        ticketTable.getColumns().addAll(idCol, movieCol, seatCol, typeCol, priceCol);
        ticketTable.setItems(ticketList);
        ticketTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
	}
	
	private void updateTotal() {
		double total = 0.0;
		for(Ticket t : DataStore.getInstance().getTickets()) {
			total +=t.calculatePrice(); //Polymorphism
		}
		totalLabel.setText(String.format("Total Ticket Revenue: %.2f TL", total));
	}
	
	// Eğer DataStore da bir şey değişirse otomatik çalışır ve ticketList ve toplam gelir etiketini günceller
	@Override
	public void onDataChanged() {
		ticketList.setAll(DataStore.getInstance().getTickets());
        updateTotal();		
	}
	
	private void buildLayout() {
		GridPane form = new GridPane();
        form.setHgap(10); // Sütunlar arası yatay boşluk
        form.setVgap(8);  // Satırlar arası dikey boşluk
        
        form.add(new Label("Ticket Type:"), 0, 0);
        form.add(typeComboBox, 1, 0);

        form.add(new Label("Ticket ID:"), 0, 1);
        form.add(idField, 1, 1);

        form.add(new Label("Movie Title:"), 0, 2);
        form.add(movieField, 1, 2);

        form.add(new Label("Seat Number:"), 0, 3);
        form.add(seatField, 1, 3);

        form.add(new Label("Base Price:"), 0, 4);
        form.add(priceField, 1, 4);

        form.add(studentIdLabel, 0, 5);
        form.add(studentIdField, 1, 5);
        form.add(glassesCheckBox, 1, 5);
        
        Button addButton = new Button("Add Ticket");
        addButton.setOnAction(e -> onAdd());
        
        Button deleteButton = new Button("Delete Selected");
        deleteButton.setOnAction(e -> onDelete());
        
        HBox buttons = new HBox(10, addButton, deleteButton); // iki buton yanyana 10px boşluk ile

        VBox root = new VBox(12, form, buttons, ticketTable, totalLabel);
        root.setPadding(new Insets(15));
        setContent(root);
        
	}
	
	private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
	
	private void onAdd() {
		try {
			
			String id = idField.getText();
			String movie = movieField.getText();
            String seat = seatField.getText();
            double basePrice = Double.parseDouble(priceField.getText().trim());
			
            Ticket ticket;
            if("Student".equals(typeComboBox.getValue())) {
            	String studentId = studentIdField.getText();
            	ticket = new StudentTicket(id, movie, seat, basePrice, studentId);
            }else {
                boolean includes3D = glassesCheckBox.isSelected();
                ticket = new AdultTicket(id, movie, seat, basePrice, includes3D);
            }
            DataStore.getInstance().addTicket(ticket);
            clearForm();
		}catch(NumberFormatException ex) {
			showAlert(Alert.AlertType.ERROR, "Invalid Price", "Base price must be a valid number.");
		}catch (InvalidTicketException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Ticket", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            showAlert(Alert.AlertType.ERROR, "Duplicate ID", ex.getMessage());
        }
	}
	
	private void onDelete() {
		Ticket selected = ticketTable.getSelectionModel().getSelectedItem();
		if (selected == null) {
			showAlert(Alert.AlertType.WARNING,"No Selection", "Please select a ticket to delete.");
			return;
		}
		DataStore.getInstance().removeTicket(selected);
	}
	
	private void clearForm() {
        idField.clear();
        movieField.clear();
        seatField.clear();
        priceField.clear();
        studentIdField.clear();
        glassesCheckBox.setSelected(false);
    }
	
	
	
	

}
