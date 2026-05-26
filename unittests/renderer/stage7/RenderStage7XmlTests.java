package renderer.stage7;

import org.junit.jupiter.api.Test;
import parsing.XmlSceneParser;
import primitives.Point;
import primitives.Vector;
import renderer.Camera;
import renderer.RayTracerType;
import scene.Scene;

class RenderStage7XmlTests {

    private static final int RESOLUTION = 500;

    @Test
    void testSphereMultipleLightsXml() {
        Scene scene = XmlSceneParser.parse("stage7_multiple_lights_sphere", "Sphere Multiple Lights XML");

        Camera.getBuilder()
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setLocation(new Point(0, 0, 1000))
                .setDirection(Point.ZERO, Vector.AXIS_Y)
                .setVpSize(150, 150)
                .setVpDistance(1000)
                .setResolution(RESOLUTION, RESOLUTION)
                .build()
                .renderImage()
                .writeToImage("multipleLightsSphere_xml");
    }

    @Test
    void testTrianglesMultipleLightsXml() {
        Scene scene = XmlSceneParser.parse("stage7_multiple_lights_triangles", "Triangles Multiple Lights XML");

        Camera.getBuilder()
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setLocation(new Point(0, 0, 1000))
                .setDirection(Point.ZERO, Vector.AXIS_Y)
                .setVpSize(200, 200)
                .setVpDistance(1000)
                .setResolution(RESOLUTION, RESOLUTION)
                .build()
                .renderImage()
                .writeToImage("multipleLightsTriangles_xml");
    }
}