package renderer.miniproject2;

import geometries.impl.Polygon;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Test;
import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;
import renderer.Camera;
import renderer.RayTracerType;
import scene.Scene;

/**
 * Final showcase scene for Adaptive Super-Sampling with Anti-Aliasing.
 * Features "The Crystal City" - over 1000 geometries, multiple light types, reflections, and refractions.
 */
public class AntiAliasingShowcaseTest {

    private static final Material MAT_MIRROR = new Material().setKD(0.2).setKS(0.8).setKr(0.6).setShininess(100);
    private static final Material MAT_GLASS = new Material().setKD(0.1).setKS(0.9).setKt(0.8).setShininess(100);
    private static final Material MAT_CRYSTAL = new Material().setKD(0.6).setKS(0.4).setShininess(30);

    /**
     * Helper method: Creates a 4-sided pyramid (4 triangles) and adds it to the scene.
     */
    private void createPyramid(double x, double z, double size, double height, Color color, Scene scene) {
        Point tip = new Point(x, height, z);
        Point bl = new Point(x - size, 0, z - size); // Bottom-Left
        Point br = new Point(x + size, 0, z - size); // Bottom-Right
        Point fl = new Point(x - size, 0, z + size); // Front-Left
        Point fr = new Point(x + size, 0, z + size); // Front-Right

        // Add 4 triangles that form the pyramid
        scene.geometries.add(
                new Triangle(bl, br, tip).setEmission(color).setMaterial(MAT_CRYSTAL), // Back face
                new Triangle(fl, fr, tip).setEmission(color).setMaterial(MAT_CRYSTAL), // Front face
                new Triangle(bl, fl, tip).setEmission(color).setMaterial(MAT_CRYSTAL), // Left face
                new Triangle(br, fr, tip).setEmission(color).setMaterial(MAT_CRYSTAL)  // Right face
        );
    }

    /**
     * Builds the massive showcase scene.
     */
    private Scene buildShowcaseScene() {
        Scene scene = new Scene("Crystal City Showcase")
                .setBackground(new Color(5, 5, 10)) // Dark sky
                .setAmbientLight(new AmbientLight(new Color(255, 255, 255), 0.05));

        // 1. Massive mirror floor (Polygon)
        scene.geometries.add(new Polygon(
                new Point(-1000, 0, -1000),
                new Point(1000, 0, -1000),
                new Point(1000, 0, 1000),
                new Point(-1000, 0, 1000)
        ).setEmission(new Color(10, 10, 20)).setMaterial(MAT_MIRROR));

        // 2. Build crystal city: grid of 15x15 pyramids = 225 pyramids = 900 triangles!
        Color color1 = new Color(0, 100, 150);
        Color color2 = new Color(150, 0, 100);

        for (int i = -7; i <= 7; i++) {
            for (int j = -7; j <= 7; j++) {
                double x = i * 40;
                double z = j * 40 - 200; // Offset away from camera
                double height = 20 + Math.random() * 40; // Random height between 20 and 60

                // Checkerboard color pattern
                Color c = ((i + j) % 2 == 0) ? color1 : color2;
                createPyramid(x, z, 15, height, c, scene);
            }
        }

        // 3. Add 50 floating glass spheres (Spheres + transparency) = total over 950 geometries
        for (int i = 0; i < 50; i++) {
            double x = (Math.random() - 0.5) * 400;
            double z = (Math.random() - 0.5) * 400 - 200;
            double y = 40 + Math.random() * 60; // Floating in the air
            double radius = 5 + Math.random() * 10;

            scene.geometries.add(new Sphere(new Point(x, y, z), radius)
                    .setEmission(new Color(10, 10, 10))
                    .setMaterial(MAT_GLASS));
        }

        // 4. Three different types of light sources
        // A. Directional Light (general weak light)
        scene.lights.add(new DirectionalLight(new Color(50, 50, 70), new Vector(1, -1, -1)));

        // B. Point Light (strong blue light in city center near floor)
        scene.lights.add(new PointLight(new Color(0, 200, 255), new Point(0, 10, -200))
                .setKl(0.001).setKq(0.0001));

        // C. Spot Light (red spotlight from high above)
        scene.lights.add(new SpotLight(new Color(255, 50, 50), new Point(0, 300, 100), new Vector(0, -1, -1))
                .setKl(0.0001).setKq(0.00001));

        return scene;
    }

