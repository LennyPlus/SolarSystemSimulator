package com.mycompany.solarsystemsimulator;

import java.util.List;
import javafx.geometry.Point3D;
import javafx.scene.paint.Color;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

public class SolarSystemDataTest {
    /**
     * Verifies that all eight planets are in order and each has a summary, facts, history, and notes.
     */
    @Test
    public void allEightPlanetsHaveCompleteProfiles() {
        List<Body> bodies = SolarSystemData.newSimulationBodies();
        List<Body> planets = bodies.subList(1, bodies.size());

        assertEquals(List.of("Mercury", "Venus", "Earth", "Mars", "Jupiter", "Saturn", "Uranus", "Neptune"),
                planets.stream().map(Body::getName).toList());
        for (Body planet : planets) {
            String description = planet.getDescription();
            assertNotNull(planet.getName() + " needs a description", description);
            String[] sections = description.split("\n\nKey facts\n|\n\nHistory and exploration\n|\n\nLook closer\n", -1);
            assertEquals(planet.getName() + " needs a summary, facts, history, and notes", 4, sections.length);
            for (String section : sections) {
                assertFalse(planet.getName() + " has an empty profile section", section.isBlank());
            }
        }
    }

    /** Checks that Jupiter starts in a bound orbit in the planet-only setup. */
    @Test
    public void jupiterStartsBelowSolarEscapeSpeed() {
        List<Body> bodies = SolarSystemData.newSimulationBodies();
        Body sun = bodies.get(0);
        Body jupiter = bodies.get(5);
        double distance = jupiter.getPosition().distance(sun.getPosition());
        double speed = jupiter.getVelocity().distance(sun.getVelocity());
        double escapeSpeed = Math.sqrt(2 * Simulation.getG() * (sun.getMass() + jupiter.getMass()) / distance);
        assertTrue("Jupiter should start in a bound orbit", speed < escapeSpeed);
    }

    /** Checks that tiny movements are skipped and a long trail keeps recent points within its size limit. */
    @Test
    public void trailsSkipTinyMovementsAndLimitStoredPoints() {
        Point3D startingPosition = new Point3D(20, 0, 0);
        Body body = new Body("Trail test", 1, 1, Color.WHITE, startingPosition, Point3D.ZERO);
        body.addPathPoint(startingPosition);
        body.addPathPoint(startingPosition.add(0.001, 0, 0));
        assertEquals(List.of(startingPosition), body.getPath());

        Point3D latest = startingPosition;
        double spacing = body.findMaxPathLength() / Body.MAX_TRAIL_POINTS * 1.0001;
        for (int i = 0; i < 4000; i++) {
            latest = latest.add(spacing, 0, 0);
            body.addPathPoint(latest);
        }
        List<Point3D> trail = body.getPath();
        assertEquals(Body.MAX_TRAIL_POINTS, trail.size());
        assertEquals(latest, trail.get(trail.size() - 1));
        double trailLength = 0;
        for (int i = 1; i < trail.size(); i++) {
            trailLength += trail.get(i - 1).distance(trail.get(i));
        }
        assertTrue(trailLength <= body.findMaxPathLength());
        assertEquals(latest.distance(trail.get(0)), trailLength, 1e-8);
    }

    /**
     * Verifies that changing bodies in one run leaves the next run's starting positions and
     * velocities intact.
     */
    @Test
    public void newRunRestoresStartingPositionsAndVelocities() {
        List<Body> reference = SolarSystemData.newSimulationBodies();
        List<Body> firstRun = SolarSystemData.newSimulationBodies();
        new Simulation(1, firstRun).update();
        assertNotEquals(reference.get(3).getPosition(), firstRun.get(3).getPosition());
        assertNotEquals(reference.get(3).getVelocity(), firstRun.get(3).getVelocity());

        List<Body> nextRun = SolarSystemData.newSimulationBodies();
        for (int index = 0; index < reference.size(); index++) {
            Body initial = reference.get(index);
            Body restarted = nextRun.get(index);
            assertNotSame(firstRun.get(index), restarted);
            assertEquals(initial.getName(), restarted.getName());
            assertEquals(initial.getPosition(), restarted.getPosition());
            assertEquals(initial.getVelocity(), restarted.getVelocity());
        }
    }
}
