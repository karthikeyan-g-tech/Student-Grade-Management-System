package com.studentgrade.ui;

import com.studentgrade.controller.StudentController;
import com.studentgrade.database.DatabaseException;
import com.studentgrade.database.DatabaseManager;
import com.studentgrade.database.SqliteStudentRepository;
import com.studentgrade.database.StudentRepository;
import com.studentgrade.service.StudentService;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.net.URL;

/**
 * JavaFX application entry point that wires database, service, view, and controller layers.
 */
public class StudentGradeApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            DatabaseManager databaseManager = new DatabaseManager();
            StudentRepository repository = new SqliteStudentRepository(databaseManager);
            StudentService service = new StudentService(repository);

            StudentGradeView view = new StudentGradeView();
            new StudentController(service, view);

            Scene scene = new Scene(view.getRoot(), 1260, 760);
            URL cssResource = StudentGradeApp.class.getResource("/com/studentgrade/ui/styles.css");
            if (cssResource != null) {
                scene.getStylesheets().add(cssResource.toExternalForm());
            }

            primaryStage.setTitle("Student Grade Management System");
            primaryStage.setMinWidth(1040);
            primaryStage.setMinHeight(640);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (DatabaseException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Startup Error");
            alert.setHeaderText("Failed to initialize database");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
