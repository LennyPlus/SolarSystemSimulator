package com.mycompany.solarsystemsimulator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Point3D;

final class PlanetOrbits {
    private static final int POINTS_PER_ORBIT = 720;

    /**
     * Prevents construction of this orbit prediction utility.
     */
    private PlanetOrbits() {
    }

    /**
     * Forecasts each planet's path for roughly one orbit using a separate copy of the simulation
     * bodies.
     *
     * @param simulation the source of the bodies and timestep
     * @return sampled positions relative to the Sun, keyed by the original bodies
     */
    static Map<Body, List<Point3D>> predict(Simulation simulation) {
        List<Body> bodies = simulation.getBodies();
        Map<Body, List<Point3D>> paths = new HashMap<>();
        if (bodies.size() < 2) {
            return paths;
        }

        List<Body> forecastBodies = new ArrayList<>();
        for (Body body : bodies) {
            forecastBodies.add(new Body(body.getName(), body.getMass(), body.getRadius(),
                    body.getColor(), body.getPosition(), body.getVelocity()));
        }
        double timestep = simulation.getTimestep();
        Simulation forecast = new Simulation(timestep, forecastBodies);
        Body sun = forecastBodies.get(0); // The starting data lists the Sun first.
        int[] orbitSteps = new int[bodies.size()];
        int[] sampleSteps = new int[bodies.size()];
        int lastStep = 0;
        for (int i = 1; i < bodies.size(); i++) {
            double period = orbitalPeriod(sun, forecastBodies.get(i));
            if (Double.isFinite(period)) {
                orbitSteps[i] = (int) Math.ceil(period / timestep);
                sampleSteps[i] = Math.max(1, orbitSteps[i] / POINTS_PER_ORBIT);
                lastStep = Math.max(lastStep, orbitSteps[i]);
                paths.put(bodies.get(i), new ArrayList<>());
            }
        }

        // Use the same gravity and time step as the live run, on independent bodies.
        for (int step = 0; step <= lastStep; step++) {
            for (int i = 1; i < bodies.size(); i++) {
                if (sampleSteps[i] > 0 && step <= orbitSteps[i]
                        && (step % sampleSteps[i] == 0 || step == orbitSteps[i])) {
                    paths.get(bodies.get(i)).add(forecastBodies.get(i).getPosition()
                            .subtract(sun.getPosition()));
                }
            }
            if (step < lastStep) {
                forecast.update();
            }
        }
        return paths;
    }

    /**
     * Estimates a planet's orbital period from its distance and velocity relative to the Sun.
     *
     * @param sun the central body used for the estimate
     * @param planet the body whose orbit is being estimated
     * @return the estimated period in days, or {@code NaN} when the estimate is invalid
     */
    private static double orbitalPeriod(Body sun, Body planet) {
        double distance = planet.getPosition().distance(sun.getPosition());
        Point3D velocity = planet.getVelocity().subtract(sun.getVelocity());
        double gravity = Simulation.getG() * (sun.getMass() + planet.getMass());
        // Estimate the sample duration from the initial orbital energy.
        double semiMajorAxis = 1 / (2 / distance - velocity.dotProduct(velocity) / gravity);
        return 2 * Math.PI * Math.sqrt(Math.pow(semiMajorAxis, 3) / gravity);
    }
}
