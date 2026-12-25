package com.code.campusroutevisualizer;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;

/** Starts the app. The schedule is read in the background, so the window appears straight away. */
public final class MainApp extends Application {
    private Scene scene;
    private MainView view;
    private AppController controller;

    @Override
    public void start(Stage stage) {
        VBox loading = new VBox(16, new ProgressIndicator(), new Label("Reading the schedule"));
        loading.getStyleClass().addAll("app", "loading");
        scene = new Scene(loading, 1200, 760);
        scene.getStylesheets().add(getClass().getResource("app.css").toExternalForm());
        stage.setTitle("Route Visualizer");
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();

        Task<ScheduleRepository> task = new Task<>() {
            @Override
            protected ScheduleRepository call() throws IOException {
                try (InputStream excel = MainApp.class.getResourceAsStream("schedule.xlsx")) {
                    return new InMemoryScheduleRepository(ExcelScheduleReader.read(excel));
                }
            }
        };
        task.setOnSucceeded(event -> showMain(task.getValue()));
        task.setOnFailed(event -> loading.getChildren().setAll(
                new Label("The schedule could not be read: " + task.getException().getMessage())));
        Thread thread = new Thread(task, "schedule-reader");
        thread.setDaemon(true);
        thread.start();
    }

    private void showMain(ScheduleRepository schedule) {
        try (InputStream csv = getClass().getResourceAsStream("buildings.csv")) {
            BuildingLocator locator = new CsvBuildingLocator(csv);
            MapView map = new MapView(locator, new Image(getClass().getResource("ground.png").toExternalForm()));
            view = new MainView(map);
            controller = new AppController(view, map, schedule, new TimeOrderedRouteCalculator(locator));
            scene.setRoot(view.root());
        } catch (IOException e) {
            throw new IllegalStateException("The campus map could not be read", e);
        }
        if (getParameters().getRaw().contains("--screenshots")) takeScreenshots();
    }

    // ---------- README pictures ----------

    private record Shot(String name, Runnable prepare) { }

    private void takeScreenshots() {
        Deque<Shot> shots = new ArrayDeque<>();
        shots.add(new Shot("route", controller::addSample));
        shots.add(new Shot("search", () -> view.type("software")));
        takeNext(shots);
    }

    private void takeNext(Deque<Shot> shots) {
        if (shots.isEmpty()) {
            Platform.exit();
            return;
        }
        Shot shot = shots.remove();
        shot.prepare().run();
        PauseTransition wait = new PauseTransition(Duration.seconds(2.5));
        wait.setOnFinished(event -> {
            Path file = Path.of("docs", shot.name() + ".png");
            try {
                Screenshots.save(scene, file);
                System.out.println("Saved " + file);
            } catch (IOException e) {
                System.err.println("Could not save " + file + ": " + e.getMessage());
            }
            takeNext(shots);
        });
        wait.play();
    }

    public static void main(String[] args) {
        // ImageIO is only used to write PNG files, so keep AWT from starting its own window system
        System.setProperty("java.awt.headless", "true");
        launch(args);
    }
}
