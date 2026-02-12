package com.code.campusroutevisualizer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;


public final class MainView {

    // UI nodes (private)
    private final TextField crnField = new TextField();
    private final ToggleGroup dayGroup = new ToggleGroup();
    private final ToggleButton u=new ToggleButton("U"), m=new ToggleButton("M"),
            t=new ToggleButton("T"), w=new ToggleButton("W"),
            r=new ToggleButton("R");
    private final TextArea resultsArea = new TextArea();
    private final Button visualizeBtn = new Button("Visualize");
    private final ImageView mapView = new ImageView();
    private final Pane overlay = new Pane();
    private final Scene scene;

    public MainView() {
        // Top: CRN input
        Label crnLabel = new Label("Enter Student CRN Numbers");
        crnLabel.setStyle("-fx-font-size:14px;-fx-font-weight:bold;");
        crnField.setPromptText("14297 13602 14312 13368");
        crnField.setFont(Font.font(18));
        crnField.setPrefWidth(780);

        HBox top = new HBox(12, crnLabel, crnField);
        top.setPadding(new Insets(12));
        top.setAlignment(Pos.CENTER_LEFT);

        // Left: Map + overlay
        mapView.setPreserveRatio(true);
        mapView.setFitWidth(900);
        mapView.setFitHeight(700);

        overlay.setPickOnBounds(false);
        overlay.setMouseTransparent(true);

        StackPane mapStack = new StackPane(mapView, overlay);
        mapStack.setPadding(new Insets(12));
        mapStack.setStyle("-fx-background-color:white;-fx-border-color:#E5E5EA;-fx-border-width:1;");

        // Right: Controls & results
        for (ToggleButton b : new ToggleButton[]{u,m,t,w,r}) {
            b.setToggleGroup(dayGroup);
            b.setMinWidth(48);
        }
        t.setSelected(true);
        HBox dayRow = new HBox(8, u, m, t, w, r);

        resultsArea.setEditable(false);
        resultsArea.setPrefColumnCount(28);
        resultsArea.setPrefRowCount(22);

        VBox right = new VBox(12, new Label("Results"), dayRow, resultsArea, visualizeBtn);
        right.setPadding(new Insets(12));
        right.setPrefWidth(380);

        // Root
        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setLeft(mapStack);
        root.setCenter(right);
        root.setPadding(new Insets(12));

        scene = new Scene(root, 1320, 780);
    }



    // Read-only access to the Scene for MainApp.
    public Scene scene() { return scene; }

    /** Set the map image without exposing the ImageView reference. */
    public void setMapImage(Image image) { this.mapView.setImage(image); }

    /** The transparent overlay where a Renderer draws shapes. */
    public Pane overlay() { return overlay; }

    /** Register the action for the Visualize button. */
    public void onVisualize(Runnable action) {
        visualizeBtn.setOnAction(e -> action.run());
    }

    /** Disable any click behavior on the map (keeps the UI silent on clicks). */
    public void disableMapClicks() {
        mapView.setOnMouseClicked(null);
        overlay.setOnMouseClicked(null);
    }

    /** Get the raw CRN input text. */
    public String getCrnInput() { return crnField.getText(); }

    /** Compute the selected Day from the toggle buttons (kept inside the view). */
    public Day selectedDay() {
        var tgl = dayGroup.getSelectedToggle();
        if (tgl == null) return Day.T;
        String txt = ((ToggleButton) tgl).getText();
        return switch (txt) {
            case "U" -> Day.U;
            case "M" -> Day.M;
            case "T" -> Day.T;
            case "W" -> Day.W;
            case "R" -> Day.R;
            default -> Day.T;
        };
    }

    /** Set the results text (controller writes here). */
    public void setResultsText(String text) { resultsArea.setText(text); }
}
