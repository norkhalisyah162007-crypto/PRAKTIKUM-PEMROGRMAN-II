package com.example.module07.controller;

import com.example.module07.model.Book;
import com.example.module07.model.Customer;
import com.example.module07.model.Sale;
import com.example.module07.service.BookService;
import com.example.module07.service.CustomerService;
import com.example.module07.service.SaleService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.Date;

public class SaleController {
    @FXML private ComboBox<Customer> customerCombo;
    @FXML private ComboBox<Book> bookCombo;
    @FXML private TextField quantityField;
    @FXML private DatePicker datePicker;

    @FXML private TableView<Sale> saleTable;
    @FXML private TableColumn<Sale, String> customerColumn;
    @FXML private TableColumn<Sale, String> bookColumn;
    @FXML private TableColumn<Sale, Integer> quantityColumn;
    @FXML private TableColumn<Sale, Double> totalColumn;
    @FXML private TableColumn<Sale, Date> dateColumn;

    private final SaleService saleService = new SaleService();
    private final CustomerService customerService = new CustomerService();
    private final BookService bookService = new BookService();

    @FXML
    public void initialize() {
        customerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        bookColumn.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("saleDate"));

        customerCombo.setConverter(new StringConverter<Customer>() {
            @Override
            public String toString(Customer customer) {
                return customer == null ? "" : customer.getName();
            }

            @Override
            public Customer fromString(String string) {
                return null;
            }
        });

        bookCombo.setConverter(new StringConverter<Book>() {
            @Override
            public String toString(Book book) {
                return book == null ? "" : book.getTitle();
            }

            @Override
            public Book fromString(String string) {
                return null;
            }
        });

        refreshData();

        saleTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, selectedSale) -> {
                    if (selectedSale != null) {
                        for (Customer c : customerCombo.getItems()) {
                            if (c.getCustomerId() == selectedSale.getCustomerId()) {
                                customerCombo.setValue(c);
                                break;
                            }
                        }
                        for (Book b : bookCombo.getItems()) {
                            if (b.getBookId() == selectedSale.getBookId()) {
                                bookCombo.setValue(b);
                                break;
                            }
                        }
                        quantityField.setText(String.valueOf(selectedSale.getQuantity()));
                        // java.util.Date -> LocalDate (untuk DatePicker)
                        datePicker.setValue(new java.sql.Date(selectedSale.getSaleDate().getTime()).toLocalDate());
                    }
                }
        );
    }

    public void refreshData() {
        customerCombo.setItems(FXCollections.observableArrayList(customerService.findAllCustomers()));
        bookCombo.setItems(FXCollections.observableArrayList(bookService.findAllBooks()));
        loadSales();
    }

    private void loadSales() {
        saleTable.setItems(saleService.findAllSales());
    }

    private void clearFields() {
        customerCombo.setValue(null);
        bookCombo.setValue(null);
        quantityField.clear();
        datePicker.setValue(null);
        saleTable.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleAddSale() {
        Customer customer = customerCombo.getValue();
        Book book = bookCombo.getValue();
        LocalDate localDate = datePicker.getValue();
        if (customer == null || book == null || localDate == null) {
            showAlert("Validation Error", "Please select a customer, a book, and a date.");
            return;
        }
        try {
            int quantity = Integer.parseInt(quantityField.getText());
            double total = quantity * book.getPrice();

            // LocalDate -> java.util.Date
            Date saleDate = java.sql.Date.valueOf(localDate);

            Sale sale = new Sale(0, quantity, total, saleDate,
                    customer.getCustomerId(), book.getBookId(),
                    customer.getName(), book.getTitle());
            saleService.addSale(sale);
            loadSales();
            clearFields();
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Quantity must be a valid number.");
        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        }
    }

    @FXML
    private void handleEditSale() {
        Sale selected = saleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a sale from the table to edit.");
            return;
        }
        Customer customer = customerCombo.getValue();
        Book book = bookCombo.getValue();
        LocalDate localDate = datePicker.getValue();
        if (customer == null || book == null || localDate == null) {
            showAlert("Validation Error", "Please select a customer, a book, and a date.");
            return;
        }
        try {
            int quantity = Integer.parseInt(quantityField.getText());

            selected.setQuantity(quantity);
            selected.setTotalPrice(quantity * book.getPrice());
            selected.setSaleDate(java.sql.Date.valueOf(localDate));
            selected.setCustomerId(customer.getCustomerId());
            selected.setBookId(book.getBookId());

            saleService.updateSale(selected);
            loadSales();
            clearFields();
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Quantity must be a valid number.");
        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteSale() {
        Sale selected = saleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a sale from the table to delete.");
            return;
        }
        saleService.deleteSale(selected.getSaleId());
        loadSales();
        clearFields();
    }
}