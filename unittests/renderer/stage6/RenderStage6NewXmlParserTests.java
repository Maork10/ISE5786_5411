package renderer.stage6;

import org.junit.jupiter.api.Test;
import parsing.XmlSceneParser;
import primitives.Point;
import primitives.Vector;
import renderer.Camera;
import renderer.RayTracerType;
import scene.Scene;

// tests form xml parser stage 6
class RenderStage6NewXmlParserTests {

    private static final int RESOLUTION = 1001;
    private static final double SIZE = 500D;
    private static final double DISTANCE = 100D;


    // test to check if the parser now can read Emission color in the xml file
    @Test
    void testRenderEmissionColorXml() {
        Scene scene = XmlSceneParser.parse("stage6_emission", "Emission XML Scene");

        Camera.getBuilder()
                .setResolution(RESOLUTION, RESOLUTION)
                .setLocation(Point.ZERO)
                .setDirection(new Point(0, 0, -1), Vector.AXIS_Y)
                .setVpDistance(DISTANCE).setVpSize(SIZE, SIZE)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build()
                .renderImage()
                .writeToImage("emission_xml_test");
    }


    // testing if the parser can read Ambient color in the xml file
    @Test
    void testRenderAmbientColorXml() {
        Scene scene = XmlSceneParser.parse("stage6_ambient", "Ambient XML Scene");

        Camera.getBuilder()
                .setResolution(RESOLUTION, RESOLUTION)
                .setLocation(Point.ZERO)
                .setDirection(new Point(0, 0, -1), Vector.AXIS_Y)
                .setVpDistance(DISTANCE).setVpSize(SIZE, SIZE)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build()
                .renderImage()
                .writeToImage("ambient_xml_test");
    }
}