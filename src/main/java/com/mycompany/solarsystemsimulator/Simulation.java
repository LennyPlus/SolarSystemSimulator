/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.solarsystemsimulator;

import java.util.List;
import javafx.geometry.Point3D;

/**
 *
 * @author 2551365
 */
public class Simulation {
    private double timestep; // In days
    private List<Body> bodies;
    private double elapsedDays;
    // Converted from the G value on wikipedia
    private static final double G = 2.9591220828559E-4;

    public Simulation(double timestep, List<Body> bodies) {
        this(timestep, bodies, 0);
    }

    Simulation(double timestep, List<Body> bodies, double elapsedDays) {
        this.timestep = timestep;
        this.bodies = bodies;
        this.elapsedDays = elapsedDays;
    }
    public void setTimestep(double timestep) {
        this.timestep = timestep;
    }

    
    public void update() {
        bodies.stream().forEach(body -> {
            body.setAcceleration(Point3D.ZERO);
            body.addPathPoint(body.getPosition());
        });

        for (int i = 0; i < bodies.size(); i++) {
            for (int j = i + 1; j < bodies.size(); j++) {
                Body body1 = bodies.get(i);
                Body body2 = bodies.get(j);
                
                Point3D force = gravitationalForce(body1, body2);
                body1.setAcceleration(body1.getAcceleration().add(force.multiply(1 / body1.getMass())));
                body2.setAcceleration(body2.getAcceleration().add(force.multiply(1 / body2.getMass()).multiply(-1)));
            }
        }
        
        
        for (int i = 0; i < bodies.size(); i++) {
            Body body = bodies.get(i);
            
            body.setVelocity(body.getVelocity().add(body.getAcceleration().multiply(timestep)));
            body.setPosition(body.getPosition().add(body.getVelocity().multiply(timestep)));
        }
        elapsedDays += timestep;
    }

    public double getElapsedDays() {
        return elapsedDays;
    }

    public double getKineticEnergy() {
        double energy = 0;
        for (Body body : bodies) {
            Point3D velocity = body.getVelocity();
            energy += 0.5 * body.getMass() * velocity.dotProduct(velocity);
        }
        return energy;
    }

    public double getPotentialEnergy() {
        double energy = 0;
        for (int i = 0; i < bodies.size(); i++) {
            Body first = bodies.get(i);
            // Start at i + 1 so each pair contributes only once.
            for (int j = i + 1; j < bodies.size(); j++) {
                Body second = bodies.get(j);
                double distance = first.getPosition().distance(second.getPosition());
                energy -= G * first.getMass() * second.getMass() / distance;
            }
        }
        return energy;
    }

    public double getTotalEnergy() {
        return getKineticEnergy() + getPotentialEnergy();
    }

    public Point3D gravitationalForce(Body body1, Body body2) {
        Point3D distance = body2.getPosition().subtract(body1.getPosition());
        return distance.normalize().multiply(G * (body1.getMass() * body2.getMass()) / Math.pow(distance.magnitude(), 2));
    }

    public double getTimestep() {
        return timestep;
    }

    public List<Body> getBodies() {
        return bodies;
    }

    public static double getG() {
        return G;
    }
    
}
