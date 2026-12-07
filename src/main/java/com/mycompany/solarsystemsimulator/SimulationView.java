/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.solarsystemsimulator;

import java.util.List;
<<<<<<< HEAD
import java.util.Map;
import javafx.geometry.Point3D;
=======
import javafx.geometry.Point2D;
>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 *
 * @author 2551365
 */
public class SimulationView {
    private static final double MIN_CLICK_RADIUS = 6; // Pixels

    private Canvas canvas;
    private GraphicsContext gc;
    private Simulation simulation;
<<<<<<< HEAD
    private static final double DISTANCE_SCALE = 100; // Maximum pixels per AU before zooming.
    private static final double ORBIT_LINE_WIDTH = 1.5;
    private double planetScaleFactor = 100000;
=======
    private Body selectedBody;
    private Image starBackground;
    private static final double DISTANCE_SCALE = 100; // Pixels per AU
    private static final double PLANET_SCALE_FACTOR = 100000;
>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
    
    // Used for camera translation
    private double cameraX;
    private double cameraY;
    
    private double zoomX = 1;
    private double zoomY = 1;
    private Body selectedBody;
    private double overviewX;
    private double overviewY;
    private double overviewZoomX;
    private double overviewZoomY;
    private Map<Body, List<Point3D>> orbitPaths;
    private double orbitExtentX;
    private double orbitExtentY;
            
    
    public SimulationView(Canvas canvas, Simulation simulation) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.simulation = simulation;
<<<<<<< HEAD
        regenerateOrbits();
=======
        starBackground = new Image(getClass().getResource("starfield.png").toExternalForm());
        
