package com.code.campusroutevisualizer;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Builds the window and shows what it is given. It holds no schedule logic. */
public final class MainView {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final double ROW_HEIGHT = 52;

    private final BorderPane root = new BorderPane();
    private final TextField search = new TextField();
    private final ListView<Course> results = new ListView<>();
    private final FlowPane sections = new FlowPane(8, 8);
    private final HBox dayButtons = new HBox();
    private final Map<Day, ToggleButton> buttonsByDay = new EnumMap<>(Day.class);
    private final VBox timeline = new VBox();
    private final Label summary = new Label();
    private final Label message = new Label();

    private Consumer<String> onSearch = text -> { };
    private Consumer<String> onAdd = text -> { };
    private Consumer<String> onRemove = crn -> { };
    private Consumer<Day> onDay = day -> { };
    private Runnable onSample = () -> { };

    public MainView(MapView map) {
        root.getStyleClass().add("app");
        root.setCenter(new StackPane(map));
        root.setLeft(createPanel());
    }

    public Parent root() { return root; }

    public void onSearch(Consumer<String> action) { onSearch = action; }
    /** Called with a CRN, or with several separated by spaces or commas. */
    public void onAdd(Consumer<String> action) { onAdd = action; }
    public void onRemove(Consumer<String> action) { onRemove = action; }
    public void onDay(Consumer<Day> action) { onDay = action; }
    public void onSample(Runnable action) { onSample = action; }

