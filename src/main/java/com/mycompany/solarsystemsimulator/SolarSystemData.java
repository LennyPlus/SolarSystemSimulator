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

    // Sources: https://science.nasa.gov/mercury/facts/
    // https://science.nasa.gov/mission/messenger/
    // Look closer: https://science.nasa.gov/mercury/facts/
    public static final Body MERCURY = new Body("Mercury", 1.65055E-7, kmToAU(2439.4), Color.GRAY,
            new Point3D(3.524147667938602E-01, 6.621305725661851E-03, -3.178105286088669E-02),
            new Point3D(-5.962592463435759E-03, 2.938667583568012E-02, 2.948470215803164E-03),
            """
            The smallest planet and the closest to the Sun. It takes just 88 Earth days to \
            complete an orbit.

            Key facts
            Mercury's rocky surface is covered in impact craters, including the enormous \
            Caloris basin. Its thin exosphere cannot trap much heat. Sunlit ground grows very \
            hot, yet ice survives inside some polar craters whose floors never see sunlight. \
            One sunrise-to-sunrise cycle lasts about 176 Earth days, nearly twice the length \
            of its year.

            History and exploration
            Mercury is visible without a telescope and was known in ancient times. In 1974, \
            Mariner 10 became the first spacecraft to fly past it and sent back close-up \
            images of its craters. In 2011, MESSENGER became the first spacecraft to orbit \
            Mercury. Its measurements helped map the surface, examine the planet's magnetic \
            field, and confirm water ice near the poles.

            Look closer
            Mercury is only a little wider than Earth's Moon, yet it is almost as dense as \
            Earth. A metallic core makes up about 85 percent of Mercury's radius. As the \
            planet lost heat, its interior contracted and its crust buckled, leaving long \
            cliffs called scarps. That means Mercury's surface records two very different \
            processes: objects striking the planet from outside and the crust being squeezed \
            from within.
            """.stripTrailing());

    // Sources: https://science.nasa.gov/venus/venus-facts/
    // https://science.nasa.gov/deep-space-exploration/
    // Look closer: https://www.jpl.nasa.gov/news/nasas-magellan-data-reveals-volcanic-activity-on-venus/
    public static final Body VENUS = new Body("Venus", 0.0000024337, kmToAU(6051.8), Color.BEIGE,
            new Point3D(5.811505289676687E-01, 4.304661260502406E-01, -2.761630281953054E-02),
            new Point3D(-1.210067509638803E-02, 1.616688578979737E-02, 9.203640128548601E-04),
            """
            The second planet from the Sun. Its thick atmosphere traps heat, making it the \
            hottest planet.

            Key facts
            Venus is nearly Earth's size. Its atmosphere is mostly carbon dioxide, and thick \
            clouds contain sulfuric acid droplets. The surface is hot enough to melt lead. \
            Venus takes about 243 Earth days to turn once and about 225 Earth days to orbit \
            the Sun. It spins in the opposite direction from most planets.

            History and exploration
            People have observed bright Venus since ancient times. In 1962, Mariner 2 flew \
            past Venus and took measurements of its heat. The Soviet Venera 7 probe reached \
            the surface in 1970 and sent back data. In the early 1990s, Magellan used radar to \
            map the landscape beneath the clouds, revealing extensive plains and volcanic \
            features.

            Look closer
            Venus's clouds make visible-light photos of the ground difficult, but radar can \
            map the surface through them. Researchers who revisited Magellan's old radar \
            images found a vent near the volcano Maat Mons that changed shape and grew between \
            two observations in 1991. Comparing the images with models made an eruption a \
            strong explanation. This was an example of a new discovery made decades after a \
            spacecraft collected the original data.
            """.stripTrailing());

    // Sources: https://science.nasa.gov/earth/facts/
    // https://science.nasa.gov/mission/landsat/
    // Look closer: https://science.nasa.gov/moon/formation/
    public static final Body EARTH = new Body("Earth", 0.0000029861, kmToAU(6371), Color.BLUE,
            new Point3D(8.217896106478431E-01, 5.586924462436930E-01, -4.184891455262764E-05),
            new Point3D(-9.945752095816504E-03, 1.415903687034667E-02, -7.952403014471578E-07),
            """
            Our home planet, the third planet from the Sun. Liquid water covers most of its \
            surface.

            Key facts
            The global ocean covers about 71 percent of Earth's surface. Its atmosphere is \
            mostly nitrogen and oxygen. Earth's tilt gives each hemisphere a summer and winter \
            as it orbits the Sun. Moving plates reshape the surface, while the magnetic field \
            produced inside Earth helps protect the atmosphere from charged particles from the \
            Sun.

            History and exploration
            Earth formed about 4.5 billion years ago from material orbiting the young Sun. The \
            oldest part of that history is recorded in rocks and minerals. In 1972, the first \
            Landsat satellite began a long record of Earth's land from orbit. Comparing images \
            over decades lets scientists track changes such as shrinking glaciers, shifting \
            shorelines, and changes in forests.

            Look closer
            A leading explanation for the Moon is that a large object hit the early Earth and \
            put hot debris into orbit. Some of that material eventually formed the Moon. \
            Samples brought back by Apollo have helped scientists test this idea: the lunar \
            rocks have important chemical similarities to rocks on Earth. The exact details of \
            the collision and the mixing of the materials are still being studied.
            """.stripTrailing());

    // Sources: https://science.nasa.gov/mars/facts/
    // https://science.nasa.gov/planetary-science/programs/mars-exploration/mission-timeline/how-we-land-on-mars/
    // Look closer: https://science.nasa.gov/mission/mars-2020-perseverance/ingenuity-mars-helicopter/
    public static final Body MARS = new Body("Mars", 3.20855E-7, kmToAU(3389.5), Color.ROSYBROWN,
            new Point3D(-2.352021638316075E-01, 1.571997544521290E+00, 3.871045960235844E-02),
            new Point3D(-1.330964221868380E-02, -8.823242552545569E-04, 3.078603636747692E-04),
            """
            The fourth planet from the Sun. Iron oxide gives its surface a reddish colour.

            Key facts
            A Martian year lasts about 687 Earth days, while a Martian day is only a little \
            longer than ours. Mars has a thin, mostly carbon dioxide atmosphere, two small \
            moons called Phobos and Deimos, and Olympus Mons, the largest volcano in the solar \
            system. Dry channels and ancient lake beds show that water once flowed across \
            parts of the landscape.

            History and exploration
            Mars was known to observers long before telescopes. In 1965, Mariner 4 sent back \
            the first close-up photographs of Mars. NASA's Viking landers reached the surface \
            in 1976. In 2021, Perseverance landed in Jezero Crater, where it examined rocks \
            from a region that once held a lake and began collecting samples for possible \
            future study.

            Look closer
            Mars's atmosphere is so thin that a helicopter's blades must move quickly to push \
            enough air downward. Ingenuity had light construction and long, fast-spinning \
            rotor blades. It lifted off on April 19, 2021, making the first powered, \
            controlled flight on another planet. It later photographed the landscape from \
            above, giving the Perseverance team a way to scout terrain before driving into it.
            """.stripTrailing());

    public static final Body PHOBOS = new Body("Phobos", kgToSolarMass(1.08e-4 * 10e20), kmToAU(11.8), Color.RED,
            new Point3D(-2.352497124868836E-01,  1.572031352013056E+00,  3.873511100810365E-02),
            new Point3D(-1.244085796555552E-03, -2.700838876453697E-04,  3.826773167326010E-04));

    // Sources: https://science.nasa.gov/jupiter/jupiter-facts/
    // https://science.nasa.gov/jupiter/exploration/
    // Look closer: https://science.nasa.gov/jupiter/jupiter-moons/io/facts/
    public static final Body JUPITER = new Body("Jupiter", 0.0009490625, kmToAU(69886), Color.ORANGE,
            new Point3D(-3.643858817382849E+00, 3.869622673542852E+00, 6.545204133720292E-02),
            new Point3D(-5.586032451617269E-03, -4.825359970632274E-03, 1.450368585991290E-04),
            """
            The largest planet in the solar system. Its Great Red Spot is a giant storm.

            Key facts
            Jupiter is a gas giant made mostly of hydrogen and helium. A spin takes about 10 \
            hours, even though an orbit takes almost 12 Earth years. Its light and dark cloud \
            bands flow in different directions. Two of its large moons show very different \
            conditions: Io has active volcanoes, while Europa has an icy crust and strong \
            evidence of a salty ocean underneath.

            History and exploration
            Jupiter has been visible since ancient times. In 1610, Galileo observed four moons \
            now called Io, Europa, Ganymede, and Callisto. Those observations showed that some \
            objects orbit worlds other than Earth. The Galileo spacecraft reached Jupiter in \
            1995 and released a probe into its atmosphere. Juno entered orbit in 2016 to study \
            Jupiter's interior, atmosphere, and magnetic field.

            Look closer
            Io orbits close to Jupiter, but repeated gravitational pulls from Europa and \
            Ganymede keep its orbit slightly stretched. As Io moves nearer to and farther from \
            Jupiter, the strength of the pull changes. The moon flexes, and this repeated \
            bending turns some of its orbital energy into heat inside the rock. This tidal \
            heating is strong enough to sustain hundreds of volcanoes on a world only a little \
            larger than Earth's Moon.
            """.stripTrailing());

    public static final Body IO = new Body("Io", muToSolarMass(5959.9155), kmToAU(1821.49), Color.ORANGERED,
            new Point3D(-3.646687511472106E+00,  3.869732361749287E+00,  6.541546729947231E-02),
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

    // Sources: https://science.nasa.gov/saturn/facts/
    // https://science.nasa.gov/saturn/exploration/
    // Look closer: https://science.nasa.gov/saturn/facts/
    public static final Body SATURN = new Body("Saturn", 0.0002858, kmToAU(58232), Color.BISQUE,
            new Point3D(9.221381096669472E+00, 1.914046918740637E+00, -4.004026015314515E-01),
            new Point3D(-1.443758160331379E-03, 5.448117880473655E-03, -3.737486435801490E-05),
            """
            The sixth planet from the Sun. Its bright rings are made mostly of chunks of ice.

            Key facts
            Saturn is a hydrogen-and-helium gas giant that takes about 29 Earth years to go \
            around the Sun. Its rings consist of countless icy particles moving in separate \
            orbits. Titan has a thick atmosphere and surface lakes of liquid methane and \
            ethane. Enceladus sends plumes of water vapour and ice grains into space from a \
            subsurface ocean.

            History and exploration
            Galileo saw Saturn's unusual shape in 1610 but could not resolve the rings. In the \
            1650s, Christiaan Huygens identified Titan and explained the ring shape. Giovanni \
            Cassini identified a major gap in the rings in 1675. The Cassini spacecraft \
            entered orbit in 2004 and studied the system until 2017. In 2005, its Huygens \
            probe descended through Titan's atmosphere and landed.

            Look closer
            Saturn's north pole is surrounded by a six-sided pattern in the clouds. The \
            hexagon is a jet stream, a band of fast-moving air, with a large storm at its \
            centre. Because Saturn has no solid surface for the cloud pattern to trace, the \
            shape comes from how the atmosphere flows. Voyager images showed the pattern, and \
            Cassini later watched it closely across Saturn's changing seasons.
            """.stripTrailing());

    // Sources: https://science.nasa.gov/uranus/facts/
    // https://science.nasa.gov/uranus/exploration/
    // Look closer: https://science.nasa.gov/uranus/facts/
    public static final Body URANUS = new Body("Uranus", 0.00004366, kmToAU(25362), Color.CYAN,
            new Point3D(8.835333962643675E+00, 1.731205155817433E+01, -5.026430549691411E-02),
            new Point3D(-3.538037196545882E-03, 1.602096142851125E-03, 5.189560992457683E-05),
            """
            An ice giant that rotates on its side. Methane in its atmosphere helps give it a \
            blue-green colour.

            Key facts
            Uranus takes about 84 Earth years to orbit the Sun. Its axis is tilted by about 98 \
            degrees, so the poles take turns facing the Sun for unusually long seasons. The \
            planet has faint, dark rings and large moons including Titania, Oberon, and \
            Miranda. Its unusual magnetic field is tilted relative to its rotation axis.

            History and exploration
            William Herschel spotted Uranus in 1781 while examining the sky with a telescope. \
            It was the first planet discovered using a telescope. Astronomers detected its \
            rings in 1977 when the rings briefly blocked light from a distant star. In 1986, \
            Voyager 2 flew past Uranus and sent back detailed photos and measurements of the \
            rings, moons, and magnetic field.

            Look closer
            Earth's poles tip toward and away from the Sun a little each year. Uranus is \
            tilted so far that, near a solstice, one pole points almost directly at the Sun \
            while the other faces away. During its 84-year trip around the Sun, each pole \
            spends about 42 Earth years on the sunlit side and about 42 on the dark side. That \
            extreme change in lighting is very different from the seasons we experience on \
            Earth.
            """.stripTrailing());

    // Sources: https://science.nasa.gov/neptune/neptune-facts/
    // https://science.nasa.gov/mission/voyager/fact-sheet/
    // Look closer: https://science.nasa.gov/neptune/neptune-facts/
    public static final Body NEPTUNE = new Body("Neptune", 0.00005150, kmToAU(24622), Color.AQUA,
            new Point3D(2.983282788330961E+01, 1.465245680617243E+00, -7.176643755423113E-01),
            new Point3D(-1.803391324406298E-04, 3.150842160711341E-03, -6.096940839377589E-05),
            """
            The farthest planet from the Sun. This ice giant has the fastest winds in the \
            solar system.

            Key facts
            Neptune takes about 165 Earth years to orbit the Sun and roughly 16 hours to spin \
            once. Although very little sunlight reaches it, storms race around its atmosphere. \
            It also has faint rings. Its largest moon, Triton, orbits in the opposite \
            direction to Neptune's spin, suggesting that the moon was captured rather than \
            forming beside the planet.

            History and exploration
            Unexpected changes in Uranus's orbit led Urbain Le Verrier and John Couch Adams to \
            independently predict another planet. Johann Gottfried Galle used Le Verrier's \
            prediction to identify Neptune in 1846. William Lassell discovered Triton soon \
            after. In 1989, Voyager 2 flew past Neptune, photographed the Great Dark Spot, and \
            found geyser-like plumes on Triton.

            Look closer
            Voyager 2 photographed a giant dark storm in 1989. Later Hubble observations found \
            that this storm had disappeared and other dark storms could form in different \
            places. Neptune's rings also have an unusual pattern: some of the material \
            gathered into brighter arcs rather than spreading evenly around the planet. \
            Astronomers study whether the gravity of nearby moons helps keep the arcs in \
            place.
            """.stripTrailing());


    /**
     * Builds independent copies of the starting bodies so one run cannot alter the starting data for
     * another.
     *
     * @return the Sun followed by the planets from Mercury through Neptune
     */
    static List<Body> newSimulationBodies() {
        return List.of(SUN, MERCURY, VENUS, EARTH, MARS, JUPITER, SATURN, URANUS, NEPTUNE).stream()
                .map(body -> new Body(body.getName(), body.getMass(), body.getRadius(), body.getColor(),
                        body.getPosition(), body.getVelocity(), body.getDescription()))
                .toList();
    }

    /**
     * Converts the standard gravitational parameter of a planet to its mass
     * @param mu the standard gravitational parameter in cubic kilometers per second squared
     * @return the equivalent mass in solar masses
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
     *
     * @param km the distance in kilometers
     * @return the equivalent distance in astronomical units
     */
    public static double kmToAU(double km) {
        return km * 6.684587E-9;
    }
}
