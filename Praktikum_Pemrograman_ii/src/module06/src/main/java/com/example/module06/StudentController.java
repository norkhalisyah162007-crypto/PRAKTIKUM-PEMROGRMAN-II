package com.example.module06;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class StudentController {
    @FXML
    private TableView<Student> studentTable;

    @FXML
    private TableColumn<Student, String> studentIdCol;

    @FXML
    private TableColumn<Student, String> nameCol;

    @FXML
    public void initialize() {
        studentIdCol.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        ObservableList<Student> studentList = FXCollections.observableArrayList(
                new Student(1, "Nor Khalisyah", "2510817120005"),
                new Student(2,"Putri Deissyta Herliyana", "2510817120006"),
                new Student(3, "Putri Maiza Azzura", "2510817120005"),
                new Student(4,"Farissa", "2510817120006"),
                new Student(5,"Abdurazak", "2510817120006"),
                new Student(6, "Cika Kaila", "2510817120005"),
                new Student(7,"Muhammad Daffa", "2510817120006"),
                new Student(8, "Muhammad Ilmi", "2510817120005"),
                new Student(9,"Ratu Salsabila", "2510817120006"),
                new Student(10,"Raja Adinata", "2510817120006")
        );

        studentTable.setItems(studentList);
    }
}