        // Center the camera on (0,0)
//        cameraX = canvas.getWidth() / 2;
        cameraX = 450;
//        cameraY = canvas.getHeight() / 2;;
        cameraY = 300;
>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
    }

    public void render() {
        double distanceScale = distanceScale();
        updateCamera(distanceScale);
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.drawImage(starBackground, 0, 0, canvas.getWidth(), canvas.getHeight());
        
        
<<<<<<< HEAD
        drawOrbitPaths(distanceScale);

        // Saves the currnt transform
        gc.save();
        // Center the canvas and scales everything
        gc.translate(canvas.getWidth() / 2 + cameraX, canvas.getHeight() / 2 + cameraY);
        gc.scale(zoomX, zoomY);
        
        for (int i = 0; i < simulation.getBodies().size(); i++) {
            Body body = simulation.getBodies().get(i);
            
            double x = body.getPosition().getX() * distanceScale;
            double y = body.getPosition().getY() * distanceScale;
            
            double radius = drawRadius(body, distanceScale);

=======
        // Saves the current transform
        gc.save();
        // Sets the transform
        gc.setTransform(
            zoomX, 0,
            0, zoomY,
            cameraX, cameraY
        );
        
        
        for (Body body : simulation.getBodies()) {
            Point2D center = scaledPosition(body);
            double radius = Math.max(drawRadius(body), 2 / Math.min(zoomX, zoomY));
>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
            gc.setFill(body.getColor());
            gc.fillOval(center.getX() - radius, center.getY() - radius, radius * 2, radius * 2);
        }

        // Draw names after restoring the transform so the text stays the same size.
        for (Body body : simulation.getBodies()) {
            Point2D center = scaledPosition(body);
            if (body == selectedBody) {
                double radiusX = Math.max(drawRadius(body), 6) + 4;
                double radiusY = Math.max(drawRadius(body), 6) + 4;
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(2);
                gc.strokeOval(center.getX() - radiusX, center.getY() - radiusY, radiusX * 2, radiusY * 2);
                gc.setFill(Color.WHITE);
            } else {
                gc.setFill(Color.WHITE);
            }
            gc.fillText(body.getName(), center.getX() + 6, center.getY() - 8);
        }
        
        // Restores the saved transform
        gc.restore();
    }

<<<<<<< HEAD
    private double drawRadius(Body body, double distanceScale) {
        double radius = Math.min(Math.max(body.getRadius() * planetScaleFactor, 0.5), 5);
        return Math.max(0.5, radius * (selectedBody == null ? Math.sqrt(distanceScale / DISTANCE_SCALE) : 1));
    }

    public Body findBody(double canvasX, double canvasY) {
        double distanceScale = distanceScale();
        Body closest = null;
        double closestDistance = Double.POSITIVE_INFINITY;
        for (Body body : simulation.getBodies()) {
            double x = canvas.getWidth() / 2 + cameraX + body.getPosition().getX() * distanceScale * zoomX;
            double y = canvas.getHeight() / 2 + cameraY + body.getPosition().getY() * distanceScale * zoomY;
            double distance = Math.hypot(canvasX - x, canvasY - y);
            double hitRadius = Math.max(7, drawRadius(body, distanceScale) * zoomX);
            if (distance <= hitRadius && distance <= closestDistance) {
                closestDistance = distance;
                closest = body;
=======
    Body findPlanetAt(double canvasX, double canvasY) {
        return findPlanetAt(simulation.getBodies(), new Point2D(canvasX, canvasY),
                new Point2D(cameraX, cameraY), zoomX, zoomY);
    }

    static Body findPlanetAt(List<Body> bodies, Point2D click, Point2D origin, double zoomX, double zoomY) {
        Body closest = null;
        double closestDistance = Double.POSITIVE_INFINITY;
        for (Body body : bodies) {
            if (body.getDescription() == null) {
                continue;
            }

            Point2D center = scaledPosition(body);
            double dx = click.getX() - (origin.getX() + center.getX() * zoomX);
            double dy = click.getY() - (origin.getY() + center.getY() * zoomY);
            double radius = drawRadius(body);
            double radiusX = Math.max(radius * zoomX, MIN_CLICK_RADIUS);
            double radiusY = Math.max(radius * zoomY, MIN_CLICK_RADIUS);
            double distance = Math.hypot(dx, dy);
            if (Math.hypot(dx / radiusX, dy / radiusY) <= 1 && distance <= closestDistance) {
                closest = body;
                closestDistance = distance;
>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
            }
        }
        return closest;
    }

<<<<<<< HEAD
    public void focusOn(Body body) {
        if (selectedBody == null) {
            overviewX = cameraX;
            overviewY = cameraY;
            overviewZoomX = zoomX;
            overviewZoomY = zoomY;
        }
        selectedBody = body;
        zoomX = 3;
        zoomY = 3;
    }

    private void updateCamera(double distanceScale) {
        if (selectedBody != null) {
            cameraX = -selectedBody.getPosition().getX() * distanceScale * zoomX;
            cameraY = -selectedBody.getPosition().getY() * distanceScale * zoomY;
        }
    }

    public void returnToOverview() {
        if (selectedBody != null) {
            selectedBody = null;
            cameraX = overviewX;
            cameraY = overviewY;
            zoomX = overviewZoomX;
            zoomY = overviewZoomY;
        }
    }

    private void regenerateOrbits() {
        orbitPaths = PlanetOrbits.predict(simulation);
        orbitExtentX = 0;
        orbitExtentY = 0;
        for (List<Point3D> path : orbitPaths.values()) {
            for (Point3D point : path) {
                orbitExtentX = Math.max(orbitExtentX, Math.abs(point.getX()));
                orbitExtentY = Math.max(orbitExtentY, Math.abs(point.getY()));
            }
        }
    }

    private double distanceScale() {
        if (selectedBody != null) {
            Body sun = simulation.getBodies().get(0);
            double radius = selectedBody.getPosition().distance(sun.getPosition());
            // Show enough of the orbit to see its curve, even for the outer planets.
            double focusedScale = Math.min(canvas.getWidth(), canvas.getHeight()) / (3 * Math.max(1, radius));
            return Math.min(DISTANCE_SCALE, focusedScale);
        }
        if (orbitExtentX == 0 || orbitExtentY == 0) {
            return DISTANCE_SCALE;
        }
        double fitX = canvas.getWidth() * 0.45 / orbitExtentX;
        double fitY = canvas.getHeight() * 0.45 / orbitExtentY;
        return Math.min(DISTANCE_SCALE, Math.min(fitX, fitY));
    }

    private void drawOrbitPaths(double distanceScale) {
        if (orbitPaths.isEmpty()) {
            return;
        }
        Point3D sun = simulation.getBodies().get(0).getPosition();
        double scaleX = distanceScale * zoomX;
        double scaleY = distanceScale * zoomY;
        double sunX = canvas.getWidth() / 2 + cameraX + sun.getX() * scaleX;
        double sunY = canvas.getHeight() / 2 + cameraY + sun.getY() * scaleY;
        gc.setLineWidth(ORBIT_LINE_WIDTH);
        gc.setStroke(Color.LIGHTGRAY);
        for (List<Point3D> path : orbitPaths.values()) {
            Point3D first = path.get(0);
            gc.beginPath();
            gc.moveTo(sunX + first.getX() * scaleX, sunY + first.getY() * scaleY);
            for (int i = 1; i < path.size(); i++) {
                Point3D point = path.get(i);
                gc.lineTo(sunX + point.getX() * scaleX, sunY + point.getY() * scaleY);
            }
            gc.stroke();
        }
    }

    public void reset(Simulation simulation) {
        this.simulation = simulation;
        regenerateOrbits();
        selectedBody = null;
        cameraX = 0;
        cameraY = 0;
        zoomX = 1;
        zoomY = 1;
=======
     private double screenOriginX() {
        return canvas.getWidth() / 2 + cameraX;
    }

    private double screenOriginY() {
        return canvas.getHeight() / 2 + cameraY;
    }

    private static Point2D scaledPosition(Body body) {
        return new Point2D(body.getPosition().getX() * DISTANCE_SCALE, body.getPosition().getY() * DISTANCE_SCALE);
    }

    private static double drawRadius(Body body) {
        return Math.min(Math.max(body.getRadius() * PLANET_SCALE_FACTOR, 0.5), 5);
    }

    public void showFullSystem() {
        double minX = 0;
        double maxX = 0;
        double minY = 0;
        double maxY = 0;
        for (Body body : simulation.getBodies()) {
            Point2D point = scaledPosition(body);
            minX = Math.min(minX, point.getX());
            maxX = Math.max(maxX, point.getX());
            minY = Math.min(minY, point.getY());
            maxY = Math.max(maxY, point.getY());
        }

        // Leave room on the left for the facts panel and around the body labels.
        double widthScale = (canvas.getWidth() - 420) / Math.max(maxX - minX, 1);
        double heightScale = (canvas.getHeight() - 120) / Math.max(maxY - minY, 1);
        zoomX = Math.min(widthScale, heightScale);
        zoomY = zoomX;

        cameraX = getCanvasWidth() / 2;
        cameraY = getCanvasHeight() / 2;
    }

    public void setSelectedBody(Body selectedBody) {
        this.selectedBody = selectedBody;
>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
    }

    public void setCameraX(double cameraX) {
        this.cameraX = cameraX;
    }

    public void setCameraY(double cameraY) {
        this.cameraY = cameraY;
    }

    public double getCameraX() {
        return cameraX;
    }

    public double getCameraY() {
        return cameraY;
    }

    public void setZoomX(double zoomX) {
        this.zoomX = Math.max(0.05, Math.min(20, zoomX));
    }

    public void setZoomY(double zoomY) {
        this.zoomY = Math.max(0.05, Math.min(20, zoomY));
    }

    public double getZoomX() {
        return zoomX;
    }

    public double getZoomY() {
        return zoomY;
    }

    public Canvas getCanvas() {
        return canvas;
    }
    
    public double getCanvasWidth() {
        return canvas.getWidth();
    }

    public double getCanvasHeight() {
        return canvas.getHeight();
    }

    public void moveCameraBy(double x, double y) {
        setCameraX(cameraX + x);
        setCameraY(cameraY + y);
    }
    
    
}
