package renderer.stage8;

import org.junit.jupiter.api.Test;
import parsing.XmlSceneParser;
import primitives.Point;
import primitives.Vector;
import renderer.Camera;
import renderer.RayTracerType;
import scene.Scene;

/**
 * Test class for Stage 8 XML integration.
 * Verifies that the XML parser correctly loads materials with transparency (kT)
 * and reflection (kR), and correctly renders the main scenes of Stage 8.
 */
public class Stage8XmlTests {

    /**
     * Helper method to build the camera, load the scene from XML, and render the image.
     *
     * @param xmlFilePath the path/name of the XML file
     * @param imageName   the name of the output image file
     * @param cameraLoc   the location of the camera
     * @param vTo         the camera's forward direction
     * @param vUp         the camera's up direction
     * @param vpDistance  the distance to the view plane
     */
    private void renderSceneFromXml(String xmlFilePath, String imageName, Point cameraLoc, Vector vTo, Vector vUp, double vpDistance) {

        // Remove ".xml" if it was passed in the string, because XmlSceneParser adds it automatically
        String fileName = xmlFilePath.endsWith(".xml") ? xmlFilePath.substring(0, xmlFilePath.length() - 4) : xmlFilePath;

        // Call the static parser to generate the scene
        Scene scene = XmlSceneParser.parse(fileName, "Stage 8 XML Scene");

        Camera.Builder cameraBuilder = Camera.getBuilder()
                .setLocation(cameraLoc)
                .setDirection(vTo, vUp)
                .setVpDistance(vpDistance)
                .setVpSize(200, 200)
                .setResolution(600, 600)
                .setRayTracer(scene, RayTracerType.SIMPLE);

        cameraBuilder.build().renderImage().writeToImage(imageName);
    }

    /**
     * XML version of the basic shadow test (Sphere and Triangle).
     */
    @Test
    public void shadowBasicXmlTest() {
        renderSceneFromXml("shadowBasic.xml", "xml_shadowBasic",
                new Point(0, 0, 1000), new Vector(0, 0, -1), new Vector(0, 1, 0), 1000);
    }

    /**
     * XML version of the basic transparency test (Two nested spheres).
     */
    @Test
    public void transparencyBasicXmlTest() {
        renderSceneFromXml("transparencyBasic.xml", "xml_transparencyBasic",
                new Point(0, 0, 1000), new Vector(0, 0, -1), new Vector(0, 1, 0), 1000);
    }
    

    /**
     * XML version of the transparency and shadow test (Sphere casting shadow over triangles).
     */
    @Test
    public void transparencyShadowXmlTest() {
        renderSceneFromXml("transparencyShadow.xml", "xml_transparencyShadow",
                new Point(0, 0, 1000), new Vector(0, 0, -1), new Vector(0, 1, 0), 1000);
    }
}