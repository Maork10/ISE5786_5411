import geometries.impl.Plane;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import lighting.AmbientLight;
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

public class CustomImageTest {

    /**
     * Test method to generate a custom image demonstrating all global effects:
     * Shadows, Transparency, and Reflection.
     * Contains 4 different geometric bodies and strictly avoids closed geometries
     * having both transparency and reflection to optimize rendering time.
     */
    @Test
    public void customImageWithAllEffects() {
        Scene scene = new Scene("Custom Effects Image")
                .setBackground(new Color(10, 15, 30))
                .setAmbientLight(new AmbientLight(new Color(255, 255, 255), 0.05));

        scene.geometries.add(
                // 1. Mirror Floor (Plane) - Demonstrates Reflection (kR)
                new Plane(new Point(0, -50, 0), new Vector(0, 1, 0.05))
                        .setEmission(new Color(20, 20, 20))
                        .setMaterial(new Material().setKD(0.2).setKS(0.2).setShininess(30).setKr(0.6)),

                // 2. Transparent Front Sphere - Demonstrates Transparency (kT) WITHOUT Reflection
                new Sphere(new Point(0, -10, -100), 30)
                        .setEmission(new Color(0, 0, 100))
                        .setMaterial(new Material().setKD(0.2).setKS(0.8).setShininess(60).setKt(0.8)),

                // 3. Opaque Back Sphere - Seen through the transparent sphere
                new Sphere(new Point(10, -20, -150), 20)
                        .setEmission(new Color(150, 20, 20))
                        .setMaterial(new Material().setKD(0.5).setKS(0.5).setShininess(30)),

                // 4. Hovering Triangle - Demonstrates Shadows (blocks the light)
                new Triangle(new Point(-40, 40, -60), new Point(40, 40, -60), new Point(0, 80, -90))
                        .setEmission(new Color(20, 100, 20))
                        .setMaterial(new Material().setKD(0.6).setKS(0.2).setShininess(10))
        );

        scene.lights.add(
                // SpotLight casting light and shadows from the top left
                new SpotLight(new Color(700, 400, 400), new Point(-50, 100, 50), new Vector(1, -1, -2))
                        .setKl(4E-5).setKq(2E-7)
        );

        scene.lights.add(
                // Secondary PointLight to illuminate the dark areas slightly
                new PointLight(new Color(100, 100, 200), new Point(50, 50, 50))
                        .setKl(0.0001).setKq(0.00001)
        );

        Camera.Builder cameraBuilder = Camera.getBuilder()
                .setLocation(new Point(0, 0, 1000))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(1000)
                .setVpSize(200, 200)
                .setResolution(600, 600)
                .setRayTracer(scene, RayTracerType.SIMPLE);

        cameraBuilder.build().renderImage().writeToImage("customImageAllEffects");
    }
}