package com.mycompany.solarsystemsimulator;

import java.util.List;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;

public class SolarSystemDataTest {
    /**
     * Verifies that all eight planets are in order and each has a summary, facts, and history.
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
            String[] sections = description.split("\n\nKey facts\n|\n\nHistory and exploration\n", -1);
            assertEquals(planet.getName() + " needs a summary, facts, and history", 3, sections.length);
            for (String section : sections) {
                assertFalse(planet.getName() + " has an empty profile section", section.isBlank());
            }
        }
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
