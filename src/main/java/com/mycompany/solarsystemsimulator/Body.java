/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.solarsystemsimulator;

import javafx.geometry.Point3D;
import javafx.scene.effect.Light;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * Used to store data for a celestial body
 */
public class Body {
    private String name;
    private double mass; // Solar masses for simulated bodies.
    private double radius; // Astronomical units for simulated bodies.
    private Color color;
    private String description;
    
    // Motion vectors
    private Point3D position;
    private Point3D velocity;
    private Point3D acceleration;

    // Used to draw the orbits of each body
    static final int MAX_TRAIL_POINTS = 480;
    private final List<Point3D> path = new ArrayList<>();
    private double MAX_PATH_LENGTH = 100;
    private double currentPathLength = 0;

    /**
     * Creates a simulated body with rendering and motion data and no description.
     *
     * @param name the display name
     * @param mass the mass in solar masses
     * @param radius the radius in astronomical units
     * @param color the drawing color
     * @param position the initial position in astronomical units
     * @param velocity the initial velocity in astronomical units per day
     */
    public Body(String name, double mass, double radius, Color color, Point3D position, Point3D velocity) {
        this(name, mass, radius, color, position, velocity, null);
        MAX_PATH_LENGTH = findMaxPathLength();
    }

    /**
     * Creates a simulated body with rendering, motion, and description data.
     *
     * @param name the display name
     * @param mass the mass in solar masses
     * @param radius the radius in astronomical units
     * @param color the drawing color
     * @param position the initial position in astronomical units
     * @param velocity the initial velocity in astronomical units per day
     * @param description the text shown in the planet details, or {@code null}
     */
    public Body(String name, double mass, double radius, Color color, Point3D position, Point3D velocity,
            String description) {
        this.name = name;
        this.mass = mass;
        this.radius = radius;
        this.color = color;
        this.position = position;
        this.velocity = velocity;
        this.description = description;
        MAX_PATH_LENGTH = findMaxPathLength();
    }

    /**
     * Initializes a body's descriptive data and attempts to calculate its maximum path length.
     *
     * @param name the display name
     * @param mass the mass in solar masses
     * @param radius the radius in astronomical units
     * @param description the text shown in the planet details
     * @throws NullPointerException because no position is set before the path length calculation
     */
    public Body(String name, double mass, double radius, String description) {
        this.name = name;
        this.mass = mass;
        this.radius = radius;
        this.description = description;
        MAX_PATH_LENGTH = findMaxPathLength();
    }

    /**
     * Estimates the path length limit using a circle with the body's distance from the origin as its
     * radius, plus one astronomical unit.
     *
     * @return the estimated path length limit in astronomical units
     */
    public double findMaxPathLength() {
        return position.magnitude() * 1 * 2 * Math.PI + 1;
    }

    /**
     * Records a position once the body has moved far enough to add a visible trail segment.
     * Limits both the distance represented and the number of stored points.
     *
     * @param point the next position along the trail in astronomical units
     */
    public void addPathPoint(Point3D point) {
        double addedLength = path.isEmpty() ? 0 : point.subtract(path.get(path.size() - 1)).magnitude();
        if (!path.isEmpty() && addedLength < MAX_PATH_LENGTH / MAX_TRAIL_POINTS) {
            return;
        }

        while (path.size() >= 2
                && (path.size() >= MAX_TRAIL_POINTS || currentPathLength + addedLength > MAX_PATH_LENGTH)) {
            double removedLength = path.get(1).subtract(path.get(0)).magnitude();

            path.remove(0);
            currentPathLength -= removedLength;
        }

        path.add(point);
        currentPathLength += addedLength;
    }

    /**
     * Gets the accumulated length of the stored trail segments.
     *
     * @return the trail length in astronomical units
     */
    public double getCurrentPathLength() {
        return currentPathLength;
    }

    /**
     * Copies the current position and velocity into an independent body with a fresh trail.
     *
     * @return a body suitable for starting or restoring a separate run
     */
    Body copyForRun() {
        return new Body(name, mass, radius, color, position, velocity, description);
    }

    /**
     * Updates the body's position vector.
     *
     * @param position the new position in astronomical units
     */
    public void setPosition(Point3D position) {
        this.position = position;
    }

    /**
     * Updates the body's velocity vector.
     *
     * @param velocity the new velocity in astronomical units per day
     */
    public void setVelocity(Point3D velocity) {
        this.velocity = velocity;
    }

    /**
     * Updates the body's acceleration vector.
     *
     * @param acceleration the new acceleration in astronomical units per day squared
     */
    public void setAcceleration(Point3D acceleration) {
        this.acceleration = acceleration;
    }

    /**
     * Gets the name shown on the canvas and in the picker.
     *
     * @return the body's display name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the mass used in the gravity calculation.
     *
     * @return the mass in solar masses
     */
    public double getMass() {
        return mass;
    }

    /**
     * Gets the body's physical radius.
     *
     * @return the radius in astronomical units
     */
    public double getRadius() {
        return radius;
    }

    /**
     * Gets the color used to draw the body and its trail.
     *
     * @return the body's drawing color
     */
    public Color getColor() {
        return color;
    }
    
    /**
     * Gets the text displayed in the information panel.
     *
     * @return the description, or {@code null} if none was assigned
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets the body's current position in the simulation.
     *
     * @return the position vector in astronomical units
     */
    public Point3D getPosition() {
        return position;
    }

    /**
     * Gets the body's current velocity in the simulation.
     *
     * @return the velocity vector in astronomical units per day
     */
    public Point3D getVelocity() {
        return velocity;
    }

    /**
     * Gets the acceleration calculated for the body.
     *
     * @return the acceleration vector in astronomical units per day squared
     */
    public Point3D getAcceleration() {
        return acceleration;
    }

    /**
     * Gets the stored positions used to draw the body's trail.
     *
     * @return the live list of positions in order from oldest to newest
     */
    public List<Point3D> getPath() {
        return path;
    }
}