    /**
     * Helper function to create the camera for measurements.
     * MP1 improvement (Anti-Aliasing) is enabled here at high resolution (9x9)!
     */
    private Camera.Builder getBaseCameraBuilder(Scene scene) {
        return Camera.getBuilder()
                .setLocation(new Point(0, 150, 300)) // Camera looking from above and diagonally (perfect for seeing aliasing without AA)
                .setDirection(new Vector(0, -0.4, -1), new Vector(0, 1, -0.4))
                .setVpDistance(250)
                .setVpSize(200, 200)
                .setResolution(800, 800) // Sharp image
                // Enable MP1 improvement (Anti-Aliasing) at cinema quality.
                // Resolution 9 means 81 rays per pixel in normal mode!
                .setAntiAliasingFactor(9)
                .setRayTracer(scene, RayTracerType.SIMPLE);
    }

    // ==============================================================================
    // 4 Measurement Tests for MP2
    // ==============================================================================

    @Test
    public void testCrystalCity_NoMT_NoASS() {
        Scene scene = buildShowcaseScene();
        Camera.Builder cameraBuilder = getBaseCameraBuilder(scene)
                .setMultithreading(0) // Multithreading disabled
                .setAdaptive(false, 3); // Acceleration disabled

        long startTime = System.currentTimeMillis();
        cameraBuilder.build().renderImage().writeToImage("1_crystal_city_NoMT_NoASS");
        System.out.println("Time for No MT, No ASS: " + (System.currentTimeMillis() - startTime) / 1000.0 + " seconds");
    }

    @Test
    public void testCrystalCity_WithMT_NoASS() {
        Scene scene = buildShowcaseScene();
        Camera.Builder cameraBuilder = getBaseCameraBuilder(scene)
                .setMultithreading(-2) // Multithreading enabled
                .setAdaptive(false, 3) // Acceleration disabled
                .setDebugPrint(1.0);

        long startTime = System.currentTimeMillis();
        cameraBuilder.build().renderImage().writeToImage("2_crystal_city_WithMT_NoASS");
        System.out.println("Time for With MT, No ASS: " + (System.currentTimeMillis() - startTime) / 1000.0 + " seconds");
    }

    @Test
    public void testCrystalCity_NoMT_WithASS() {
        Scene scene = buildShowcaseScene();
        Camera.Builder cameraBuilder = getBaseCameraBuilder(scene)
                .setMultithreading(0) // Multithreading disabled
                .setAdaptive(true, 3);
        // Acceleration enabled (will save thousands of ray computations on smooth floor)


        long startTime = System.currentTimeMillis();
        cameraBuilder.build().renderImage().writeToImage("3_crystal_city_NoMT_WithASS");
        System.out.println("Time for No MT, With ASS: " + (System.currentTimeMillis() - startTime) / 1000.0 + " seconds");
    }

    @Test
    public void testCrystalCity_WithMT_WithASS() {
        Scene scene = buildShowcaseScene();
        Camera.Builder cameraBuilder = getBaseCameraBuilder(scene)
                .setMultithreading(-2) // Multithreading enabled
                .setAdaptive(true, 3)  // Acceleration enabled
                .setDebugPrint(1.0);

        long startTime = System.currentTimeMillis();
        cameraBuilder.build().renderImage().writeToImage("4_crystal_city_WithMT_WithASS");
        System.out.println("Time for With MT, With ASS: " + (System.currentTimeMillis() - startTime) / 1000.0 + " seconds");
    }
}