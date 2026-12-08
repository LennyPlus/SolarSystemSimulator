/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.solarsystemsimulator;

import java.util.List;
import java.util.Map;
import javafx.geometry.Point2D;
import javafx.geometry.Point3D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;

/**
 *
 * @author 2551365
 */
public class SimulationView {
    private Canvas canvas;
    private GraphicsContext gc;
    private Simulation simulation;
    private static final double DISTANCE_SCALE = 100; // Maximum pixels per AU before zooming.
    private static final double ORBIT_LINE_WIDTH = 0.75;
    private static final double PLANET_SCALE_FACTOR = 100000;
    private static final double MIN_CLICK_RADIUS = 6;
    private static final double CLICK_TOLERANCE = 12; // Pixels around small moving bodies.
    private final Image starBackground = new Image(
            getClass().getResource("starfield.png").toExternalForm());

    // Used for camera translation and zooming
    private double cameraX = 0;
    private double cameraY = 0;
    private double zoomX = 1;
    private double zoomY = 1;

    private Body selectedBody; // The body followed by the camera.
    private Body highlightedBody;
    private double focusOffsetX;
    private double focusOffsetY;
    private double overviewX;
    private double overviewY;
    private double overviewZoomX;
    private double overviewZoomY;
    //    private Map<Body, List<Point3D>> orbitPaths;
    private double orbitExtentX;
    private double orbitExtentY;


