# Solar System Simulator

Explore the Sun and eight planets in a JavaFX simulation built for Vanier College’s **420-SF3-RE — Program Development in a Graphical Environment** course. Follow a planet, compare its live measurements, or pause to read its discovery and mission history.

## Run the project

You need **JDK 17 or later** and **Maven**. The project uses JavaFX 21 from Maven.

```bash
mvn clean javafx:run
```

In NetBeans, open this folder as a Maven project and choose **Run Project**. The JavaFX entry point is `App.java`.

## Start exploring

1. Choose **New Simulation**. The **timestep** is how many simulated days pass in one physics update. Use a slider or type a value from **0.1 to 2.0 days**.
2. Set the **simulation length** in days, or choose **Continuous** to run without a time limit. Clear a custom field to use its slider again.
3. Start the run and pick a planet. **Planet Guide** jumps past the energy chart to the selected planet’s measurements, history, and deeper science story.

**New Simulation** always opens setup with the default values and starts at day zero with a fresh view. **Load Simulation** resumes the file you choose and shows its filename in the window title.

| Control | Action |
| --- | --- |
| Click a planet, use the picker, or choose **Previous Planet** / **Next Planet** | Click a planet in the overview to select it without moving the camera. The picker and navigation buttons follow the selected planet. |
| **Focus on Planet** / **Unfocus** | Follow the selected body or stop following while keeping it highlighted. |
| Drag or use **W / A / S / D** | Pan. Use **Full System** to leave the close-up and pan the overview with the keyboard. |
| Mouse wheel or **Up / Down** | Zoom around the pointer with the wheel, or around the centre with the arrow keys. |
| **Pause** / **Resume** or **Escape** | Stop or resume physics while continuing to explore the view. |
| **Step Once** | Advance exactly one timestep while paused. |
| **0.5×**, **1×**, **2×**, **4×**, **16×** | Change how quickly physics updates are played. The timestep stays the same. |
| **View → Orbit Trails / Body Names** | Choose what appears on the canvas. |
| **Hide Sidebar** / **Show Sidebar** | Expand the canvas or bring back the guide and energy graph. |
| **Edit → Save Simulation / Load Simulation / Reset Simulation** | Save a CSV file, continue a saved CSV run, or restart with the current setup. |

### Try an experiment

Pause the simulation, select **Mercury**, and step through a few updates. Then switch to **Neptune** and compare their displayed speeds. To see how the numerical timestep affects the energy graph, try two runs with the same duration using **0.1 days** and **2.0 days**.

## Build and test

```bash
mvn clean verify
```

- `src/main/java` contains the physics, camera, controllers, and planet data.
- `src/main/resources` contains the FXML layouts, CSS, and starfield.
- `src/test/java` contains checks for the data, camera hit testing, save files, playback timing, and orbit trails.

The simulator uses astronomical units, days, and solar masses internally. The canvas adjusts the drawing scale so you can see the planets, and the on-screen model uses numerical approximations.

## Sources

Starting positions and velocities come from [NASA JPL Horizons](https://ssd.jpl.nasa.gov/horizons/). The profiles use the [NASA planet guide](https://science.nasa.gov/solar-system/planets/) and mission resources such as [MESSENGER](https://science.nasa.gov/mission/messenger/), [Magellan’s Venus observations](https://www.jpl.nasa.gov/news/nasas-magellan-data-reveals-volcanic-activity-on-venus/), [Ingenuity](https://science.nasa.gov/mission/mars-2020-perseverance/ingenuity-mars-helicopter/), and [Voyager](https://science.nasa.gov/mission/voyager/planetary-voyage/). Individual profile references are also recorded beside the planet data.

## Teamwork summary

- **Anas Issa:** Contributed the core gravity and motion calculations, initial body data, and Canvas rendering. Worked on mouse dragging and zoom, simulation menu actions, orbit trails, and integration fixes.
- **Alvee Ahsan Bhuiyan:** Contributed the main menu and navigation, simulation setup and sliders, and the how-to-use guide. Implemented saving and loading, and worked on focus/unfocus controls, body labels, the full-system button, styling, and related tests.
- **Arin Kabir:** Contributed planet facts and history, the information panel, planet selection and camera following, energy calculations and the graph, and simulation timing. Improved setup input, saved-run restoration, interface layouts, and tests.

**Shared work:** Anas, Alvee and Arin contributed to camera controls, interface styling, and save/load integration. Alvee and Arin contributed to simulation setup and automated tests.
