package com.code.campusroutevisualizer;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import java.util.List;

public final class MapRenderer implements Renderer {
    private final Canvas canvas;
    private final GraphicsContext g;
    private final Image map;

    public MapRenderer(Canvas canvas, Image map) {
        this.canvas = canvas;
        this.g = canvas.getGraphicsContext2D();
        this.map = map;
    }

    // compute scaling and centering
    private double scale() {
        double cw = canvas.getWidth(), ch = canvas.getHeight();
        double iw = map.getWidth(),  ih = map.getHeight();
        return Math.min(cw / iw, ch / ih);
    }
    private double offsetX(double s){ return (canvas.getWidth()  - map.getWidth()  * s) / 2.0; }
    private double offsetY(double s){ return (canvas.getHeight() - map.getHeight() * s) / 2.0; }

    @Override
    public void drawBackground(double ignoredW, double ignoredH) {
        g.save();
        try {
            double s = scale();
            double ox = offsetX(s), oy = offsetY(s);
            g.setTransform(1, 0, 0, 1, 0, 0);
            g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
            g.setFill(Color.WHITE);
            g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
            g.drawImage(map, ox, oy, map.getWidth() * s, map.getHeight() * s);
        } finally {
            g.restore();
        }
    }

    @Override
    public void drawRoute(List<Building> ordered) {
        drawBackground(0, 0);
        if (ordered == null || ordered.size() < 2) return;

        double s = scale();
        double ox = offsetX(s), oy = offsetY(s);

        g.save();
        try {
            g.setTransform(1,0,0,1,0,0);
            g.setStroke(Color.BLACK);
            g.setLineWidth(3);

            // ---- draw lines + arrowheads ----
            for (int i = 1; i < ordered.size(); i++) {
                Building a = ordered.get(i - 1);
                Building b = ordered.get(i);
                double x1 = ox + a.x() * s, y1 = oy + a.y() * s;
                double x2 = ox + b.x() * s, y2 = oy + b.y() * s;

                g.strokeLine(x1, y1, x2, y2);

                // arrowhead
                double dx = x2 - x1, dy = y2 - y1;
                double ang = Math.atan2(dy, dx);
                double len = 14;
                double a1 = ang - Math.toRadians(25);
                double a2 = ang + Math.toRadians(25);
                g.strokeLine(x2, y2, x2 - len * Math.cos(a1), y2 - len * Math.sin(a1));
                g.strokeLine(x2, y2, x2 - len * Math.cos(a2), y2 - len * Math.sin(a2));
            }

            // ---- numbered yellow markers ----
            g.setTextAlign(TextAlignment.CENTER);
            g.setFont(Font.font(16));

            for (int i = 0; i < ordered.size(); i++) {
                Building b = ordered.get(i);
                double cx = ox + b.x() * s, cy = oy + b.y() * s;

                g.setFill(Color.BLACK);
                g.fillOval(cx - 13, cy - 13, 26, 26);
                g.setFill(Color.web("#FAD94C")); // yellow
                g.fillOval(cx - 11, cy - 11, 22, 22);
                g.setFill(Color.BLACK);
                g.fillText(Integer.toString(i + 1), cx, cy + 5);
            }
        } finally {
            g.restore();
        }
    }
}
