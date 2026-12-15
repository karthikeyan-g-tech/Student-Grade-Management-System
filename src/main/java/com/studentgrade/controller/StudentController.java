package com.studentgrade.controller;

import com.studentgrade.database.DatabaseException;
import com.studentgrade.model.Student;
import com.studentgrade.model.SubjectMarks;
import com.studentgrade.model.ValidationException;
import com.studentgrade.service.StudentService;
import com.studentgrade.service.StudentSummary;
import com.studentgrade.ui.StudentGradeView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.Optional;

/**
 * Coordinates user interactions from {@link StudentGradeView} with {@link StudentService}.
 */
public class StudentController {

    private final StudentService studentService;
    private final StudentGradeView view;
    private final ObservableList<Student> displayedStudents = FXCollections.observableArrayList();

    private Student selectedStudent;

    public StudentController(StudentService studentService, StudentGradeView view) {
        this.studentService = studentService;
        this.view = view;
        initialize();
    }

    private void initialize() {
        view.getStudentTable().setItems(displayedStudents);
        bindEvents();

        try {
            studentService.initializeSampleData();
            loadStudents();
            view.setStatus("Loaded " + displayedStudents.size() + " student records from SQLite database.", false);
        } catch (DatabaseException e) {
            handleError("Database Initialization Error", e.getMessage());
        }
    }

