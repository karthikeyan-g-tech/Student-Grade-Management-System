package com.studentgrade.ui;

import com.studentgrade.model.Student;
import com.studentgrade.model.SubjectMarks;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Builds the JavaFX user interface for the Student Grade Management System.
 */
public class StudentGradeView {

    private final BorderPane root = new BorderPane();

    // Summary KPI labels
    private final Label totalStudentsValue = new Label("0");
    private final Label averagePercentageValue = new Label("0.0%");
    private final Label topStudentValue = new Label("-");
    private final Label topStudentScoreLabel = new Label("Best score: -");
    private final Label passRateValue = new Label("0.0%");

    // Search and table controls
    private final TextField searchField = new TextField();
    private final Button clearSearchButton = new Button("Clear");
    private final Button refreshButton = new Button("Refresh");
    private final TableView<Student> studentTable = new TableView<>();

    // Student form controls
    private final Label formModeLabel = new Label("Add New Student");
    private final TextField studentIdField = new TextField();
    private final TextField nameField = new TextField();
    private final ComboBox<String> departmentCombo = new ComboBox<>();
    private final ComboBox<Integer> semesterCombo = new ComboBox<>();

    // Five subject mark fields
    private final TextField subject1Field = new TextField();
    private final TextField subject2Field = new TextField();
    private final TextField subject3Field = new TextField();
    private final TextField subject4Field = new TextField();
    private final TextField subject5Field = new TextField();

    // Live calculation preview labels
    private final Label previewTotalLabel = new Label("0.00 / 500");
    private final Label previewAverageLabel = new Label("0.00");
    private final Label previewPercentageLabel = new Label("0.00%");
    private final Label previewGradeLabel = new Label("-");

    // CRUD action buttons
    private final Button addButton = new Button("Add Student");
    private final Button updateButton = new Button("Update Record");
    private final Button deleteButton = new Button("Delete Record");
    private final Button clearFormButton = new Button("Clear Form");

    // Status bar
    private final Label statusLabel = new Label("Ready");

    public StudentGradeView() {
        buildLayout();
    }

    private void buildLayout() {
        root.setTop(createHeader());
        root.setCenter(createMainContent());
        root.setBottom(createStatusBar());
    }

    private VBox createHeader() {
        Label title = new Label("Student Grade Management System");
        title.getStyleClass().add("header-title");

        Label subtitle = new Label("Manage student records, five-subject marks, percentage metrics, and automated grading");
        subtitle.getStyleClass().add("header-subtitle");

        VBox titleBox = new VBox(3, title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label dbBadge = new Label("SQLite JDBC Connected");
        dbBadge.getStyleClass().add("db-badge");

        HBox headerRow = new HBox(16, titleBox, spacer, dbBadge);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        headerRow.getStyleClass().add("header-bar");

        return new VBox(headerRow);
    }

    private VBox createMainContent() {
        HBox summaryStrip = createSummaryStrip();

        VBox tableCard = createTableSection();
        HBox.setHgrow(tableCard, Priority.ALWAYS);

        VBox formCard = createFormSection();
        formCard.setPrefWidth(390);
        formCard.setMinWidth(350);

        HBox splitPane = new HBox(16, tableCard, formCard);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        VBox content = new VBox(16, summaryStrip, splitPane);
        content.setPadding(new Insets(16, 20, 16, 20));
        return content;
    }

    private HBox createSummaryStrip() {
        VBox card1 = createSummaryCard("TOTAL STUDENTS", totalStudentsValue, new Label("Active records in view"));
        VBox card2 = createSummaryCard("CLASS AVERAGE", averagePercentageValue, new Label("Mean percentage"));
        VBox card3 = createSummaryCard("TOP PERFORMER", topStudentValue, topStudentScoreLabel);
        VBox card4 = createSummaryCard("PASS RATE", passRateValue, new Label("Grade D or higher (>= 50%)"));

        HBox row = new HBox(14, card1, card2, card3, card4);
        for (var node : row.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }
        return row;
    }

    private VBox createSummaryCard(String labelText, Label valueLabel, Label subLabel) {
        Label title = new Label(labelText);
        title.getStyleClass().add("summary-label");

        valueLabel.getStyleClass().add("summary-value");
        subLabel.getStyleClass().add("summary-subvalue");

        VBox card = new VBox(4, title, valueLabel, subLabel);
        card.getStyleClass().add("summary-card");
        return card;
    }

    private VBox createTableSection() {
        Label tableTitle = new Label("Student Records");
        tableTitle.getStyleClass().add("section-title");

        searchField.setPromptText("Search by Student ID or Name...");
        searchField.setPrefWidth(260);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        clearSearchButton.getStyleClass().add("btn-neutral");
        refreshButton.getStyleClass().add("btn-neutral");

        HBox searchBar = new HBox(8, tableTitle, new Region(), searchField, clearSearchButton, refreshButton);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchBar.getChildren().get(1), Priority.ALWAYS);

        configureTable();
        VBox.setVgrow(studentTable, Priority.ALWAYS);

        VBox tableCard = new VBox(12, searchBar, studentTable);
        tableCard.getStyleClass().add("panel-card");
        return tableCard;
    }

