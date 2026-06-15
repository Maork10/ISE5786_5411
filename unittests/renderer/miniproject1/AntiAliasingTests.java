package renderer.miniproject1;

import geometries.impl.Sphere;
import geometries.impl.Triangle;
import lighting.AmbientLight;
import lighting.DirectionalLight;
import org.junit.jupiter.api.Test;
import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;
import renderer.Camera;
import renderer.RayTracerType;
import scene.Scene;

/**
 * Test class demonstrating the Anti-Aliasing feature.
 */
public class AntiAliasingTests {

    /**
     * Helper method to build a high-contrast scene that clearly shows aliasing (jagged edges).
     * We use a Sphere and a Triangle to show both curved and straight diagonal edges.
     */
    private Scene createScene() {
        Scene scene = new Scene("Anti-Aliasing Test Scene")
                .setBackground(new Color(10, 10, 15))
                .setAmbientLight(new AmbientLight(new Color(255, 255, 255), 0.05));

        scene.geometries.add(
                new Sphere(new Point(20, 0, -100), 30)
                        .setEmission(new Color(200, 0, 0))
                        .setMaterial(new Material().setKD(0.5).setKS(0.5).setShininess(30)),

                new Triangle(new Point(-60, -60, -80), new Point(60, -60, -80), new Point(0, 60, -80))
                        .setEmission(new Color(0, 0, 200))
                        .setMaterial(new Material().setKD(0.5).setKS(0.5).setShininess(30))
        );

        scene.lights.add(
                new DirectionalLight(new Color(400, 300, 300), new Vector(1, -1, -1))
        );

        return scene;
    }

    /**
     * Test rendering a scene WITHOUT Anti-Aliasing.
     * Expect to see jagged "staircase" edges along the sphere and triangle.
     */
    @Test
    public void testWithoutAntiAliasing() {
        Scene scene = createScene();

        Camera.Builder cameraBuilder = Camera.getBuilder()
                .setLocation(new Point(0, 0, 100))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(100)
                .setVpSize(150, 150)
                .setResolution(400, 400)
                // not calling the AA setter
                .setRayTracer(scene, RayTracerType.SIMPLE);

        cameraBuilder.build().renderImage().writeToImage("anti_aliasing_OFF");
    }

    /**
     * Test rendering the same scene WITH Anti-Aliasing.
     * Expect to see smooth, blended edges.
     */
    @Test
    public void testWithAntiAliasing() {
        Scene scene = createScene();

        Camera.Builder cameraBuilder = Camera.getBuilder()
                .setLocation(new Point(0, 0, 100))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(100)
                .setVpSize(150, 150)
                .setResolution(400, 400)
                .setMultithreading(-2) // -2 means "Use all my computer cores automatically!"
                .setDebugPrint(0.1)    // Print progress every 0.1 seconds
                // CALLING AA SETTERS
                .setAntiAliasingFactor(17)
                .setUseJitter(true)
                .setRayTracer(scene, RayTracerType.SIMPLE);

        cameraBuilder.build().renderImage().writeToImage("anti_aliasing_ON");
    }
}