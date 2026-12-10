/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.solarsystemsimulator;

import java.util.List;
import javafx.geometry.Point2D;
import javafx.geometry.Point3D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Draws the planets to a canvas and handles camera movement
 */
public class SimulationView {
    private Canvas canvas;
    private GraphicsContext gc;
    private Simulation simulation;
    private static final double DISTANCE_SCALE = 100; // Maximum pixels per AU before zooming.
    private static final double ORBIT_LINE_WIDTH = 0.25;
//    private static final double PLANET_SCALE_FACTOR = 100000;
    private static final double PLANET_SCALE_FACTOR = 10000;
    private static final double MIN_CLICK_RADIUS = 6;
    private static final double CLICK_TOLERANCE = 12; // Pixels around small moving bodies.
    private boolean trailsVisible = true;
    private boolean labelsVisible = true;

    // Used for camera translation and zooming
    private double cameraX = 0;
    private double cameraY = 0;
    private double zoomX = 1;
    private double zoomY = 1;

    private Body selectedBody;
    private Body highlightedBody;
    private double focusOffsetX;
    private double focusOffsetY;
    private double overviewX;
    private double overviewY;
    private double overviewZoomX;
    private double overviewZoomY;
    private double overviewRadius;


    /**
     * Connects the simulation to its canvas and fits the overview around the starting bodies.
     *
     * @param canvas the canvas to draw on
     * @param simulation the simulation whose bodies will be displayed
     */
    public SimulationView(Canvas canvas, Simulation simulation) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.simulation = simulation;
        measureOverview();
    }

    /**
     * Redraws orbit trails, bodies, names, and the selection indicator using the current
     * camera.
     */
    public void render() {
        double distanceScale = distanceScale();
        updateCamera(distanceScale);
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        // Draw the bodies in world coordinates.
        gc.save();
        // Center the canvas and scales everything
        gc.translate(canvas.getWidth() / 2 + cameraX, canvas.getHeight() / 2 + cameraY);
        gc.scale(zoomX, zoomY);

        if (trailsVisible) {
            drawOrbitPaths(distanceScale);
        }
        for (Body body : simulation.getBodies()) {

            double x = body.getPosition().getX() * distanceScale;
            double y = body.getPosition().getY() * distanceScale;

//            double radius = Math.max(drawRadius(body, distanceScale), 2 / Math.min(zoomX, zoomY));
            double radius = drawRadius(body, distanceScale);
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
            if (labelsVisible || body == highlightedBody) {
                gc.setFill(Color.WHITE);
                gc.fillText(body.getName(), x + Math.max(6, radius * zoomX + 2), y - 8);
            }
        }
    }

    /**
     * Chooses which optional details to draw on the canvas.
     *
     * @param trails whether to draw the recorded orbit trails
     * @param labels whether to draw names for bodies other than the selected body
     */
    void setDisplayOptions(boolean trails, boolean labels) {
        trailsVisible = trails;
        labelsVisible = labels;
    }

    /**
     * Scales a body's display radius for the current view, keeping a minimum radius in the overview.
     *
     * @param body the body to draw
     * @param distanceScale the current pixels per astronomical unit before zoom
     * @return the display radius before applying zoom
     */