    public SimulationView(Canvas canvas, Simulation simulation) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.simulation = simulation;
        highlightedBody = null;
    }

    /**
     * Renders a frame of the simulation
     */
    public void render() {
        double distanceScale = distanceScale();
        updateCamera(distanceScale);
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());


        // Draw the bodies in world coordinates.
        gc.save();
        // Center the canvas and scales everything
        gc.translate(canvas.getWidth() / 2 + cameraX, canvas.getHeight() / 2 + cameraY);
        gc.scale(zoomX, zoomY);

        drawOrbitPaths(distanceScale);
        for (Body body : simulation.getBodies()) {

            double x = body.getPosition().getX() * distanceScale;
            double y = body.getPosition().getY() * distanceScale;

            double radius = Math.max(drawRadius(body, distanceScale), 2 / Math.min(zoomX, zoomY));

            gc.setFill(body.getColor());
            gc.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        }

        // Restores the saved transform
        gc.restore();

        // Draw the name of each body as well as the selection circle if any body is selected
        for (Body body : simulation.getBodies()) {
            double x = canvas.getWidth() / 2 + cameraX + body.getPosition().getX() * distanceScale * zoomX;
            double y = canvas.getHeight() / 2 + cameraY + body.getPosition().getY() * distanceScale * zoomY;
            double radius = drawRadius(body, distanceScale);
            if (body == highlightedBody) {
                double rx = Math.max(radius * zoomX, MIN_CLICK_RADIUS) + 4;
                double ry = Math.max(radius * zoomY, MIN_CLICK_RADIUS) + 4;
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(2);
                gc.strokeOval(x - rx, y - ry, 2 * rx, 2 * ry);
            }
            gc.setFill(Color.WHITE);
            gc.fillText(body.getName(), x + Math.max(6, radius * zoomX + 2), y - 8);
        }
    }

    private double drawRadius(Body body, double distanceScale) {
        double radius = drawRadius(body);
        return Math.max(0.5, radius * (selectedBody == null ? Math.sqrt(distanceScale / DISTANCE_SCALE) : 1));
    }

    public Body findBody(double canvasX, double canvasY) {
        double scale = distanceScale();
        Point2D origin = new Point2D(canvas.getWidth() / 2 + cameraX, canvas.getHeight() / 2 + cameraY);
        return findBodyAt(simulation.getBodies(), new Point2D(canvasX, canvasY), origin, zoomX, zoomY,
                scale, selectedBody == null, false);
    }

    static Body findPlanetAt(List<Body> bodies, Point2D click, Point2D origin, double zoomX, double zoomY) {
        return findBodyAt(bodies, click, origin, zoomX, zoomY, DISTANCE_SCALE, false, true);
    }

    private static Body findBodyAt(List<Body> bodies, Point2D click, Point2D origin,
            double zoomX, double zoomY, double scale, boolean overview, boolean planetsOnly) {
        Body closest = null;
        double closestDistance = Double.POSITIVE_INFINITY;
        for (Body body : bodies) {
            if (planetsOnly && (body.getDescription() == null || body.getName().equals("Sun"))) {
                continue;
            }

            Point3D center = body.getPosition();
            double dx = click.getX() - (origin.getX() + center.getX() * scale * zoomX);
            double dy = click.getY() - (origin.getY() + center.getY() * scale * zoomY);
            double radius = drawRadius(body);
            if (overview) {
                radius = Math.max(0.5, radius * Math.sqrt(scale / DISTANCE_SCALE));
            }
            double radiusX = Math.max(radius * zoomX, CLICK_TOLERANCE);
            double radiusY = Math.max(radius * zoomY, CLICK_TOLERANCE);
            double distance = Math.hypot(dx, dy);
            if (Math.hypot(dx / radiusX, dy / radiusY) <= 1 && distance <= closestDistance) {
                closest = body;
                closestDistance = distance;
            }
        }
        return closest;
    }

    private static double drawRadius(Body body) {
        return Math.min(Math.max(body.getRadius() * PLANET_SCALE_FACTOR, 0.5), 5);
    }

    public void setSelectedBody(Body body) {
        if (selectedBody != null) {
            // Stop following without moving or zooming the visible view.
            double previousScale = distanceScale();
            updateCamera(previousScale);
            selectedBody = null;
            double overviewScale = distanceScale();
            zoomX = zoomX * previousScale / overviewScale;
            zoomY = zoomY * previousScale / overviewScale;
        }
        highlightedBody = body;
    }

    public boolean isFocused() {
        return selectedBody != null;
    }

    public void focusOn(Body body) {
        boolean wasFocused = selectedBody != null;
        double previousScale = distanceScale();
        if (!wasFocused) {
            overviewX = cameraX;
            overviewY = cameraY;
            overviewZoomX = zoomX;
            overviewZoomY = zoomY;
        }
        selectedBody = body;
        highlightedBody = body;
        focusOffsetX = 0;
        focusOffsetY = 0;
        if (wasFocused) {
            // Different planets use different distance scales. Keep the visible zoom.
            double newScale = distanceScale();
            zoomX = zoomX * previousScale / newScale;
            zoomY = zoomY * previousScale / newScale;
        } else {
            zoomX = 3;
            zoomY = 3;
        }
    }

    private void updateCamera(double distanceScale) {
        if (selectedBody != null) {
            cameraX = focusOffsetX - selectedBody.getPosition().getX() * distanceScale * zoomX;
            cameraY = focusOffsetY - selectedBody.getPosition().getY() * distanceScale * zoomY;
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

    private double distanceScale() {
        if (selectedBody != null) {
            Body sun = simulation.getBodies().get(0);
            double radius = selectedBody.getPosition().distance(sun.getPosition());
            // Show enough of the orbit to see its curve, even for the outer planets.
            double focusedScale = Math.min(canvas.getWidth(), canvas.getHeight()) / (3 * Math.max(1, radius));
            return Math.min(DISTANCE_SCALE, focusedScale);
        }
        return overviewDistanceScale();
    }

    private double overviewDistanceScale() {
        if (orbitExtentX == 0 || orbitExtentY == 0) {
            return DISTANCE_SCALE;
        }
        double fitX = canvas.getWidth() * 0.45 / orbitExtentX;
        double fitY = canvas.getHeight() * 0.45 / orbitExtentY;
        return Math.min(DISTANCE_SCALE, Math.min(fitX, fitY));
    }

    /**
     * Draws the orbits of each body
     * @param distanceScale The rendering scale of the distance
     */
    private void drawOrbitPaths(double distanceScale) {
        gc.setLineWidth(ORBIT_LINE_WIDTH);

        for (Body body: simulation.getBodies()) {
            gc.setStroke(body.getColor());
            List<Point3D> path = body.getPath();
            if (!path.isEmpty()) {
                gc.beginPath();
                gc.moveTo(path.get(0).getX() * distanceScale, path.get(0).getY() * distanceScale);
                for (int i = 1; i < path.size(); i++) {
                    Point3D point = path.get(i);
                    gc.lineTo(point.getX() * distanceScale, point.getY() * distanceScale);
                }
                gc.stroke();
            }
        }
    }

    public void reset(Simulation simulation) {
        this.simulation = simulation;
        highlightedBody = null;
        selectedBody = null;
        cameraX = 0;
        cameraY = 0;
        zoomX = 1;
        zoomY = 1;
    }

    void showFullSystem() {
        returnToOverview();
        cameraX = 0;
        cameraY = 0;
        zoomX = 1;
        zoomY = 1;
    }

    void zoomAt(double x, double y, double factor) {
        double oldZoomX = zoomX;
        double oldZoomY = zoomY;
        setZoomX(zoomX * factor);
        setZoomY(zoomY * factor);
        if (selectedBody != null) {
            focusOffsetX = x + (focusOffsetX - x) * zoomX / oldZoomX;
            focusOffsetY = y + (focusOffsetY - y) * zoomY / oldZoomY;
        } else {
            cameraX = x + (cameraX - x) * zoomX / oldZoomX;
            cameraY = y + (cameraY - y) * zoomY / oldZoomY;
        }
    }

    void restoreCamera(SimulationSave saved) {
        // Version 1 files store the screen origin and zoom relative to 100 pixels per AU.
        cameraX = saved.getCameraX() - canvas.getWidth() / 2;
        cameraY = saved.getCameraY() - canvas.getHeight() / 2;
        zoomX = saved.getZoomX() * DISTANCE_SCALE / distanceScale();
        zoomY = saved.getZoomY() * DISTANCE_SCALE / distanceScale();
    }

    void restoreFocusView(SimulationSave.FocusView focus) {
        focusOffsetX = focus.offsetX();
        focusOffsetY = focus.offsetY();
        zoomX = focus.zoomX();
        zoomY = focus.zoomY();
    }

    SimulationSave snapshot(double timestep, long duration, int selection) {
        double scale = overviewDistanceScale() / DISTANCE_SCALE;
        double x = selectedBody == null ? cameraX : overviewX;
        double y = selectedBody == null ? cameraY : overviewY;
        double xZoom = selectedBody == null ? zoomX : overviewZoomX;
        double yZoom = selectedBody == null ? zoomY : overviewZoomY;
        SimulationSave.FocusView focus = selectedBody == null ? null
                : new SimulationSave.FocusView(focusOffsetX, focusOffsetY, zoomX, zoomY);
        return new SimulationSave(timestep, duration, simulation.getElapsedDays(),
                canvas.getWidth() / 2 + x, canvas.getHeight() / 2 + y,
                scale * xZoom, scale * yZoom, selection, simulation.getBodies(), focus);
    }

    private void setZoomX(double zoomX) {
        this.zoomX = Math.max(0.05, Math.min(Math.max(20, this.zoomX), zoomX));
    }

    private void setZoomY(double zoomY) {
        this.zoomY = Math.max(0.05, Math.min(Math.max(20, this.zoomY), zoomY));
    }

    public void moveCameraBy(double x, double y) {
        if (selectedBody == null) {
            cameraX += x;
            cameraY += y;
        } else {
            focusOffsetX += x;
            focusOffsetY += y;
        }
    }


}
