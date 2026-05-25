package parsing;

import geometries.api.Geometry;
import geometries.impl.Geometries;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import java.io.File;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import lighting.AmbientLight;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import primitives.Color;
import primitives.Double3;
import primitives.Material;
import primitives.Point;
import scene.Scene;

/**
 * Parses an XML file to construct a 3D Scene object.
 * This class follows the Single Responsibility Principle by separating
 * the XML parsing logic from the Scene data structure.
 */
public class XmlSceneParser {

    // --- Constants for XML Tags and Attributes ---
    private static final String FOLDER_PATH = System.getProperty("user.dir") + "/xml/";
    private static final String TAG_SCENE = "scene";
    private static final String TAG_AMBIENT_LIGHT = "ambient-light";
    private static final String TAG_GEOMETRIES = "geometries";
    private static final String TAG_SPHERE = "sphere";
    private static final String TAG_TRIANGLE = "triangle";

    private static final String ATTR_BACKGROUND_COLOR = "background-color";
    private static final String ATTR_COLOR = "color";
    private static final String ATTR_CENTER = "center";
    private static final String ATTR_RADIUS = "radius";
    private static final String ATTR_P0 = "p0";
    private static final String ATTR_P1 = "p1";
    private static final String ATTR_P2 = "p2";

    private static final String ATTR_EMISSION = "emission";
    private static final String ATTR_KA = "kA";

    /**
     * Parses an XML file and builds a Scene object.
     *
     * @param fileName  the name of the XML file (without .xml extension)
     * @param sceneName the name to assign to the generated Scene
     * @return the fully constructed Scene object
     * @throws IllegalArgumentException if the file cannot be parsed
     */
    public static Scene parse(String fileName, String sceneName) {
        Scene scene = new Scene(sceneName);

        try {
            File xmlFile = new File(FOLDER_PATH + fileName + ".xml");
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFile);

            // Normalize the XML structure to prevent parsing issues
            doc.getDocumentElement().normalize();

            Element rootElement = doc.getDocumentElement();

            // 1. Parse Background Color
            String bgColorStr = rootElement.getAttribute(ATTR_BACKGROUND_COLOR);
            if (!bgColorStr.isEmpty()) {
                scene.setBackground(parseColor(bgColorStr));
            }

            // 2. Parse Ambient Light
            NodeList ambientNodes = rootElement.getElementsByTagName(TAG_AMBIENT_LIGHT);
            if (ambientNodes.getLength() > 0) {
                Element ambientElement = (Element) ambientNodes.item(0);
                String ambientColorStr = ambientElement.getAttribute(ATTR_COLOR);

                if (!ambientColorStr.isEmpty()) {
                    Color ambientColor = parseColor(ambientColorStr);
                    String kAStr = ambientElement.getAttribute(ATTR_KA);
                    if (!kAStr.isEmpty()) {
                        scene.setAmbientLight(new AmbientLight(ambientColor));
                    } else {
                        scene.setAmbientLight(new AmbientLight(ambientColor));
                        
                    }
                }
            }

            // 3. Parse Geometries
            NodeList geometriesNodes = rootElement.getElementsByTagName(TAG_GEOMETRIES);
            if (geometriesNodes.getLength() > 0) {
                Element geometriesElement = (Element) geometriesNodes.item(0);
                scene.setGeometries(parseGeometries(geometriesElement));
            }

        } catch (Exception e) {
            throw new IllegalArgumentException("Error parsing XML file: " + fileName, e);
        }

        return scene;
    }

    // ================= Private Helper Methods (DRY Principle) =================

    /**
     * Parses an XML element containing geometries into a Geometries collection.
     *
     * @param geometriesElement the XML element containing shapes
     * @return a Geometries object containing all parsed shapes
     */
    private static Geometries parseGeometries(Element geometriesElement) {
        Geometries geometries = new Geometries();
        NodeList childNodes = geometriesElement.getChildNodes();

        for (int i = 0; i < childNodes.getLength(); i++) {
            Node node = childNodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element shapeElement = (Element) node;
                String shapeName = shapeElement.getNodeName();

                Geometry geometry = null;

                switch (shapeName) {
                    case TAG_SPHERE:
                        Point center = parsePoint(shapeElement.getAttribute(ATTR_CENTER));
                        double radius = Double.parseDouble(shapeElement.getAttribute(ATTR_RADIUS));
                        geometry = new Sphere(center, radius);
                        break;

                    case TAG_TRIANGLE:
                        Point p0 = parsePoint(shapeElement.getAttribute(ATTR_P0));
                        Point p1 = parsePoint(shapeElement.getAttribute(ATTR_P1));
                        Point p2 = parsePoint(shapeElement.getAttribute(ATTR_P2));
                        geometry = new Triangle(p0, p1, p2);
                        break;
                }

                if (geometry != null) {

                    String emissionStr = shapeElement.getAttribute(ATTR_EMISSION);
                    if (!emissionStr.isEmpty()) {
                        geometry.setEmission(parseColor(emissionStr));
                    }


                    String kAStr = shapeElement.getAttribute(ATTR_KA);
                    if (!kAStr.isEmpty()) {
                        geometry.setMaterial(new Material().setKa(parseDouble3(kAStr)));
                    }

                    geometries.add(geometry);
                }
            }
        }
        return geometries;
    }

    /**
     * Helper method to convert a space-separated string into a Color object.
     *
     * @param colorStr string format "R G B"
     * @return the parsed Color
     */
    private static Color parseColor(String colorStr) {
        String[] parts = colorStr.trim().split("\\s+");
        return new Color(
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2])
        );
    }

    /**
     * Helper method to convert a space-separated string into a Point object.
     *
     * @param pointStr string format "X Y Z"
     * @return the parsed Point
     */
    private static Point parsePoint(String pointStr) {
        String[] parts = pointStr.trim().split("\\s+");
        return new Point(
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2])
        );
    }

    /**
     * Helper method to convert a space-separated string into a Double3 object.
     * Supports both single values (e.g., "0.4") and triplets (e.g., "0 0.8 0").
     *
     * @param double3Str string format "X" or "X Y Z"
     * @return the parsed Double3
     */
    private static Double3 parseDouble3(String double3Str) {
        String[] parts = double3Str.trim().split("\\s+");
        if (parts.length == 1) {
            return new Double3(Double.parseDouble(parts[0]));
        } else {

            return new Double3(
                    Double.parseDouble(parts[0]),
                    Double.parseDouble(parts[1]),
                    Double.parseDouble(parts[2])
            );
        }
    }
}