//    private double drawRadius(Body body, double distanceScale) {
//        double radius = drawRadius(body);
//        return Math.max(0.5, radius * (selectedBody == null ? Math.sqrt(distanceScale / DISTANCE_SCALE) : 1));
//    }

    private double drawRadius(Body body, double distanceScale) {
        return drawRadius(body);
    }

    /**
     * Finds which body is under a position on the canvas at the current zoom and camera position.
     *
     * @param canvasX the horizontal canvas coordinate
     * @param canvasY the vertical canvas coordinate
     * @return the closest matching body, or {@code null} if the point misses every body
     */
    public Body findBody(double canvasX, double canvasY) {
        double scale = distanceScale();
        Point2D origin = new Point2D(canvas.getWidth() / 2 + cameraX, canvas.getHeight() / 2 + cameraY);
        return findBodyAt(simulation.getBodies(), new Point2D(canvasX, canvasY), origin, zoomX, zoomY,
                scale, selectedBody == null, false);
    }

    /**
     * Finds a planet at a test position using the standard scale and excluding the Sun.
     *
     * @param bodies the bodies available for selection
     * @param click the position to test in screen coordinates
     * @param origin the screen position of the simulation origin
     * @param zoomX the horizontal zoom factor
     * @param zoomY the vertical zoom factor
     * @return the closest matching planet, or {@code null}
     */
    static Body findPlanetAt(List<Body> bodies, Point2D click, Point2D origin, double zoomX, double zoomY) {
        return findBodyAt(bodies, click, origin, zoomX, zoomY, DISTANCE_SCALE, false, true);
    }

    /**
     * Transforms each body to screen coordinates and chooses the closest body whose clickable area
     * contains the point.
     *
     * @param bodies the candidate bodies
     * @param click the point to test in screen coordinates
     * @param origin the screen position of the simulation origin
     * @param zoomX the horizontal zoom factor
     * @param zoomY the vertical zoom factor
     * @param scale the pixels per astronomical unit before zoom
     * @param overview whether to use the overview radius scaling
     * @param planetsOnly whether to exclude the Sun and bodies without descriptions
     * @return the closest matching body, or {@code null}
     */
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

    /**
     * Calculates a base display radius from the physical radius and limits it to a readable range.
     *
     * @param body the body to size
     * @return the base display radius before applying view scale or zoom
     */
    private static double drawRadius(Body body) {
        return Math.min(Math.max(body.getRadius() * PLANET_SCALE_FACTOR, 0.5), 5);
    }

    /**
     * Highlights the given body and stops camera tracking while preserving the visible view.
     *
     * @param body the body to highlight, or {@code null} to clear the highlight
     */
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

    /**
     * Checks whether the camera is currently following a body.
     *
     * @return whether a body is being tracked
     */
    public boolean isFocused() {
        return selectedBody != null;
    }

    /**
     * Centers the camera on the chosen body at the default close-up zoom or preserves the visible
     * zoom when switching between tracked bodies.
     *
     * @param body the body to follow
     */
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

    /**
     * Repositions the camera so the focused body stays at its current screen offset as it moves.
     *
     * @param distanceScale the pixels per astronomical unit before zoom
     */
    private void updateCamera(double distanceScale) {
        if (selectedBody != null) {
            cameraX = focusOffsetX - selectedBody.getPosition().getX() * distanceScale * zoomX;
            cameraY = focusOffsetY - selectedBody.getPosition().getY() * distanceScale * zoomY;
        }
    }

    /**
     * Stops tracking the selected body and restores the remembered overview position and zoom.
     */
    public void returnToOverview() {
        if (selectedBody != null) {
            selectedBody = null;
            cameraX = overviewX;
            cameraY = overviewY;
            zoomX = overviewZoomX;
            zoomY = overviewZoomY;
        }
    }

    /**
     * Measures the starting bodies' distance from the drawing origin and leaves room for their
     * movement. The overview scale stays stable while the simulation runs.
     */
    private void measureOverview() {
        overviewRadius = 0;
        for (Body body : simulation.getBodies()) {
            Point3D position = body.getPosition();
            overviewRadius = Math.max(overviewRadius, Math.hypot(position.getX(), position.getY()) * 1.15);
        }
    }

    /**
     * Chooses a scale suitable for the focused orbit or the full-system overview.
     *
     * @return the pixels per astronomical unit before zoom
     */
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

    /**
     * Fits the measured system radius within the smaller canvas dimension.
     *
     * @return the overview pixels per astronomical unit before zoom
     */
    private double overviewDistanceScale() {
        if (overviewRadius == 0) {
            return DISTANCE_SCALE;
        }
        double fit = Math.min(canvas.getWidth(), canvas.getHeight()) * 0.45 / overviewRadius;
        return Math.min(DISTANCE_SCALE, fit);
    }

    /**
     * Draws the recorded position trail for each body in its own color.
     *
     * @param distanceScale the pixels per astronomical unit before zoom
     */
    private void drawOrbitPaths(double distanceScale) {
        gc.setLineWidth(ORBIT_LINE_WIDTH);

        for (Body body: simulation.getBodies()) {
            gc.setStroke(body.getColor());
            List<Point3D> path = body.getPath();
            if (path.size() > 0) {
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

    /**
     * Switches to a replacement simulation, measures its overview, and resets the camera.
     *
     * @param simulation the replacement simulation to display
     */
    public void reset(Simulation simulation) {
        this.simulation = simulation;
        measureOverview();
        selectedBody = null;
        highlightedBody = null;
        cameraX = 0;
        cameraY = 0;
        zoomX = 1;
        zoomY = 1;
    }

    /**
     * Returns to the overview and resets the camera to its centered, default zoom.
     */
    void showFullSystem() {
        returnToOverview();
        cameraX = 0;
        cameraY = 0;
        zoomX = 1;
        zoomY = 1;
    }

    /**
     * Changes the zoom while keeping the point under the zoom anchor stationary.
     *
     * @param x the horizontal anchor offset from the canvas center in pixels
     * @param y the vertical anchor offset from the canvas center in pixels
     * @param factor the multiplier applied to the current zoom
     */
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

    /**
     * Restores the overview camera position and converts saved zoom values to the current canvas
     * scale.
     *
     * @param saved the simulation save containing the overview camera
     */
    void restoreCamera(SimulationSave saved) {
        // Version 1 files store the screen origin and zoom relative to 100 pixels per AU.
        cameraX = saved.getCameraX() - canvas.getWidth() / 2;
        cameraY = saved.getCameraY() - canvas.getHeight() / 2;
        zoomX = saved.getZoomX() * DISTANCE_SCALE / distanceScale();
        zoomY = saved.getZoomY() * DISTANCE_SCALE / distanceScale();
    }

    /**
     * Applies the close-up offsets and zoom from a saved simulation.
     *
     * @param focus the saved camera state for the focused body
     */
    void restoreFocusView(SimulationSave.FocusView focus) {
        focusOffsetX = focus.offsetX();
        focusOffsetY = focus.offsetY();
        zoomX = focus.zoomX();
        zoomY = focus.zoomY();
    }

    /**
     * Collects the current run settings, camera state, and bodies into a save object.
     *
     * @param timestep the configured number of days per physics update
     * @param duration the total run length in days, or zero for a continuous run
     * @param selection the selected picker index, or {@code -1}
     * @return the simulation state ready to be written to a file
     */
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

    /**
     * Limits and updates horizontal zoom, allowing existing saved zoom levels above the usual
     * maximum.
     *
     * @param zoomX the requested horizontal zoom factor
     */
    private void setZoomX(double zoomX) {
        this.zoomX = Math.max(0.05, Math.min(Math.max(20, this.zoomX), zoomX));
    }

    /**
     * Limits and updates vertical zoom, allowing existing saved zoom levels above the usual maximum.
     *
     * @param zoomY the requested vertical zoom factor
     */
    private void setZoomY(double zoomY) {
        this.zoomY = Math.max(0.05, Math.min(Math.max(20, this.zoomY), zoomY));
    }

    /**
     * Pans the overview or shifts the followed body by changing its focus offset.
     *
     * @param x the horizontal movement in pixels
     * @param y the vertical movement in pixels
     */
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
