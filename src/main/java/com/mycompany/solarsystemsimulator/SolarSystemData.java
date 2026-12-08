package com.mycompany.solarsystemsimulator;

import java.util.List;
import javafx.geometry.Point3D;
import javafx.scene.paint.Color;

public class SolarSystemData {
    // Masses are in solar masses. Distances are in AU. Time is in days
    // THe data is generated relative to the Sun on 2026-10-28
    // Data obtained from the NASA Horizons api: https://ssd.jpl.nasa.gov/horizons/app.html#/
    // Masses are taken from wikipedia and converted to solar masses


    public static final Body SUN = new Body("Sun", 1, kmToAU(695500), Color.YELLOW, Point3D.ZERO, Point3D.ZERO,
            "The star at the centre of our solar system.");

    public static final Body MERCURY = new Body("Mercury", 1.65055E-7, kmToAU(2439.4), Color.GRAY,
            new Point3D(3.524147667938602E-01, 6.621305725661851E-03, -3.178105286088669E-02),
            new Point3D(-5.962592463435759E-03, 2.938667583568012E-02, 2.948470215803164E-03),
            "The smallest planet and the closest to the Sun. It takes just 88 Earth days to complete an orbit.");

    public static final Body VENUS = new Body("Venus", 0.0000024337, kmToAU(6051.8), Color.BEIGE,
            new Point3D(5.811505289676687E-01, 4.304661260502406E-01, -2.761630281953054E-02),
            new Point3D(-1.210067509638803E-02, 1.616688578979737E-02, 9.203640128548601E-04),
            "The second planet from the Sun. Its thick atmosphere traps heat, making it the hottest planet.");

    public static final Body EARTH = new Body("Earth", 0.0000029861, kmToAU(6371), Color.BLUE,
            new Point3D(8.217896106478431E-01, 5.586924462436930E-01, -4.184891455262764E-05),
            new Point3D(-9.945752095816504E-03, 1.415903687034667E-02, -7.952403014471578E-07),
            "Our home planet, the third planet from the Sun. Liquid water covers most of its surface.");

    public static final Body MARS = new Body("Mars", 3.20855E-7, kmToAU(3389.5), Color.ROSYBROWN,
            new Point3D(-2.352021638316075E-01, 1.571997544521290E+00, 3.871045960235844E-02),
            new Point3D(-1.330964221868380E-02, -8.823242552545569E-04, 3.078603636747692E-04),
            "The fourth planet from the Sun. Iron oxide gives its surface a reddish colour.");

    public static final Body PHOBOS = new Body("Phobos", kgToSolarMass(1.08e-4 * 10e20), kmToAU(11.8), Color.RED,
            new Point3D(-2.352497124868836E-01,  1.572031352013056E+00,  3.873511100810365E-02),
            new Point3D(-1.244085796555552E-03, -2.700838876453697E-04,  3.826773167326010E-04));

    public static final Body JUPITER = new Body("Jupiter", 0.0009490625, kmToAU(69886), Color.ORANGE,
            new Point3D(-3.643858817382849E+00, 3.869622673542852E+00, 6.545204133720292E-02),
            new Point3D(-5.586032451617269E-03, -4.825359970632274E-03,  1.450368585991290E-04),
            "The largest planet in the solar system. Its Great Red Spot is a giant storm.");

    public static final Body IO = new Body("Io", muToSolarMass(5959.9155), kmToAU(1821.49), Color.ORANGERED,
            new Point3D(-3.646687511472106E+00, 3.869732361749287E+00, 6.541546729947231E-02),
            new Point3D(-5.970683444076269E-03, -1.478256389313115E-02, -2.208139106697097E-04));

    public static final Body EUROPA = new Body("Europa", muToSolarMass(3202.7121), kmToAU(1560.8), Color.ORANGERED,
            new Point3D(-3.643791456662662E+00, 3.874107839454686E+00, 6.558830624529963E-02),
            new Point3D(-1.351767545320029E-02, -4.774814623653526E-03, -1.307597971999280E-05));

    public static final Body GANYMEDE = new Body("Ganymede", muToSolarMass(9887.8328), kmToAU(2631.2), Color.ORANGERED,
            new Point3D(-3.638693833404961E+00,  3.864695499055857E+00,  6.533925664857287E-02),
            new Point3D(-1.244085796555552E-03, -2.700838876453697E-04,  3.826773167326010E-04));

    public static final Body CALLISTO = new Body("Callisto", muToSolarMass(7179.2834), kmToAU(2410.3), Color.ORANGERED,
            new Point3D(-3.641890298585183E+00,  3.882014524844682E+00,  6.586666381979162E-02),
            new Point3D(-1.027150776287426E-02, -4.047319262079930E-03,  1.063591479642352E-04));

    public static final Body SATURN = new Body("Saturn", 0.0002858, kmToAU(58232), Color.BISQUE,
            new Point3D(9.221381096669472E+00, 1.914046918740637E+00, -4.004026015314515E-01),
            new Point3D(-1.443758160331379E-03, 5.448117880473655E-03, -3.737486435801490E-05),
            "The sixth planet from the Sun. Its bright rings are made mostly of chunks of ice.");

    public static final Body URANUS = new Body("Uranus", 0.00004366, kmToAU(25362), Color.CYAN,
            new Point3D(8.835333962643675E+00, 1.731205155817433E+01, -5.026430549691411E-02),
            new Point3D(-3.538037196545882E-03, 1.602096142851125E-03, 5.189560992457683E-05),
            "An ice giant that rotates on its side. Methane in its atmosphere helps give it a blue-green colour.");

    public static final Body NEPTUNE = new Body("Neptune", 0.00005150, kmToAU(24622), Color.AQUA,
            new Point3D(2.983282788330961E+01, 1.465245680617243E+00, -7.176643755423113E-01),
            new Point3D(-1.803391324406298E-04, 3.150842160711341E-03, -6.096940839377589E-05),
            "The farthest planet from the Sun. This ice giant has the fastest winds in the solar system.");

    /**
     * Returns a list of all added bodies
     * @return A list of all bodies
     */
    static List<Body> newSimulationBodies() {
//        return List.of(SUN, MERCURY, VENUS, EARTH, MARS, JUPITER, IO, CALLISTO, GANYMEDE, EUROPA, SATURN, URANUS, NEPTUNE);
        return List.of(SUN, MERCURY, VENUS, EARTH, MARS, JUPITER, SATURN, URANUS, NEPTUNE);
    }

    /**
     * Converts the standard gravitational parameter of a planet to its mass
     * @param mu The standard gravitational parameter
     * @return The body's mass
     */
    public static double muToSolarMass(double mu) {
        final double kmPerAu = 149597870.7;
        final double secondsPerDay = 86400.0;

        return mu * Math.pow(secondsPerDay, 2) / Math.pow(kmPerAu, 3);
    }

    /**
     * Converts a mass from kg to solar masses
     * @param mass The mass to be converted
     * @return Mass converted to solar masses
     */
    public static double kgToSolarMass(double mass) {
        return mass * 5.0289921396853E-31;
    }

    /**
     * Converts a distance from kilometers to astronomical units.
     * @param km the distance in kilometers
     * @return the equivalent distance in astronomical units
     */
    public static double kmToAU(double km) {
        return km * 6.684587E-9;
    }
}
