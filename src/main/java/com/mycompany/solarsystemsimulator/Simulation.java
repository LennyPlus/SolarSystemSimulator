/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.solarsystemsimulator;

import java.util.List;
import javafx.geometry.Point3D;

/**
 * Handles the physics of the n-body simulation and used to calculate the total mechanical energy
 */
public class Simulation {
    private double timestep; // In days
    private List<Body> bodies;
    private double elapsedDays;
    // Converted from the G value on wikipedia
    private static final double G = 2.9591220828559E-4;

    /**
     * Creates a new simulation starting at day zero.
     *
     * @param timestep the number of days per update
     * @param bodies the bodies to advance during the simulation
     */
    public Simulation(double timestep, List<Body> bodies) {
        this(timestep, bodies, 0);
    }

    /**
     * Creates a simulation starting at the supplied elapsed time.
     *
     * @param timestep the number of days per update
     * @param bodies the bodies and their current motion state
     * @param elapsedDays the number of simulation days already elapsed
     */
    Simulation(double timestep, List<Body> bodies, double elapsedDays) {
        this.timestep = timestep;
        this.bodies = bodies;
        this.elapsedDays = elapsedDays;
    }
    /**
     * Sets the time interval used by the next physics update.
     *
     * @param timestep the new interval in days
     */
    public void setTimestep(double timestep) {
        this.timestep = timestep;
    }

    
    /**
     * Records current positions, calculates each pair's gravitational effect, and advances body
     * motion and elapsed time by one timestep.
     */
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

    /**
     * Gets the amount of simulated time that has passed.
     *
     * @return the elapsed time in days
     */
    public double getElapsedDays() {
        return elapsedDays;
    }

    /**
     * Adds the kinetic energy of every body based on its mass and speed.
     *
     * @return the total kinetic energy in solar masses times astronomical units squared per day
     *     squared
     */
    public double getKineticEnergy() {
        double energy = 0;
        for (Body body : bodies) {
            Point3D velocity = body.getVelocity();
            energy += 0.5 * body.getMass() * velocity.dotProduct(velocity);
        }
        return energy;
    }

    /**
     * Adds the gravitational potential energy of every distinct pair of bodies.
     *
     * @return the total potential energy in solar masses times astronomical units squared per day
     *     squared
     */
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

    /**
     * Adds the kinetic and gravitational potential energy of the system.
     *
     * @return the total mechanical energy in solar masses times astronomical units squared per day
     *     squared
     */
    public double getTotalEnergy() {
        return getKineticEnergy() + getPotentialEnergy();
    }

    /**
     * Calculates the gravitational force exerted by the second body on the first body.
     *
     * @param body1 the body receiving the force
     * @param body2 the body exerting the force
     * @return the force vector pointing from the first body toward the second
     */
    public Point3D gravitationalForce(Body body1, Body body2) {
        Point3D distance = body2.getPosition().subtract(body1.getPosition());
        return distance.normalize().multiply(G * (body1.getMass() * body2.getMass()) / Math.pow(distance.magnitude(), 2));
    }

    /**
     * Gets the interval currently used by physics updates.
     *
     * @return the number of days per update
     */
    public double getTimestep() {
        return timestep;
    }

    /**
     * Gets the bodies used by the simulation.
     *
     * @return the live list of simulated bodies
     */
    public List<Body> getBodies() {
        return bodies;
    }

    /**
     * Gets the gravitational constant in the simulation's units.
     *
     * @return the constant in astronomical units cubed per solar mass per day squared
     */
    public static double getG() {
        return G;
    }
    
}
