package renderer.miniproject2;

import geometries.impl.Polygon;
import lighting.AmbientLight;
import lighting.PointLight;
import org.junit.jupiter.api.Test;
import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;
import renderer.Camera;
import renderer.RayTracerType;
import scene.Scene;

/**
 * Test scene for Depth of Field and Adaptive Super-Sampling.
 * Features a Classroom with 12 desks and glowing Gemini screens.
 */
public class GeminiOfficeTest {

    // Colors and materials constants
    private static final Material MAT_WOOD = new Material().setKD(0.6).setKS(0.2).setShininess(10);
    private static final Material MAT_METAL = new Material().setKD(0.5).setKS(0.5).setShininess(50);
    private static final Material MAT_SCREEN = new Material().setKD(0.2).setKS(0.1).setShininess(5);

    private static final Color COL_WOOD = new Color(110, 70, 40);
    private static final Color COL_METAL = new Color(80, 80, 80);
    private static final Color COL_SCREEN_BG = new Color(10, 10, 10); // very dark screen background
    private static final Color COL_GEMINI = new Color(100, 200, 255); // bright cyan Gemini blue

    /**
     * Helper method: Builds a single desk with a computer and Gemini logo on the screen.
     */
    private void createDeskWithComputer(double x, double z, Scene scene) {
        double floorY = -50;
        double deskH = 30; // desk height
        double deskW = 40; // desk width
        double deskD = 20; // desk depth

        // 1. desk top
        scene.geometries.add(new Polygon(
                new Point(x - deskW / 2, floorY + deskH, z + deskD / 2),
                new Point(x + deskW / 2, floorY + deskH, z + deskD / 2),
                new Point(x + deskW / 2, floorY + deskH, z - deskD / 2),
                new Point(x - deskW / 2, floorY + deskH, z - deskD / 2)
        ).setEmission(COL_WOOD).setMaterial(MAT_WOOD));

        // 2. screen frame
        double screenBaseY = floorY + deskH;
        double screenTopY = screenBaseY + 25;
        double screenW = 30;
        double screenZ = z + 5; // screen base position

        scene.geometries.add(new Polygon(
                new Point(x - screenW / 2, screenBaseY + 2, screenZ),
                new Point(x + screenW / 2, screenBaseY + 2, screenZ),
                new Point(x + screenW / 2, screenTopY, screenZ),
                new Point(x - screenW / 2, screenTopY, screenZ)
        ).setEmission(COL_METAL).setMaterial(MAT_METAL));

        // 3. screen (bulges forward toward camera by +eps)
        double eps = 0.5;
        scene.geometries.add(new Polygon(
                new Point(x - screenW / 2 + 1, screenBaseY + 3, screenZ + eps),
                new Point(x + screenW / 2 - 1, screenBaseY + 3, screenZ + eps),
                new Point(x + screenW / 2 - 1, screenTopY - 1, screenZ + eps),
                new Point(x - screenW / 2 + 1, screenTopY - 1, screenZ + eps)
        ).setEmission(COL_SCREEN_BG).setMaterial(MAT_SCREEN));

        // 4. Gemini logo
        // Counter-clockwise order (left, bottom, right, top) so normal faces camera.
        // Z is eps * 2 to protrude above the black screen.
        double midY = (screenBaseY + 3 + screenTopY - 1) / 2;
        double starSize = 5; // slightly larger star

        scene.geometries.add(new Polygon(
                new Point(x - starSize, midY, screenZ + eps * 2), // left
                new Point(x, midY - starSize, screenZ + eps * 2), // bottom
                new Point(x + starSize, midY, screenZ + eps * 2), // right
                new Point(x, midY + starSize, screenZ + eps * 2)  // top
        ).setEmission(COL_GEMINI).setMaterial(new Material().setKD(0.1).setKS(0.9).setShininess(100)));
    }

