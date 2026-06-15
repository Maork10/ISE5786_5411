package renderer.miniproject1;

import geometries.impl.Sphere;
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
 * Test class demonstrating the Depth of Field (DoF) feature.
 * Fulfills the requirement of at least 10 geometries and 3 light sources.
 */
public class DepthOfFieldTests {

    /**
     * Helper method to build a scene with a long diagonal line of 10 spheres.
     */
    private Scene createScene() {
        Scene scene = new Scene("Depth of Field Test Scene - 10 Objects")
                .setBackground(new Color(15, 15, 20)) // Dark dramatic background
                .setAmbientLight(new AmbientLight(new Color(255, 255, 255), 0.05));

        Material mat = new Material().setKD(0.5).setKS(0.5).setShininess(50);

        // 10 objects - spheres arranged diagonally far into the screen
        scene.geometries.add(
                // 4 spheres before the focal plane (close to camera - will receive front blur)
                new Sphere(new Point(50, -50, 400), 15).setEmission(new Color(255, 0, 0)).setMaterial(mat),
                new Sphere(new Point(40, -40, 300), 15).setEmission(new Color(255, 60, 0)).setMaterial(mat),
                new Sphere(new Point(30, -30, 200), 15).setEmission(new Color(255, 120, 0)).setMaterial(mat),
                new Sphere(new Point(20, -20, 100), 15).setEmission(new Color(255, 180, 0)).setMaterial(mat),

                // Sphere 5: the central sphere sitting exactly on the focal plane (Z=0). Will be perfectly sharp!
                new Sphere(new Point(0, 0, 0), 20).setEmission(new Color(0, 255, 0)).setMaterial(mat),

                // 5 spheres behind the focal plane (far into the screen - will receive increasing rear blur)
                new Sphere(new Point(-20, 20, -100), 15).setEmission(new Color(0, 180, 255)).setMaterial(mat),
                new Sphere(new Point(-30, 30, -200), 15).setEmission(new Color(0, 120, 255)).setMaterial(mat),
                new Sphere(new Point(-40, 40, -300), 15).setEmission(new Color(0, 60, 255)).setMaterial(mat),
                new Sphere(new Point(-50, 50, -400), 15).setEmission(new Color(0, 0, 255)).setMaterial(mat),
                new Sphere(new Point(-60, 60, -500), 15).setEmission(new Color(100, 0, 255)).setMaterial(mat)
        );

        // 3 different light sources at different positions
        scene.lights.add(
                // 1. Directional light to provide weak basic lighting for the entire scene
                new DirectionalLight(new Color(150, 150, 150), new Vector(1, -1, -1))
        );
        scene.lights.add(
                // 2. Point light close to camera, will primarily illuminate the front red/orange spheres
                new PointLight(new Color(200, 100, 100), new Point(100, -100, 500))
                        .setKl(0.0001).setKq(0.00001)
        );
        scene.lights.add(
                // 3. Spotlight pointed directly at the green sphere in focus to highlight it
                new SpotLight(new Color(200, 255, 200), new Point(0, 100, 100), new Vector(0, -1, -1))
                        .setKl(0.0001).setKq(0.00001)
        );

        return scene;
    }

    /**
     * Test rendering the scene WITHOUT Depth of Field.
     * All 10 spheres will appear perfectly sharp regardless of distance.
     */
    @Test
    public void testWithoutDepthOfField() {
        Scene scene = createScene();

        Camera.Builder cameraBuilder = Camera.getBuilder()
                .setLocation(new Point(0, 0, 1000)) // Camera at Z=1000
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(1000)
                .setVpSize(200, 200)
                .setResolution(600, 600)
                // Depth of field is OFF!
                .setRayTracer(scene, RayTracerType.SIMPLE);

        cameraBuilder.build().renderImage().writeToImage("dof_10_objects_OFF");
    }

    /**
     * Test rendering the scene WITH Depth of Field.
     * The center green sphere will be sharp, and all other 9 spheres will blur out progressively.
     */
    @Test
    public void testWithDepthOfField() {
        Scene scene = createScene();

        Camera.Builder cameraBuilder = Camera.getBuilder()
                .setLocation(new Point(0, 0, 1000))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(1000)
                .setVpSize(200, 200)
                .setResolution(600, 600)
                .setMultithreading(-2) // -2 means "Use all my computer cores automatically!"
                .setDebugPrint(0.1)    // Print progress every 0.1 seconds
                // Turning ON depth of field!
                // Aperture size: 20 (relatively large to make the blur effect visible).
                // Focal distance: 1000 (because camera is at 1000 and the sphere we want sharp is at 0).
                // Factor (grid resolution): 9.
                .setDepthOfField(20, 1000, 17)
                .setUseJitter(true)
                .setRayTracer(scene, RayTracerType.SIMPLE);

        cameraBuilder.build().renderImage().writeToImage("dof_10_objects_ON");
    }
}