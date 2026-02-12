package com.code.campusroutevisualizer;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.List;


public final class ArrowRenderer implements Renderer {

    private final Pane overlay;

    public ArrowRenderer(Pane overlay) {
        this.overlay = overlay;
    }

    /** For an overlay renderer, “background” just means: clear anything previously drawn. */
    @Override
    public void drawBackground(double ignoredW, double ignoredH) {
        overlay.getChildren().clear();
    }

    @Override
    public void drawRoute(List<Building> ordered) {
        overlay.getChildren().clear();
        if (ordered == null || ordered.size() < 1) return;
        // 1) Numbered markers
        for (int i = 0; i < ordered.size(); i++) {
            Building b = ordered.get(i);
            double x = b.x(), y = b.y();
            Circle ring = new Circle(x, y, 11, Color.BLACK);
            Circle fill = new Circle(x, y, 8, Color.GOLD);
            Text num = new Text(Integer.toString(i + 1));
            num.setFont(Font.font(14));
            num.setFill(Color.BLACK);
            // rough centering for 1–9
            num.setX(x - 4.5);
            num.setY(y + 4.5);
            overlay.getChildren().addAll(ring, fill, num);
        }
        // 2) Lines + arrowheads between consecutive buildings
        for (int i = 1; i < ordered.size(); i++) {
            Building a = ordered.get(i - 1);
            Building b = ordered.get(i);
            Line seg = new Line(a.x(), a.y(), b.x(), b.y());
            seg.setStroke(Color.BLACK);
            seg.setStrokeWidth(3);
            // arrowhead pointing to b
            double dx = b.x() - a.x();
            double dy = b.y() - a.y();
            double ang = Math.atan2(dy, dx);
            double len = 14; // arrow size
            double a1  = ang - Math.toRadians(25);
            double a2  = ang + Math.toRadians(25);
            double x1 = b.x() - len * Math.cos(a1);
            double y1 = b.y() - len * Math.sin(a1);
            double x2 = b.x() - len * Math.cos(a2);
            double y2 = b.y() - len * Math.sin(a2);
            Polygon head = new Polygon(
                    b.x(), b.y(),
                    x1,  y1,
                    x2,  y2
            );
            head.setFill(Color.BLACK);
            overlay.getChildren().addAll(seg, head);
        }
    }
}