    /**
     * Creates the smaller classroom scene (3 rows, 4 desks per row).
     */
    private Scene buildClassroomScene() {
        Scene scene = new Scene("Gemini Classroom")
                .setBackground(new Color(10, 10, 15))
                .setAmbientLight(new AmbientLight(new Color(255, 255, 255), 0.1));

        // shiny floor
        scene.geometries.add(new Polygon(
                new Point(-300, -50, -500),
                new Point(300, -50, -500),
                new Point(300, -50, 500),
                new Point(-300, -50, 500)
        ).setEmission(new Color(20, 20, 20))
                .setMaterial(new Material().setKD(0.4).setKS(0.3).setKr(0.2).setShininess(20)));

        // build classroom grid
        for (int row = 0; row < 3; row++) {
            // Row 0 (front): z = 100
            // Row 1 (middle): z = -50
            // Row 2 (back): z = -200
            double z = 100 - (row * 150);
            for (int col = 0; col < 4; col++) {
                double x = (col - 1.5) * 80;
                createDeskWithComputer(x, z, scene);
            }
        }

        // main lighting
        scene.lights.add(new PointLight(new Color(180, 180, 180), new Point(0, 200, -50))
                .setKl(0.0001).setKq(0.00001));

        return scene;
    }

    /**
     * Base Camera setup.
     * The camera is at Z=350. The middle row is at Z=-50.
     * Focal distance is perfectly set to 400.
     */
    private Camera.Builder getBaseCameraBuilder(Scene scene) {
        return Camera.getBuilder()
                .setLocation(new Point(0, 30, 350))
                .setDirection(new Vector(0, -0.1, -1), new Vector(0, 1, -0.1))
                .setVpDistance(300)
                .setVpSize(200, 200)
                .setResolution(800, 800)
                .setDepthOfField(8, 400, 9) // depth of field enabled for all measurements
                .setRayTracer(scene, RayTracerType.SIMPLE);
    }

    // ==============================================================================
    // 4 Measurement Tests for MP2
    // ==============================================================================

    @Test
    public void testClassroom_NoMT_NoASS() {
        Scene scene = buildClassroomScene();
        Camera.Builder cameraBuilder = getBaseCameraBuilder(scene)
                .setMultithreading(0) // No MT
                .setAdaptive(false, 3); // No ASS

        long startTime = System.currentTimeMillis();
        cameraBuilder.build().renderImage().writeToImage("1_classroom_NoMT_NoASS");
        System.out.println("Time for No MT, No ASS: " + (System.currentTimeMillis() - startTime) / 1000.0 + " seconds");
    }

    @Test
    public void testClassroom_WithMT_NoASS() {
        Scene scene = buildClassroomScene();
        Camera.Builder cameraBuilder = getBaseCameraBuilder(scene)
                .setMultithreading(-2) // With MT
                .setAdaptive(false, 3) // No ASS
                .setDebugPrint(1.0);

        long startTime = System.currentTimeMillis();
        cameraBuilder.build().renderImage().writeToImage("2_classroom_WithMT_NoASS");
        System.out.println("Time for With MT, No ASS: " + (System.currentTimeMillis() - startTime) / 1000.0 + " seconds");
    }

    @Test
    public void testClassroom_NoMT_WithASS() {
        Scene scene = buildClassroomScene();
        Camera.Builder cameraBuilder = getBaseCameraBuilder(scene)
                .setMultithreading(0) // No MT
                .setAdaptive(true, 3); // With ASS

        long startTime = System.currentTimeMillis();
        cameraBuilder.build().renderImage().writeToImage("3_classroom_NoMT_WithASS");
        System.out.println("Time for No MT, With ASS: " + (System.currentTimeMillis() - startTime) / 1000.0 + " seconds");
    }

    @Test
    public void testClassroom_WithMT_WithASS() {
        Scene scene = buildClassroomScene();
        Camera.Builder cameraBuilder = getBaseCameraBuilder(scene)
                .setMultithreading(-2) // With MT
                .setAdaptive(true, 3)  // With ASS
                .setDebugPrint(1.0);

        long startTime = System.currentTimeMillis();
        cameraBuilder.build().renderImage().writeToImage("4_classroom_WithMT_WithASS");
        System.out.println("Time for With MT, With ASS: " + (System.currentTimeMillis() - startTime) / 1000.0 + " seconds");
    }
}