    private void configureTable() {
        studentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        studentTable.setPlaceholder(new Label("No student records found. Add a student or clear the search filter."));

        TableColumn<Student, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStudentId()));
        idCol.setMinWidth(80);

        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        nameCol.setMinWidth(130);

        TableColumn<Student, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDepartment()));
        deptCol.setMinWidth(125);

        TableColumn<Student, Number> semCol = new TableColumn<>("Sem");
        semCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getSemester()));
        semCol.setMinWidth(48);
        semCol.setMaxWidth(58);

        TableColumn<Student, Number> s1Col = createMarkColumn("Math", SubjectMarks.SUBJECT_NAMES.get(0), 0);
        TableColumn<Student, Number> s2Col = createMarkColumn("Prog", SubjectMarks.SUBJECT_NAMES.get(1), 1);
        TableColumn<Student, Number> s3Col = createMarkColumn("DSA", SubjectMarks.SUBJECT_NAMES.get(2), 2);
        TableColumn<Student, Number> s4Col = createMarkColumn("DBMS", SubjectMarks.SUBJECT_NAMES.get(3), 3);
        TableColumn<Student, Number> s5Col = createMarkColumn("Net", SubjectMarks.SUBJECT_NAMES.get(4), 4);

        TableColumn<Student, Number> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getTotalMarks()));
        totalCol.setCellFactory(col -> formatNumberCell("%.1f"));
        totalCol.setMinWidth(62);

        TableColumn<Student, Number> avgCol = new TableColumn<>("Avg");
        avgCol.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getAverageMarks()));
        avgCol.setCellFactory(col -> formatNumberCell("%.1f"));
        avgCol.setMinWidth(56);

        TableColumn<Student, Number> pctCol = new TableColumn<>("%");
        pctCol.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getPercentage()));
        pctCol.setCellFactory(col -> formatNumberCell("%.1f%%"));
        pctCol.setMinWidth(60);

        TableColumn<Student, String> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGrade()));
        gradeCol.setMinWidth(66);
        gradeCol.setCellFactory(col -> new TableCell<>() {
            private final Label badge = new Label();

            @Override
            protected void updateItem(String grade, boolean empty) {
                super.updateItem(grade, empty);
                if (empty || grade == null) {
                    setGraphic(null);
                    return;
                }
                badge.setText(grade);
                badge.getStyleClass().setAll("grade-pill", resolveGradeStyle(grade));
                setGraphic(badge);
                setAlignment(Pos.CENTER);
            }
        });

        studentTable.getColumns().setAll(
                List.of(idCol, nameCol, deptCol, semCol, s1Col, s2Col, s3Col, s4Col, s5Col, totalCol, avgCol, pctCol, gradeCol)
        );
    }

    private TableColumn<Student, Number> createMarkColumn(String shortTitle, String fullName, int index) {
        TableColumn<Student, Number> col = new TableColumn<>();
        Label headerLabel = new Label(shortTitle);
        headerLabel.setTooltip(new Tooltip(fullName + " (0-100)"));
        col.setGraphic(headerLabel);
        col.setCellValueFactory(data -> {
            Student s = data.getValue();
            double value = switch (index) {
                case 0 -> s.getSubject1();
                case 1 -> s.getSubject2();
                case 2 -> s.getSubject3();
                case 3 -> s.getSubject4();
                default -> s.getSubject5();
            };
            return new SimpleDoubleProperty(value);
        });
        col.setCellFactory(c -> formatNumberCell("%.0f"));
        col.setMinWidth(50);
        return col;
    }

    private TableCell<Student, Number> formatNumberCell(String format) {
        return new TableCell<>() {
            @Override
            protected void updateItem(Number value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : String.format(format, value.doubleValue()));
                setAlignment(Pos.CENTER_RIGHT);
            }
        };
    }

    private String resolveGradeStyle(String grade) {
        return switch (grade) {
            case "A+", "A" -> "grade-a";
            case "B" -> "grade-b";
            case "C", "D" -> "grade-c";
            default -> "grade-f";
        };
    }

    private VBox createFormSection() {
        formModeLabel.getStyleClass().add("section-title");

        GridPane profileGrid = new GridPane();
        profileGrid.setHgap(10);
        profileGrid.setVgap(8);
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(38);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(62);
        profileGrid.getColumnConstraints().addAll(c1, c2);

        studentIdField.setPromptText("e.g. STU-107");
        nameField.setPromptText("Full student name");

        departmentCombo.setEditable(true);
        departmentCombo.setItems(FXCollections.observableArrayList(
                "Computer Science",
                "Software Engineering",
                "Information Technology",
                "Data Science",
                "Cybersecurity",
                "Electronics Engineering"
        ));
        departmentCombo.setMaxWidth(Double.MAX_VALUE);
        departmentCombo.setPromptText("Select or type department");

        semesterCombo.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5, 6, 7, 8));
        semesterCombo.setMaxWidth(Double.MAX_VALUE);
        semesterCombo.setValue(1);

        profileGrid.add(createFieldLabel("Student ID *"), 0, 0);
        profileGrid.add(studentIdField, 1, 0);
        profileGrid.add(createFieldLabel("Full Name *"), 0, 1);
        profileGrid.add(nameField, 1, 1);
        profileGrid.add(createFieldLabel("Department *"), 0, 2);
        profileGrid.add(departmentCombo, 1, 2);
        profileGrid.add(createFieldLabel("Semester *"), 0, 3);
        profileGrid.add(semesterCombo, 1, 3);

        Label marksHeading = new Label("Five Subject Marks (0 - 100)");
        marksHeading.getStyleClass().add("sub-section-title");

        GridPane marksGrid = new GridPane();
        marksGrid.setHgap(10);
        marksGrid.setVgap(8);
        marksGrid.getColumnConstraints().addAll(c1, c2);

        List<TextField> markFields = List.of(subject1Field, subject2Field, subject3Field, subject4Field, subject5Field);
        for (int i = 0; i < SubjectMarks.SUBJECT_COUNT; i++) {
            TextField field = markFields.get(i);
            field.setPromptText("0 - 100");
            marksGrid.add(createFieldLabel(SubjectMarks.SUBJECT_NAMES.get(i)), 0, i);
            marksGrid.add(field, 1, i);
        }

        VBox previewBox = createPreviewBox();

        addButton.getStyleClass().add("btn-primary");
        updateButton.getStyleClass().add("btn-secondary");
        deleteButton.getStyleClass().add("btn-danger");
        clearFormButton.getStyleClass().add("btn-neutral");

        addButton.setMaxWidth(Double.MAX_VALUE);
        updateButton.setMaxWidth(Double.MAX_VALUE);
        deleteButton.setMaxWidth(Double.MAX_VALUE);
        clearFormButton.setMaxWidth(Double.MAX_VALUE);

        updateButton.setDisable(true);
        deleteButton.setDisable(true);

        HBox row1Buttons = new HBox(8, addButton, updateButton);
        HBox.setHgrow(addButton, Priority.ALWAYS);
        HBox.setHgrow(updateButton, Priority.ALWAYS);

        HBox row2Buttons = new HBox(8, deleteButton, clearFormButton);
        HBox.setHgrow(deleteButton, Priority.ALWAYS);
        HBox.setHgrow(clearFormButton, Priority.ALWAYS);

        VBox formBody = new VBox(12,
                formModeLabel,
                new Separator(),
                profileGrid,
                marksHeading,
                marksGrid,
                previewBox,
                row1Buttons,
                row2Buttons
        );

        ScrollPane scrollPane = new ScrollPane(formBody);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox formCard = new VBox(scrollPane);
        formCard.getStyleClass().add("panel-card");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        return formCard;
    }

    private VBox createPreviewBox() {
        Label previewTitle = new Label("Live Calculation Preview");
        previewTitle.getStyleClass().add("sub-section-title");

        GridPane metrics = new GridPane();
        metrics.setHgap(12);
        metrics.setVgap(6);

        ColumnConstraints half = new ColumnConstraints();
        half.setPercentWidth(50);
        metrics.getColumnConstraints().addAll(half, half);

        metrics.add(createPreviewItem("Total Marks", previewTotalLabel), 0, 0);
        metrics.add(createPreviewItem("Average", previewAverageLabel), 1, 0);
        metrics.add(createPreviewItem("Percentage", previewPercentageLabel), 0, 1);
        metrics.add(createPreviewItem("Assigned Grade", previewGradeLabel), 1, 1);

        VBox box = new VBox(6, previewTitle, metrics);
        box.getStyleClass().add("preview-box");
        return box;
    }

    private VBox createPreviewItem(String title, Label valueLabel) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("preview-metric-label");
        valueLabel.getStyleClass().add("preview-metric-value");
        return new VBox(2, titleLabel, valueLabel);
    }

    private Label createFieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    private HBox createStatusBar() {
        statusLabel.getStyleClass().add("status-ok");
        HBox bar = new HBox(statusLabel);
        bar.getStyleClass().add("status-bar");
        return bar;
    }

    public Parent getRoot() {
        return root;
    }

    public TableView<Student> getStudentTable() {
        return studentTable;
    }

    public TextField getSearchField() {
        return searchField;
    }

    public Button getClearSearchButton() {
        return clearSearchButton;
    }

    public Button getRefreshButton() {
        return refreshButton;
    }

    public Label getFormModeLabel() {
        return formModeLabel;
    }

    public TextField getStudentIdField() {
        return studentIdField;
    }

    public TextField getNameField() {
        return nameField;
    }

    public ComboBox<String> getDepartmentCombo() {
        return departmentCombo;
    }

    public ComboBox<Integer> getSemesterCombo() {
        return semesterCombo;
    }

    public TextField getSubject1Field() {
        return subject1Field;
    }

    public TextField getSubject2Field() {
        return subject2Field;
    }

    public TextField getSubject3Field() {
        return subject3Field;
    }

    public TextField getSubject4Field() {
        return subject4Field;
    }

    public TextField getSubject5Field() {
        return subject5Field;
    }

    public Button getAddButton() {
        return addButton;
    }

    public Button getUpdateButton() {
        return updateButton;
    }

    public Button getDeleteButton() {
        return deleteButton;
    }

    public Button getClearFormButton() {
        return clearFormButton;
    }

    public void updateSummary(int totalStudents, double avgPercentage, double highestPercentage, String topName, double passRate) {
        totalStudentsValue.setText(String.valueOf(totalStudents));
        averagePercentageValue.setText(String.format("%.1f%%", avgPercentage));
        topStudentValue.setText(topName);
        topStudentScoreLabel.setText(totalStudents > 0
                ? String.format("Best score: %.1f%%", highestPercentage)
                : "Best score: -");
        passRateValue.setText(String.format("%.1f%%", passRate));
    }

    public void updatePreview(String total, String average, String percentage, String grade) {
        previewTotalLabel.setText(total);
        previewAverageLabel.setText(average);
        previewPercentageLabel.setText(percentage);
        previewGradeLabel.setText(grade);
    }

    public void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().setAll(isError ? "status-error" : "status-ok");
    }
}
