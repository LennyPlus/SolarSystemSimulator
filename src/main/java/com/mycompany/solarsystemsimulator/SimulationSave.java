package com.mycompany.solarsystemsimulator;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import javafx.geometry.Point3D;

/** Saves the current simulation to a plain text file. */
public class SimulationSave {
    private double timestep;
    private int length;
    private double elapsedDays;
    private double cameraX;
    private double cameraY;
    private double zoomX;
    private double zoomY;
    private int selectedPlanet;
    private List<Body> bodies;

    public SimulationSave(double timestep, int length, double elapsedDays,
            double cameraX, double cameraY, double zoomX, double zoomY,
            int selectedPlanet, List<Body> bodies) {
        this.timestep = timestep;
        this.length = length;
        this.elapsedDays = elapsedDays;
        this.cameraX = cameraX;
        this.cameraY = cameraY;
        this.zoomX = zoomX;
        this.zoomY = zoomY;
        this.selectedPlanet = selectedPlanet;
        this.bodies = bodies;
    }

    public void save(File file) throws IOException {
        checkValues();
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("SolarSystemSimulator 1\n");
            writer.write(timestep + "," + length + "," + elapsedDays + ","
                    + cameraX + "," + cameraY + "," + zoomX + "," + zoomY
                    + "," + selectedPlanet + "\n");
            writer.write(bodies.size() + "\n");
            for (Body body : bodies) {
                Point3D position = body.getPosition();
                Point3D velocity = body.getVelocity();
                writer.write(body.getName() + "\n");
                writer.write(position.getX() + "," + position.getY() + "," + position.getZ()
                        + "," + velocity.getX() + "," + velocity.getY() + "," + velocity.getZ() + "\n");
            }
        }
    }

    private void checkValues() throws IOException {
        if (!Double.isFinite(timestep) || timestep < 0.1 || timestep > 2
                || length < 30 || length > 3650
                || !Double.isFinite(elapsedDays) || elapsedDays < 0 || elapsedDays > length
                || !Double.isFinite(cameraX) || !Double.isFinite(cameraY)
                || !Double.isFinite(zoomX) || !Double.isFinite(zoomY) || zoomX <= 0 || zoomY <= 0
                || selectedPlanet < -1 || selectedPlanet >= bodies.size() - 1) {
            throw new IOException("The saved simulation contains invalid settings.");
        }
        for (Body body : bodies) {
            Point3D p = body.getPosition();
            Point3D v = body.getVelocity();
            if (!Double.isFinite(p.getX()) || !Double.isFinite(p.getY()) || !Double.isFinite(p.getZ())
                    || !Double.isFinite(v.getX()) || !Double.isFinite(v.getY()) || !Double.isFinite(v.getZ())) {
                throw new IOException("A saved body contains an invalid position or velocity.");
            }
        }
    }

}