    private void bindEvents() {
        view.getAddButton().setOnAction(event -> handleAddStudent());
        view.getUpdateButton().setOnAction(event -> handleUpdateStudent());
        view.getDeleteButton().setOnAction(event -> handleDeleteStudent());
        view.getClearFormButton().setOnAction(event -> clearForm());
        view.getRefreshButton().setOnAction(event -> handleRefresh());
        view.getClearSearchButton().setOnAction(event -> {
            view.getSearchField().clear();
            loadStudents();
        });

        view.getSearchField().textProperty().addListener((obs, oldVal, newVal) -> handleSearch(newVal));

        view.getStudentTable().getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                populateFormForEdit(newSel);
            }
        });

        List<TextField> markFields = List.of(
                view.getSubject1Field(),
                view.getSubject2Field(),
                view.getSubject3Field(),
                view.getSubject4Field(),
                view.getSubject5Field()
        );
        for (TextField field : markFields) {
            field.textProperty().addListener((obs, oldVal, newVal) -> updateLivePreview());
        }
    }

    private void loadStudents() {
        String query = view.getSearchField().getText();
        List<Student> records = (query == null || query.isBlank())
                ? studentService.getAllStudents()
                : studentService.searchStudents(query);
        refreshTableAndSummary(records);
    }

    private void handleSearch(String query) {
        try {
            List<Student> results = studentService.searchStudents(query);
            refreshTableAndSummary(results);
            if (query == null || query.isBlank()) {
                view.setStatus("Showing all " + results.size() + " student records.", false);
            } else {
                view.setStatus("Found " + results.size() + " matching student(s) for \"" + query.trim() + "\".", false);
            }
        } catch (DatabaseException e) {
            handleError("Search Error", e.getMessage());
        }
    }

    private void handleRefresh() {
        try {
            loadStudents();
            view.setStatus("Refreshed student list (" + displayedStudents.size() + " records).", false);
        } catch (DatabaseException e) {
            handleError("Refresh Error", e.getMessage());
        }
    }

    private void handleAddStudent() {
        try {
            Student student = buildStudentFromForm();
            studentService.addStudent(student);
            loadStudents();
            selectStudentById(student.getStudentId());
            clearForm();
            view.setStatus("Added student '" + student.getName() + "' (" + student.getStudentId() + ") with grade " + student.getGrade() + ".", false);
        } catch (ValidationException | DatabaseException e) {
            handleError("Unable to Add Student", e.getMessage());
        }
    }

    private void handleUpdateStudent() {
        if (selectedStudent == null) {
            handleError("No Selection", "Select a student record from the table before updating.");
            return;
        }
        try {
            Student updated = buildStudentFromForm();
            studentService.updateStudent(updated);
            loadStudents();
            selectStudentById(updated.getStudentId());
            view.setStatus("Updated record for '" + updated.getName() + "' (" + updated.getStudentId() + ").", false);
        } catch (ValidationException | DatabaseException e) {
            handleError("Unable to Update Student", e.getMessage());
        }
    }

    private void handleDeleteStudent() {
        if (selectedStudent == null) {
            handleError("No Selection", "Select a student record from the table before deleting.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Delete Student Record");
        confirm.setContentText("Are you sure you want to permanently delete "
                + selectedStudent.getName() + " (" + selectedStudent.getStudentId() + ")?");

        Optional<ButtonType> choice = confirm.showAndWait();
        if (choice.isEmpty() || choice.get() != ButtonType.OK) {
            return;
        }

        try {
            String deletedId = selectedStudent.getStudentId();
            String deletedName = selectedStudent.getName();
            studentService.deleteStudent(deletedId);
            clearForm();
            loadStudents();
            view.setStatus("Deleted student '" + deletedName + "' (" + deletedId + ").", false);
        } catch (ValidationException | DatabaseException e) {
            handleError("Unable to Delete Student", e.getMessage());
        }
    }

    private Student buildStudentFromForm() {
        String id = view.getStudentIdField().getText();
        String name = view.getNameField().getText();
        String department = view.getDepartmentCombo().getEditor().getText();
        if ((department == null || department.isBlank()) && view.getDepartmentCombo().getValue() != null) {
            department = view.getDepartmentCombo().getValue();
        }
        Integer semester = view.getSemesterCombo().getValue();
        if (semester == null) {
            throw new ValidationException("Please select a semester between 1 and 8.");
        }

        double s1 = parseMark(view.getSubject1Field().getText(), SubjectMarks.SUBJECT_NAMES.get(0));
        double s2 = parseMark(view.getSubject2Field().getText(), SubjectMarks.SUBJECT_NAMES.get(1));
        double s3 = parseMark(view.getSubject3Field().getText(), SubjectMarks.SUBJECT_NAMES.get(2));
        double s4 = parseMark(view.getSubject4Field().getText(), SubjectMarks.SUBJECT_NAMES.get(3));
        double s5 = parseMark(view.getSubject5Field().getText(), SubjectMarks.SUBJECT_NAMES.get(4));

        SubjectMarks marks = new SubjectMarks(s1, s2, s3, s4, s5);
        return new Student(id, name, department, semester, marks);
    }

    private double parseMark(String rawText, String subjectName) {
        if (rawText == null || rawText.trim().isEmpty()) {
            throw new ValidationException("Please enter marks for " + subjectName + ".");
        }
        try {
            return Double.parseDouble(rawText.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(subjectName + " mark '" + rawText.trim() + "' is not a valid number.");
        }
    }

    private void populateFormForEdit(Student student) {
        this.selectedStudent = student;
        view.getFormModeLabel().setText("Edit Student: " + student.getStudentId());
        view.getStudentIdField().setText(student.getStudentId());
        view.getStudentIdField().setDisable(true);
        view.getNameField().setText(student.getName());
        view.getDepartmentCombo().setValue(student.getDepartment());
        view.getDepartmentCombo().getEditor().setText(student.getDepartment());
        view.getSemesterCombo().setValue(student.getSemester());

        view.getSubject1Field().setText(formatMarkInput(student.getSubject1()));
        view.getSubject2Field().setText(formatMarkInput(student.getSubject2()));
        view.getSubject3Field().setText(formatMarkInput(student.getSubject3()));
        view.getSubject4Field().setText(formatMarkInput(student.getSubject4()));
        view.getSubject5Field().setText(formatMarkInput(student.getSubject5()));

        view.getAddButton().setDisable(true);
        view.getUpdateButton().setDisable(false);
        view.getDeleteButton().setDisable(false);
        updateLivePreview();
    }

    private String formatMarkInput(double mark) {
        return mark == Math.rint(mark) ? String.valueOf((int) mark) : String.valueOf(mark);
    }

    public void clearForm() {
        selectedStudent = null;
        view.getStudentTable().getSelectionModel().clearSelection();
        view.getFormModeLabel().setText("Add New Student");
        view.getStudentIdField().clear();
        view.getStudentIdField().setDisable(false);
        view.getNameField().clear();
        view.getDepartmentCombo().setValue(null);
        view.getDepartmentCombo().getEditor().clear();
        view.getSemesterCombo().setValue(1);

        view.getSubject1Field().clear();
        view.getSubject2Field().clear();
        view.getSubject3Field().clear();
        view.getSubject4Field().clear();
        view.getSubject5Field().clear();

        view.getAddButton().setDisable(false);
        view.getUpdateButton().setDisable(true);
        view.getDeleteButton().setDisable(true);
        view.updatePreview("0.00 / 500", "0.00", "0.00%", "-");
    }

    private void updateLivePreview() {
        try {
            double s1 = parseMark(view.getSubject1Field().getText(), SubjectMarks.SUBJECT_NAMES.get(0));
            double s2 = parseMark(view.getSubject2Field().getText(), SubjectMarks.SUBJECT_NAMES.get(1));
            double s3 = parseMark(view.getSubject3Field().getText(), SubjectMarks.SUBJECT_NAMES.get(2));
            double s4 = parseMark(view.getSubject4Field().getText(), SubjectMarks.SUBJECT_NAMES.get(3));
            double s5 = parseMark(view.getSubject5Field().getText(), SubjectMarks.SUBJECT_NAMES.get(4));

            SubjectMarks preview = new SubjectMarks(s1, s2, s3, s4, s5);
            view.updatePreview(
                    String.format("%.2f / 500", preview.getTotal()),
                    String.format("%.2f", preview.getAverage()),
                    String.format("%.2f%%", preview.getPercentage()),
                    preview.getGrade() + " (" + preview.getGradeScale().getDescription() + ")"
            );
        } catch (ValidationException ex) {
            view.updatePreview("-- / 500", "--", "--%", "Incomplete / Invalid");
        }
    }

    private void refreshTableAndSummary(List<Student> records) {
        displayedStudents.setAll(records);
        StudentSummary summary = studentService.computeSummary(records);
        view.updateSummary(
                summary.totalStudents(),
                summary.averagePercentage(),
                summary.highestPercentage(),
                summary.topStudentName(),
                summary.passRate()
        );
    }

    private void selectStudentById(String studentId) {
        for (Student student : displayedStudents) {
            if (student.getStudentId().equalsIgnoreCase(studentId)) {
                view.getStudentTable().getSelectionModel().select(student);
                break;
            }
        }
    }

    private void handleError(String title, String message) {
        view.setStatus(title + ": " + message, true);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
