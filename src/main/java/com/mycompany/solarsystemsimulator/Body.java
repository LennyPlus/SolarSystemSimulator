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
 *
 * @author arin.kbr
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
    private List<Point3D> path = new ArrayList<>();
    private int MAX_PATH_POINTS = 100;

    public Body(String name, double mass, double radius, Color color, Point3D position, Point3D velocity) {
        this(name, mass, radius, color, position, velocity, null);
    }

    public Body(String name, double mass, double radius, Color color, Point3D position, Point3D velocity,
            String description) {
        this.name = name;
        this.mass = mass;
        this.radius = radius;
        this.color = color;
        this.position = position;
        this.velocity = velocity;
        this.description = description;
    }

    public Body(String name, double mass, double radius, String description) {
        this.name = name;
        this.mass = mass;
        this.radius = radius;
        this.description = description;
    }

    public int findMaxPathPoints() {
        return (int) Math.round(position.magnitude() * 100 * 2 * Math.PI) + 100;
    }

    public float findMaxPathLength() {
        return Math.round(position.magnitude() * 100 * 2 * Math.PI) + 100;
    }

    /**
     * Adds another point to the path ArrayList
     * Removes the last points if the size of the list gets bigger than MAX_PATH_POINTS
     * @param point
     */
    public void addPathPoint(Point3D point) {
        if (path.size() + 1 > MAX_PATH_POINTS) {
            path.remove(0);
        }
        path.add(point);
    }

    public double getPathLength() {
        double length = 0;
        if (!path.isEmpty()) {
            Point3D prevPoint = path.get(0);
            for (int i = 1; i < path.size(); i++) {
                Point3D point = path.get(i);
                length += point.subtract(prevPoint).magnitude();
                prevPoint = point;
            }
        }
        return length;

    }

    public void setPosition(Point3D position) {
        this.position = position;
    }

    public void setVelocity(Point3D velocity) {
        this.velocity = velocity;
    }

    public void setAcceleration(Point3D acceleration) {
        this.acceleration = acceleration;
    }

    public String getName() {
        return name;
    }

    public double getMass() {
        return mass;
    }

    public double getRadius() {
        return radius;
    }

    public Color getColor() {
        return color;
    }
    
    public String getDescription() {
        return description;
    }

    public Point3D getPosition() {
        return position;
    }

    public Point3D getVelocity() {
        return velocity;
    }

    public Point3D getAcceleration() {
        return acceleration;
    }

    public List<Point3D> getPath() {
        return path;
    }
}
