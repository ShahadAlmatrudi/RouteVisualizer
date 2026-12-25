package com.code.campusroutevisualizer;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Group;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.shape.Circle;
import javafx.scene.shape.CubicCurve;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Draws the campus and the day's route. Everything is in map units and scaled to fit the window. */
public final class MapView extends Region {
    // The part of the map that is shown, in map units
    private static final double WIDTH = 401;
    private static final double HEIGHT = 385;

    private final BuildingLocator locator;
    private final Group content = new Group();
    private final Group route = new Group();
    private final Map<String, Polygon> shapes = new HashMap<>();
    private final Map<String, Text> numbers = new HashMap<>();
    private final Timeline drawing = new Timeline();

    public MapView(BuildingLocator locator, Image ground) {
        this.locator = locator;
        getStyleClass().add("map");
        setMinSize(0, 0);

        ImageView background = new ImageView(ground);
        background.setFitWidth(WIDTH);
        background.setFitHeight(HEIGHT);
        content.getChildren().add(background);
        for (Building building : locator.all()) addBuilding(building);
        content.getChildren().add(route);
        content.setManaged(false);
        getChildren().add(content);
    }

    private void addBuilding(Building building) {
        Polygon shape = new Polygon();
        for (Building.Point corner : building.outline()) shape.getPoints().addAll(corner.x(), corner.y());
        shape.getStyleClass().add("building");
        Tooltip tooltip = new Tooltip("Building " + building.code());
        tooltip.setShowDelay(Duration.millis(200));
        Tooltip.install(shape, tooltip);
        shapes.put(building.code(), shape);

        Text number = new Text(building.code());
        number.getStyleClass().add("building-number");
        number.setMouseTransparent(true);
        numbers.put(building.code(), number);
        content.getChildren().addAll(shape, number);
        centerText(number, building.center());
        // The size is only known once the stylesheet has been applied
        number.layoutBoundsProperty().addListener((property, before, after) -> centerText(number, building.center()));
    }

    private static void centerText(Text text, Building.Point center) {
        text.setX(center.x() - text.getLayoutBounds().getWidth() / 2);
        text.setY(center.y() + text.getLayoutBounds().getHeight() * 0.32);
    }

    @Override
    protected void layoutChildren() {
        double scale = Math.min(getWidth() / WIDTH, getHeight() / HEIGHT);
        content.getTransforms().setAll(
                new javafx.scene.transform.Translate((getWidth() - WIDTH * scale) / 2, (getHeight() - HEIGHT * scale) / 2),
                new javafx.scene.transform.Scale(scale, scale));
    }

    /** Highlights the day's buildings and draws the walks one after the other. */
    public void show(DayPlan plan) {
        drawing.stop();
        drawing.getKeyFrames().clear();
        route.getChildren().clear();
        shapes.values().forEach(shape -> shape.getStyleClass().remove("visited"));
        numbers.values().forEach(number -> number.setVisible(true));

        double time = 0;
        for (Leg leg : plan.legs()) {
            if (leg.meters() == 0) continue;
            CubicCurve path = createPath(center(leg.from()), center(leg.to()));
            path.getStyleClass().add("path");
            if (leg.isTight()) path.getStyleClass().add("tight");
            double length = center(leg.from()).distanceTo(center(leg.to())) * 1.1;
            path.getStrokeDashArray().setAll(length, length);
            path.setStrokeDashOffset(length);
            route.getChildren().add(path);
            drawing.getKeyFrames().addAll(
                    new KeyFrame(Duration.millis(time), new KeyValue(path.strokeDashOffsetProperty(), length)),
                    new KeyFrame(Duration.millis(time + 420), new KeyValue(path.strokeDashOffsetProperty(), 0)));
            time += 420;
        }
        addMarkers(plan);
        drawing.play();
    }

    /** One marker per building, with the numbers of all classes held there, such as "1" or "3, 4". */
    private void addMarkers(DayPlan plan) {
        Map<String, List<String>> stops = new LinkedHashMap<>();
        for (int i = 0; i < plan.classes().size(); i++) {
            String code = plan.classes().get(i).building();
            if (locator.find(code).isPresent()) stops.computeIfAbsent(code, key -> new ArrayList<>()).add("" + (i + 1));
        }
        stops.forEach((code, order) -> {
            shapes.get(code).getStyleClass().add("visited");
            numbers.get(code).setVisible(false);
            Building.Point center = locator.find(code).orElseThrow().center();
            Text label = new Text(String.join(", ", order));
            label.getStyleClass().add("marker-text");
            Circle circle = new Circle(center.x(), center.y(), order.size() == 1 ? 7.5 : 6 + 2.6 * order.size());
            circle.getStyleClass().add("marker");
            route.getChildren().addAll(circle, label);
            label.layoutBoundsProperty().addListener((property, before, after) -> centerText(label, center));
            centerText(label, center);
        });
    }

    /** A slight curve, so the way there and the way back do not cover each other. */
    private static CubicCurve createPath(Building.Point a, Building.Point b) {
        double bendX = -(b.y() - a.y()) * 0.16, bendY = (b.x() - a.x()) * 0.16;
        CubicCurve curve = new CubicCurve(a.x(), a.y(),
                a.x() + (b.x() - a.x()) * 0.3 + bendX, a.y() + (b.y() - a.y()) * 0.3 + bendY,
                a.x() + (b.x() - a.x()) * 0.7 + bendX, a.y() + (b.y() - a.y()) * 0.7 + bendY,
                b.x(), b.y());
        curve.setFill(null);
        curve.setStrokeLineCap(StrokeLineCap.BUTT);
        return curve;
    }

    private Building.Point center(Course course) { return locator.find(course.building()).orElseThrow().center(); }
}
