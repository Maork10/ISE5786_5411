package renderer.stage8;

import geometries.impl.Plane;
import geometries.impl.Polygon;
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

/**
 * Test class for Stage 8 Bonus 1.
 * Generates an impressive scene containing 11 carefully positioned objects,
 * demonstrating all supported geometries (Plane, Sphere, Triangle, Polygon)
 * and optical effects (Shadows, Transparency, Reflection, Diffuse, Specular).
 */
public class Stage8Bonus1Test {

    @Test
    public void geometricArtExhibitBonus() {
        Scene scene = new Scene("Bonus 1 - Geometric Art Exhibit")
                .setBackground(new Color(5, 5, 10))
                .setAmbientLight(new AmbientLight(new Color(255, 255, 255), 0.02));

        scene.geometries.add(
                new Plane(new Point(0, -50, 0), new Vector(0, 10, 0))
                        .setEmission(new Color(5, 5, 5))
                        .setMaterial(new Material().setKD(0.2).setKS(0.2).setShininess(30).setKr(0.35)),

                new Polygon(
                        new Point(-150, -50, -200),
                        new Point(150, -50, -200),
                        new Point(150, 150, -200),
                        new Point(-150, 150, -200)
                ).setEmission(new Color(5, 8, 12))
                        .setMaterial(new Material().setKD(0.5).setKS(0.1).setShininess(10).setKr(0.02)),

                // --- THE CENTERPIECE ---
                new Sphere(new Point(0, 0, -50), 30)
                        .setEmission(new Color(0, 0, 0))
                        .setMaterial(new Material().setKD(0.1).setKS(0.9).setShininess(100).setKt(0.85)),


                new Sphere(new Point(0, 0, -50), 15)
                        .setEmission(new Color(120, 20, 20))
                        .setMaterial(new Material().setKD(0.5).setKS(0.5).setShininess(30)),

                new Triangle(new Point(-80, -50, -30), new Point(-40, -50, -30), new Point(-60, 10, -45))
                        .setEmission(new Color(30, 20, 5))
                        .setMaterial(new Material().setKD(0.5).setKS(0.8).setShininess(80)),

                new Triangle(new Point(-40, -50, -30), new Point(-60, -50, -60), new Point(-60, 10, -45))
                        .setEmission(new Color(30, 20, 5))
                        .setMaterial(new Material().setKD(0.5).setKS(0.8).setShininess(80)),

                new Triangle(new Point(-60, -50, -60), new Point(-80, -50, -30), new Point(-60, 10, -45))
                        .setEmission(new Color(30, 20, 5))
                        .setMaterial(new Material().setKD(0.5).setKS(0.8).setShininess(80)),

                new Triangle(new Point(-80, -50, -30), new Point(-60, -50, -60), new Point(-40, -50, -30))
                        .setEmission(new Color(30, 20, 5))
                        .setMaterial(new Material().setKD(0.5).setKS(0.8).setShininess(80)),

                new Sphere(new Point(60, -20, -60), 20)
                        .setEmission(new Color(10, 20, 60))
                        .setMaterial(new Material().setKD(0.7).setKS(0.1).setShininess(10)),

                new Sphere(new Point(40, 10, -30), 8)
                        .setEmission(new Color(10, 60, 20))
                        .setMaterial(new Material().setKD(0.2).setKS(0.5).setShininess(50).setKr(0.4)),

                new Sphere(new Point(80, 20, -80), 12)
                        .setEmission(new Color(40, 10, 60))
                        .setMaterial(new Material().setKD(0.3).setKS(0.7).setShininess(60).setKt(0.5))
        );

        // --- LIGHTING ---
        scene.lights.add(
                new SpotLight(new Color(400, 300, 300), new Point(100, 100, 100), new Vector(-1, -1, -1.5))
                        .setKl(0.00001).setKq(0.0000001)
        );

        scene.lights.add(
                new PointLight(new Color(80, 100, 150), new Point(-100, -20, 50))
                        .setKl(0.0001).setKq(0.00001)
        );

        // --- CAMERA SETTINGS ---
        Camera.Builder cameraBuilder = Camera.getBuilder()
                .setLocation(new Point(0, 15, 200))
                .setDirection(new Vector(0, -0.05, -1), new Vector(0, 1, -0.05))
                .setVpDistance(150)
                .setVpSize(200, 200)
                .setResolution(800, 800)
                .setRayTracer(scene, RayTracerType.SIMPLE);

        cameraBuilder.build().renderImage().writeToImage("bonus1_geometric_exhibit");
    }
}