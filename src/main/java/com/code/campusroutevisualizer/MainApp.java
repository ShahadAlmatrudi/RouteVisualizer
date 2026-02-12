package com.code.campusroutevisualizer;

import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.InputStream;
import java.net.URL;

public final class MainApp extends Application {

    private static final double PX_TO_METER = 1.30;
    private static final String EXCEL_RES   = "/com/code/campusroutevisualizer/schedule.xlsx";
    private static final String MAP_RES     = "/com/code/campusroutevisualizer/map.png";

    @Override
    public void start(Stage stage) {
        // 1) Build view
        MainView view = new MainView();

        // 2) Load repository (Excel → fallback)
        ScheduleRepository repo;
        try (InputStream in = getClass().getResourceAsStream(EXCEL_RES)) {
            repo = (in != null) ? new PoiScheduleRepository(in) : new InMemoryScheduleRepository();
        } catch (Exception e) {
            System.err.println("Excel load failed; using demo data. Reason: " + e.getMessage());
            repo = new InMemoryScheduleRepository();
        }

        // 3) Map image
        URL mapUrl = getClass().getResource(MAP_RES);
        if (mapUrl != null) {
            view.setMapImage(new Image(mapUrl.toExternalForm()));
        }

        // 4) Plug interchangeable modules
        RouteCalculator router = new GreedyRouteCalculator();
        BuildingLocator locator = new HardcodedBuildingLocator();
        Renderer renderer = new ArrowRenderer(view.overlay());

        // 5) Wire controller
        new AppController(view, repo, router, locator, renderer, PX_TO_METER);

        // 6) Show
        stage.setTitle("Campus Route Visualizer");
        stage.setScene(view.scene());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