    private Node createPanel() {
        Label title = new Label("Route Visualizer");
        title.getStyleClass().add("title");

        search.setPromptText("Search a course, or paste CRNs");
        search.textProperty().addListener((property, before, after) -> onSearch.accept(after));
        search.setOnAction(event -> addTyped());
        search.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.DOWN && results.isVisible()) {
                results.requestFocus();
                results.getSelectionModel().selectFirst();
            } else if (event.getCode() == KeyCode.ESCAPE) search.clear();
        });

        results.setCellFactory(view -> new ResultCell());
        results.setFixedCellSize(ROW_HEIGHT);
        results.setOnMouseClicked(event -> addSelected());
        results.setOnKeyPressed(event -> { if (event.getCode() == KeyCode.ENTER) addSelected(); });
        showResults(List.of());

        ToggleGroup group = new ToggleGroup();
        for (Day day : Day.values()) {
            ToggleButton button = new ToggleButton(day.shortLabel());
            button.getStyleClass().add("day");
            button.setToggleGroup(group);
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
            button.setOnAction(event -> {
                button.setSelected(true);
                onDay.accept(day);
            });
            buttonsByDay.put(day, button);
            dayButtons.getChildren().add(button);
        }
        dayButtons.getChildren().get(0).getStyleClass().add("first");
        dayButtons.getChildren().get(dayButtons.getChildren().size() - 1).getStyleClass().add("last");

        ScrollPane scroll = new ScrollPane(timeline);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        summary.getStyleClass().add("summary");
        summary.setWrapText(true);
        summary.setMinHeight(Region.USE_PREF_SIZE);
        message.getStyleClass().add("message");
        message.setWrapText(true);
        message.setMinHeight(Region.USE_PREF_SIZE);

        VBox panel = new VBox(14, title, search, results, message, sections, dayButtons, scroll, summary);
        panel.getStyleClass().add("panel");
        return panel;
    }

    private void addTyped() {
        String text = search.getText().trim();
        if (text.matches("[\\d,\\s]+")) onAdd.accept(text);
        else if (!results.getItems().isEmpty()) onAdd.accept(results.getItems().get(0).crn());
        else return;
        search.clear();
    }

    private void addSelected() {
        Course course = results.getSelectionModel().getSelectedItem();
        if (course == null) return;
        onAdd.accept(course.crn());
        search.clear();
        search.requestFocus();
    }

    public void showResults(List<Course> courses) {
        results.getItems().setAll(courses);
        results.setVisible(!courses.isEmpty());
        results.setManaged(!courses.isEmpty());
        double height = Math.min(courses.size(), 5) * ROW_HEIGHT + 2;
        results.setMinHeight(height);
        results.setPrefHeight(height);
    }

    public void showMessage(String text) {
        message.setText(text);
        message.setVisible(!text.isEmpty());
        message.setManaged(!text.isEmpty());
    }

    /** One chip per chosen section. Clicking a chip removes it. */
    public void showSections(List<Course> chosen) {
        sections.getChildren().clear();
        for (Course course : chosen) {
            Button chip = new Button(course.code() + "  \u00d7");
            chip.getStyleClass().add("chip");
            chip.setAccessibleText("Remove " + course.code());
            chip.setOnAction(event -> onRemove.accept(course.crn()));
            sections.getChildren().add(chip);
        }
        boolean any = !chosen.isEmpty();
        for (Node node : List.of(sections, dayButtons, summary)) {
            node.setVisible(any);
            node.setManaged(any);
        }
        if (!any) showEmpty();
    }

    private void showEmpty() {
        Label text = new Label("Add your sections to see where each day takes you and how long you have between classes.");
        text.setWrapText(true);
        text.getStyleClass().add("muted");
        Button sample = new Button("Try a sample schedule");
        sample.setOnAction(event -> onSample.run());
        VBox box = new VBox(14, text, sample);
        timeline.getChildren().setAll(box);
    }

    public void showDay(DayPlan plan) {
        buttonsByDay.get(plan.day()).setSelected(true);
        timeline.getChildren().clear();
        if (plan.classes().isEmpty()) {
            Label free = new Label("No classes on " + plan.day().label() + ".");
            free.getStyleClass().add("muted");
            timeline.getChildren().add(free);
            summary.setText("");
            return;
        }
        for (int i = 0; i < plan.classes().size(); i++) {
            Course course = plan.classes().get(i);
            timeline.getChildren().add(createClassRow(i + 1, course, plan.notOnMap().contains(course)));
            for (Leg leg : plan.legs()) if (leg.from() == course) timeline.getChildren().add(createWalkRow(leg));
        }
        if (plan.legs().stream().noneMatch(Leg::distanceKnown) && !plan.notOnMap().isEmpty()) {
            summary.setText("Walking distance is unknown, because some buildings are not on this map.");
            return;
        }
        summary.setText(String.format("About %,d m and %d min of walking on %s, measured in straight lines%s.",
                Math.round(plan.totalMeters() / 10) * 10, plan.totalWalkMinutes(), plan.day().label(),
                plan.notOnMap().isEmpty() ? "" : ". Buildings that are not on this map are left out"));
    }

    private Node createClassRow(int number, Course course, boolean notOnMap) {
        Label marker = new Label("" + number);
        marker.getStyleClass().addAll("number", notOnMap ? "number-off" : "number-on");
        Label title = new Label(course.code() + "  " + course.title());
        title.getStyleClass().add("class-title");
        title.setWrapText(true);
        String place = course.building().isEmpty() ? "No building listed" : "Building " + course.building()
                + (course.room().isEmpty() ? "" : ", room " + course.room());
        Label details = new Label(TIME.format(course.start()) + " to " + TIME.format(course.end()) + ". " + place
                + (notOnMap && !course.building().isEmpty() ? " (not on this map)" : ""));
        details.getStyleClass().add("muted");
        details.setWrapText(true);
        VBox text = new VBox(2, title, details);
        HBox.setHgrow(text, Priority.ALWAYS);
        text.setMinWidth(0);
        HBox row = new HBox(12, marker, text);
        row.getStyleClass().add("class-row");
        return row;
    }

    private Node createWalkRow(Leg leg) {
        String walk = !leg.distanceKnown() ? "Distance unknown"
                : leg.meters() == 0 ? "Same building"
                : String.format("%d m, %d min walk", Math.round(leg.meters() / 10) * 10, leg.walkMinutes());
        String text = leg.overlaps() ? "These two classes overlap"
                : String.format("%s, %d min break%s", walk, leg.gapMinutes(), leg.isTight() ? " (tight)" : "");
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add(leg.overlaps() || leg.isTight() ? "walk-tight" : "walk");
        Region line = new Region();
        line.getStyleClass().add("walk-line");
        HBox row = new HBox(12, line, label);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("walk-row");
        return row;
    }

    /** Fills the search box, as if the text had been typed. */
    void type(String text) { search.setText(text); }

    private static final class ResultCell extends ListCell<Course> {
        @Override
        protected void updateItem(Course course, boolean empty) {
            super.updateItem(course, empty);
            setText(null);
            if (empty || course == null) {
                setGraphic(null);
                return;
            }
            Label title = new Label(course.code() + "  " + course.title());
            title.getStyleClass().add("class-title");
            Label details = new Label("Section " + course.section() + " " + course.type() + ", CRN " + course.crn()
                    + ", " + TIME.format(course.start()));
            details.getStyleClass().add("muted");
            VBox box = new VBox(1, title, details);
            box.setMinWidth(0);
            box.setPrefWidth(1); // let long titles shorten instead of scrolling sideways
            setGraphic(box);
        }
    }
}
