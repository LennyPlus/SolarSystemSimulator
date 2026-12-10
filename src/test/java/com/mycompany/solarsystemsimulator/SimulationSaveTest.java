package com.mycompany.solarsystemsimulator;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import javafx.geometry.Point3D;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimulationSaveTest {
    /**
     * Confirms that reopening a save restores the same day and bodies after the first run advances.
     *
     * @throws IOException if the temporary save cannot be written or read
     */
    @Test
    public void reopeningASavedStateDoesNotContinueThePreviousRun() throws IOException {
        List<Body> bodies = SolarSystemData.newSimulationBodies();
        Body earth = bodies.get(3);
        Point3D savedPosition = earth.getPosition().add(0.1, 0, 0);
        earth.setPosition(savedPosition);
        File file = temporaryFile();
        new SimulationSave(0.5, 300, 75, 450, 300, 1, 1, 2, bodies).save(file);

        SimulationSave saved = SimulationSave.load(file);
        Simulation firstRun = saved.restoreRun();
        firstRun.update();
        assertEquals(75.5, firstRun.getElapsedDays(), 0);
        assertNotEquals(savedPosition, firstRun.getBodies().get(3).getPosition());

        Simulation reopened = saved.restoreRun();
        assertEquals(75, reopened.getElapsedDays(), 0);
        assertEquals(savedPosition, reopened.getBodies().get(3).getPosition());
        assertNotSame(firstRun.getBodies().get(3), reopened.getBodies().get(3));
        assertTrue(reopened.getBodies().get(3).getPath().isEmpty());
    }

    /**
     * Confirms that choosing a second file loads its own time, settings, and camera selection.
     *
     * @throws IOException if either temporary file cannot be written or read
     */
    @Test
    public void switchingFilesLoadsTheSecondFilesSettingsAndView() throws IOException {
        File first = temporaryFile();
        File second = temporaryFile();
        List<Body> bodies = SolarSystemData.newSimulationBodies();
        new SimulationSave(0.5, 200, 100, 450, 300, 1, 1, 2, bodies).save(first);
        var closeUp = new SimulationSave.FocusView(12, -8, 3, 3);
        new SimulationSave(0.25, 0, 630, 320, 250, 2, 2, 5, bodies, closeUp).save(second);

        SimulationSave firstSave = SimulationSave.load(first);
        SimulationSave secondSave = SimulationSave.load(second);
        assertEquals(100, firstSave.restoreRun().getElapsedDays(), 0);
        assertEquals(630, secondSave.restoreRun().getElapsedDays(), 0);
        assertEquals(0.25, secondSave.getTimestep(), 0);
        assertEquals(0, secondSave.getLength());
        assertEquals(5, secondSave.getSelectedPlanet());
        assertEquals(closeUp, secondSave.getFocusView());
    }

    /**
     * Verifies that saving writes the settings and motion of every body without changing the live
     * simulation.
     *
     * @throws IOException if the temporary file cannot be created or written
     */
    @Test
    public void savesSettingsAndEveryBodyWithoutChangingTheRun() throws IOException {
        List<Body> bodies = SolarSystemData.newSimulationBodies();
        Simulation simulation = new Simulation(0.5, bodies);
        simulation.update();
        Point3D originalPosition = bodies.get(2).getPosition();
        Point3D originalVelocity = bodies.get(2).getVelocity();
        File file = temporaryFile();
        new SimulationSave(0.5, 500, 0.5, 123.5, -10.25, 0.8, 0.8, 3, bodies).save(file);
        try (Scanner input = new Scanner(file)) {
            assertEquals("SolarSystemSimulator,3", input.nextLine());
            assertEquals("0.5,500,0.5,123.5,-10.25,0.8,0.8,3", input.nextLine());
            assertEquals(bodies.size(), Integer.parseInt(input.nextLine()));
            for (Body body : bodies) {
                String[] motion = input.nextLine().split(",");
                assertEquals(7, motion.length);
                assertEquals(body.getName(), motion[0]);
                assertEquals(body.getPosition().getX(), Double.parseDouble(motion[1]), 0);
                assertEquals(body.getPosition().getY(), Double.parseDouble(motion[2]), 0);
                assertEquals(body.getPosition().getZ(), Double.parseDouble(motion[3]), 0);
                assertEquals(body.getVelocity().getX(), Double.parseDouble(motion[4]), 0);
                assertEquals(body.getVelocity().getY(), Double.parseDouble(motion[5]), 0);
                assertEquals(body.getVelocity().getZ(), Double.parseDouble(motion[6]), 0);
            }
            assertFalse(input.hasNextLine());
        }
        assertEquals(originalPosition, bodies.get(2).getPosition());
        assertEquals(originalVelocity, bodies.get(2).getVelocity());
    }

    /**
     * Verifies that saving rejects a body with a non-finite position.
     *
     * @throws IOException the expected rejection of invalid motion
     */
    @Test(expected = IOException.class)
    public void invalidBodyMotionCannotBeSaved() throws IOException {
        List<Body> bodies = SolarSystemData.newSimulationBodies();
        bodies.get(2).setPosition(new Point3D(Double.NaN, 0, 0));
        new SimulationSave(1, 365, 0, 450, 300, 1, 1, 0, bodies).save(temporaryFile());
    }

    /**
     * Verifies that saving rejects an elapsed time greater than the configured run length.
     *
     * @throws IOException the expected rejection of invalid elapsed time
     */
    @Test(expected = IOException.class)
    public void elapsedTimeOutsideLengthCannotBeSaved() throws IOException {
        new SimulationSave(1, 30, 31, 450, 300, 1, 1, 0,
                SolarSystemData.newSimulationBodies()).save(temporaryFile());
    }

    /** Rejects files that do not use the supported CSV header.
     * @throws IOException the expected rejection of the unsupported format
     */
    @Test(expected = IOException.class)
    public void rejectsUnsupportedSaveFormat() throws IOException {
        File file = temporaryFile();
        try (java.io.FileWriter writer = new java.io.FileWriter(file)) {
            writer.write("SolarSystemSimulator 1\n");
        }
        SimulationSave.load(file);
    }

    /**
     * Creates a temporary save file that is removed when the test process exits.
     *
     * @return the temporary file used by the test
     * @throws IOException if the temporary file cannot be created
     */
    private File temporaryFile() throws IOException {
        File file = File.createTempFile("solar-save-test-", ".csv");
        file.deleteOnExit();
        return file;
    }
}
