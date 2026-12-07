package com.mycompany.solarsystemsimulator;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import javafx.geometry.Point3D;

/** Stores and reads a simulation using a plain text file. */
public class SimulationSave {
    private double timestep;
    private long length;
    private double elapsedDays;
    private double cameraX;
    private double cameraY;
    private double zoomX;
    private double zoomY;
    private int selectedPlanet;
    private List<Body> bodies;

    record FocusView(double offsetX, double offsetY, double zoomX, double zoomY) {}

    private FocusView focusView;

    public SimulationSave(double timestep, long length, double elapsedDays,
            double cameraX, double cameraY, double zoomX, double zoomY,
            int selectedPlanet, List<Body> bodies) {
        this(timestep, length, elapsedDays, cameraX, cameraY, zoomX, zoomY, selectedPlanet, bodies, null);
    }

    SimulationSave(double timestep, long length, double elapsedDays,
            double cameraX, double cameraY, double zoomX, double zoomY,
            int selectedPlanet, List<Body> bodies, FocusView focusView) {
        this.focusView = focusView;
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
            writer.write(focusView == null ? "SolarSystemSimulator 1\n" : "SolarSystemSimulator 2\n");
            writer.write(timestep + "," + length + "," + elapsedDays + ","
                    + cameraX + "," + cameraY + "," + zoomX + "," + zoomY
                    + "," + selectedPlanet + "\n");
            if (focusView != null) {
                writer.write(focusView.offsetX() + "," + focusView.offsetY() + ","
                        + focusView.zoomX() + "," + focusView.zoomY() + "\n");
            }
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

    public static SimulationSave load(File file) throws IOException {
        // Read into fresh bodies so an invalid file cannot change a running simulation.
        List<Body> bodies = SolarSystemData.newSimulationBodies();
        try (Scanner input = new Scanner(file)) {
            String header = input.nextLine();
            boolean hasFocusView = header.equals("SolarSystemSimulator 2");
            if (!hasFocusView && !header.equals("SolarSystemSimulator 1")) {
                throw new IOException("This is not a supported simulation save file.");
            }
            String[] values = input.nextLine().split(",");
            FocusView focusView = null;
            if (hasFocusView) {
                String[] focus = input.nextLine().split(",");
                if (focus.length != 4) {
                    throw new IOException("The saved close-up view is incomplete.");
                }
                focusView = new FocusView(Double.parseDouble(focus[0]), Double.parseDouble(focus[1]),
                        Double.parseDouble(focus[2]), Double.parseDouble(focus[3]));
            }
            if (values.length != 8 || Integer.parseInt(input.nextLine()) != bodies.size()) {
                throw new IOException("The saved simulation settings or body count are invalid.");
            }
            SimulationSave saved = new SimulationSave(
                    Double.parseDouble(values[0]), Long.parseLong(values[1]),
                    Double.parseDouble(values[2]), Double.parseDouble(values[3]),
                    Double.parseDouble(values[4]), Double.parseDouble(values[5]),
                    Double.parseDouble(values[6]), Integer.parseInt(values[7]), bodies, focusView);
            for (Body body : bodies) {
                if (!input.nextLine().equals(body.getName())) {
                    throw new IOException("The saved body names do not match this simulation.");
                }
                String[] motion = input.nextLine().split(",");
                if (motion.length != 6) {
                    throw new IOException("A saved body is missing its position or velocity.");
                }
                body.setPosition(new Point3D(Double.parseDouble(motion[0]),
                        Double.parseDouble(motion[1]), Double.parseDouble(motion[2])));
                body.setVelocity(new Point3D(Double.parseDouble(motion[3]),
                        Double.parseDouble(motion[4]), Double.parseDouble(motion[5])));
            }
            if (input.hasNext()) {
                throw new IOException("The save file contains unexpected extra data.");
            }
            saved.checkValues();
            return saved;
        } catch (RuntimeException exception) {
            throw new IOException("The save file is incomplete or contains invalid numbers.", exception);
        }
    }

    private void checkValues() throws IOException {
        if (!Double.isFinite(timestep) || timestep < 0.1 || timestep > 2
                || length < 0
                || !Double.isFinite(elapsedDays) || elapsedDays < 0 || (length > 0 && elapsedDays > length)
                || !Double.isFinite(cameraX) || !Double.isFinite(cameraY)
                || !Double.isFinite(zoomX) || !Double.isFinite(zoomY) || zoomX <= 0 || zoomY <= 0
                || selectedPlanet < -1 || selectedPlanet >= bodies.size()) {
            throw new IOException("The saved simulation contains invalid settings.");
        }
        if (focusView != null && (selectedPlanet < 0
                || !Double.isFinite(focusView.offsetX()) || !Double.isFinite(focusView.offsetY())
                || !Double.isFinite(focusView.zoomX()) || !Double.isFinite(focusView.zoomY())
                || focusView.zoomX() <= 0 || focusView.zoomY() <= 0)) {
            throw new IOException("The saved close-up view contains invalid settings.");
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

    public double getTimestep() { return timestep; }
    public long getLength() { return length; }
    public double getElapsedDays() { return elapsedDays; }
    public double getCameraX() { return cameraX; }
    public double getCameraY() { return cameraY; }
    public double getZoomX() { return zoomX; }
    public double getZoomY() { return zoomY; }
    public int getSelectedPlanet() { return selectedPlanet; }
    FocusView getFocusView() { return focusView; }
    public List<Body> getBodies() { return bodies; }
}
