/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.solarsystemsimulator;

import java.util.List;
import java.util.Map;
import javafx.geometry.Point3D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 *
 * @author 2551365
 */
public class SimulationView {
    private Canvas canvas;
    private GraphicsContext gc;
    private Simulation simulation;
    private static final double DISTANCE_SCALE = 100; // Pixels per AU before zooming.
    private double planetScaleFactor = 100000;
    
    // Used for camera translation
    private double cameraX = 0;
    private double cameraY = 0;
    
    private double zoomX = 1;
    private double zoomY = 1;
    private Body selectedBody;
    private double overviewX;
    private double overviewY;
    private double overviewZoomX;
    private double overviewZoomY;
    private Map<Body, List<Point3D>> orbitPaths;
            
    
    public SimulationView(Canvas canvas, Simulation simulation) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.simulation = simulation;
        orbitPaths = PlanetOrbits.predict(simulation);
    }
    
    public void render() {
        updateCamera();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        
        
        drawOrbitPaths();

        // Saves the currnt transform
        gc.save();
        // Center the canvas and scales everything
        gc.translate(canvas.getWidth() / 2 + cameraX, canvas.getHeight() / 2 + cameraY);
        gc.scale(zoomX, zoomY);
        
        for (int i = 0; i < simulation.getBodies().size(); i++) {
            Body body = simulation.getBodies().get(i);
            
            double x = body.getPosition().getX() * DISTANCE_SCALE;
            double y = body.getPosition().getY() * DISTANCE_SCALE;
            
            double radius = drawRadius(body);

            gc.setFill(body.getColor());
            gc.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        }
        
        // Restores the saved transform
        gc.restore();
    }

    private double drawRadius(Body body) {
        return Math.min(Math.max(body.getRadius() * planetScaleFactor, 0.5), 5);
    }

    public Body findBody(double canvasX, double canvasY) {
        Body closest = null;
        double closestDistance = Double.POSITIVE_INFINITY;
        for (Body body : simulation.getBodies()) {
            double x = canvas.getWidth() / 2 + cameraX + body.getPosition().getX() * DISTANCE_SCALE * zoomX;
            double y = canvas.getHeight() / 2 + cameraY + body.getPosition().getY() * DISTANCE_SCALE * zoomY;
            double distance = Math.hypot(canvasX - x, canvasY - y);
            double hitRadius = Math.max(7, drawRadius(body) * zoomX);
            if (distance <= hitRadius && distance <= closestDistance) {
                closestDistance = distance;
                closest = body;
            }
        }
        return closest;
    }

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

    private void updateCamera() {
        if (selectedBody != null) {
            cameraX = -selectedBody.getPosition().getX() * DISTANCE_SCALE * zoomX;
            cameraY = -selectedBody.getPosition().getY() * DISTANCE_SCALE * zoomY;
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

    private void drawOrbitPaths() {
        if (orbitPaths.isEmpty()) {
            return;
        }
        Point3D sun = simulation.getBodies().get(0).getPosition();
        double scaleX = DISTANCE_SCALE * zoomX;
        double scaleY = DISTANCE_SCALE * zoomY;
        double sunX = canvas.getWidth() / 2 + cameraX + sun.getX() * scaleX;
        double sunY = canvas.getHeight() / 2 + cameraY + sun.getY() * scaleY;
        gc.setLineWidth(1);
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
        orbitPaths = PlanetOrbits.predict(simulation);
        selectedBody = null;
        cameraX = 0;
        cameraY = 0;
        zoomX = 1;
        zoomY = 1;
    }

    public void setCameraX(double cameraX) {
        this.cameraX = cameraX;
    }

    public void setCameraY(double cameraY) {
        this.cameraY = cameraY;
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
    
    
    
    public void moveCameraBy(double x, double y) {
        setCameraX(cameraX + x);
        setCameraY(cameraY + y);
    }
    
    
}
