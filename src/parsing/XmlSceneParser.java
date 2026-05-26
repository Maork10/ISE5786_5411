package parsing;

import geometries.api.Geometry;
import geometries.impl.Geometries;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import java.io.File;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import primitives.*;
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

    // --- Stage 7 Tags ---
    private static final String TAG_LIGHTS = "lights";
    private static final String TAG_DIRECTIONAL_LIGHT = "directional-light";
    private static final String TAG_POINT_LIGHT = "point-light";
    private static final String TAG_SPOT_LIGHT = "spot-light";

    private static final String ATTR_BACKGROUND_COLOR = "background-color";
    private static final String ATTR_COLOR = "color";
    private static final String ATTR_CENTER = "center";
    private static final String ATTR_RADIUS = "radius";
    private static final String ATTR_P0 = "p0";
    private static final String ATTR_P1 = "p1";
    private static final String ATTR_P2 = "p2";

    // --- Material and Light Attributes ---
    private static final String ATTR_EMISSION = "emission";
    private static final String ATTR_KA = "kA";
    private static final String ATTR_KD = "kD";
    private static final String ATTR_KS = "kS";
    private static final String ATTR_SHININESS = "shininess";

    private static final String ATTR_DIRECTION = "direction";
    private static final String ATTR_POSITION = "position";
    private static final String ATTR_KC = "kC";
    private static final String ATTR_KL = "kL";
    private static final String ATTR_KQ = "kQ";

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
                        scene.setAmbientLight(new AmbientLight(ambientColor, parseDouble3(kAStr)));
                    } else {
                        scene.setAmbientLight(new AmbientLight(ambientColor));
                    }
                }
            }

            // 3. Parse External Lights (Stage 7)
            NodeList lightsNodes = rootElement.getElementsByTagName(TAG_LIGHTS);
            if (lightsNodes.getLength() > 0) {
                Element lightsElement = (Element) lightsNodes.item(0);
                parseLights(lightsElement, scene);
            }

            // 4. Parse Geometries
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
     * Parses an XML element containing light sources and adds them to the Scene.
     *
     * @param lightsElement the XML element containing lights
     * @param scene         the Scene object to populate
     */
    private static void parseLights(Element lightsElement, Scene scene) {
        NodeList childNodes = lightsElement.getChildNodes();

        for (int i = 0; i < childNodes.getLength(); i++) {
            Node node = childNodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element lightElement = (Element) node;
                String lightType = lightElement.getNodeName();
                Color intensity = parseColor(lightElement.getAttribute(ATTR_COLOR));

                switch (lightType) {
                    case TAG_DIRECTIONAL_LIGHT:
                        Vector dir = parseVector(lightElement.getAttribute(ATTR_DIRECTION));
                        scene.lights.add(new DirectionalLight(intensity, dir));
                        break;

                    case TAG_POINT_LIGHT:
                        Point pos = parsePoint(lightElement.getAttribute(ATTR_POSITION));
                        PointLight pointLight = new PointLight(intensity, pos);
                        setAttenuationFactors(pointLight, lightElement);
                        scene.lights.add(pointLight);
                        break;

                    case TAG_SPOT_LIGHT:
                        Point sPos = parsePoint(lightElement.getAttribute(ATTR_POSITION));
                        Vector sDir = parseVector(lightElement.getAttribute(ATTR_DIRECTION));
                        SpotLight spotLight = new SpotLight(intensity, sPos, sDir);
                        setAttenuationFactors(spotLight, lightElement);


                        scene.lights.add(spotLight);
                        break;
                }
            }
        }
    }

    /**
     * Helper method to set attenuation factors for PointLight and SpotLight.
     */
    private static void setAttenuationFactors(PointLight light, Element element) {
        if (!element.getAttribute(ATTR_KC).isEmpty()) {
            light.setKc(Double.parseDouble(element.getAttribute(ATTR_KC)));
        }
        if (!element.getAttribute(ATTR_KL).isEmpty()) {
            light.setKl(Double.parseDouble(element.getAttribute(ATTR_KL)));
        }
        if (!element.getAttribute(ATTR_KQ).isEmpty()) {
            light.setKq(Double.parseDouble(element.getAttribute(ATTR_KQ)));
        }
    }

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
                    // Emission
                    String emissionStr = shapeElement.getAttribute(ATTR_EMISSION);
                    if (!emissionStr.isEmpty()) {
                        geometry.setEmission(parseColor(emissionStr));
                    }

                    // Material Settings (Phong Model)
                    Material material = new Material();
                    boolean hasMaterialAttrs = false;

                    if (!shapeElement.getAttribute(ATTR_KA).isEmpty()) {
                        material.setKa(parseDouble3(shapeElement.getAttribute(ATTR_KA)));
                        hasMaterialAttrs = true;
                    }
                    if (!shapeElement.getAttribute(ATTR_KD).isEmpty()) {
                        material.setKD(parseDouble3(shapeElement.getAttribute(ATTR_KD)));
                        hasMaterialAttrs = true;
                    }
                    if (!shapeElement.getAttribute(ATTR_KS).isEmpty()) {
                        material.setKS(parseDouble3(shapeElement.getAttribute(ATTR_KS)));
                        hasMaterialAttrs = true;
                    }
                    if (!shapeElement.getAttribute(ATTR_SHININESS).isEmpty()) {
                        material.setShininess(Integer.parseInt(shapeElement.getAttribute(ATTR_SHININESS)));
                        hasMaterialAttrs = true;
                    }

                    if (hasMaterialAttrs) {
                        geometry.setMaterial(material);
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
     * Helper method to convert a space-separated string into a Vector object.
     *
     * @param vectorStr string format "X Y Z"
     * @return the parsed Vector
     */
    private static Vector parseVector(String vectorStr) {
        String[] parts = vectorStr.trim().split("\\s+");
        return new Vector(
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2])
        );
    }

    /**
     * Helper method to convert a space-separated string into a Double3 object.
     * Supports both single values (e.g., "0.4") and triplets (e.g., "0.2 0.6 0.4").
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