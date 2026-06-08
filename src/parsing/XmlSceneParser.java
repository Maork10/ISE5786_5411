package parsing;

import geometries.api.Geometry;
import geometries.impl.Geometries;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import lighting.AmbientLight;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import parsing.Geometries.SphereParser;
import parsing.Geometries.TriangleParser;
import parsing.Lights.DirectionalLightParser;
import parsing.Lights.PointLightParser;
import parsing.Lights.SpotLightParser;
import parsing.ParsersInterfaces.GeometryParser;
import parsing.ParsersInterfaces.LightParser;
import parsing.Utils.XmlUtils;
import primitives.Color;
import primitives.Material;
import scene.Scene;

/**
 * Parses an XML file to construct a 3D Scene object.
 * Implements OCP using a Registry/Factory pattern for Geometries and Lights.
 */
public class XmlSceneParser {

    private static final String FOLDER_PATH = System.getProperty("user.dir") + "/xml/";

    // --- Registries (Dictionaries) for OCP ---
    private static final Map<String, GeometryParser> geometryParsers = new HashMap<>();
    private static final Map<String, LightParser> lightParsers = new HashMap<>();

    // Static block to register all supported shapes and lights explicitly
    static {
        // --- Register Geometries ---
        geometryParsers.put("sphere", new SphereParser());
        geometryParsers.put("triangle", new TriangleParser());

        // --- Register Lights ---
        lightParsers.put("directional-light", new DirectionalLightParser());
        lightParsers.put("point-light", new PointLightParser());
        lightParsers.put("spot-light", new SpotLightParser());
    }

    /**
     * Parses an XML file and builds a Scene object.
     */
    public static Scene parse(String fileName, String sceneName) {
        Scene scene = new Scene(sceneName);

        try {
            File xmlFile = new File(FOLDER_PATH + fileName + ".xml");
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFile);
            doc.getDocumentElement().normalize();
            Element rootElement = doc.getDocumentElement();

            // 1. Parse Background Color
            String bgColorStr = rootElement.getAttribute("background-color");
            if (!bgColorStr.isEmpty()) {
                scene.setBackground(XmlUtils.parseColor(bgColorStr));
            }

            // 2. Parse Ambient Light
            parseAmbientLight(rootElement, scene);

            // 3. Parse External Lights
            NodeList lightsNodes = rootElement.getElementsByTagName("lights");
            if (lightsNodes.getLength() > 0) {
                parseLights((Element) lightsNodes.item(0), scene);
            }

            // 4. Parse Geometries
            NodeList geometriesNodes = rootElement.getElementsByTagName("geometries");
            if (geometriesNodes.getLength() > 0) {
                scene.setGeometries(parseGeometries((Element) geometriesNodes.item(0)));
            }

        } catch (Exception e) {
            throw new IllegalArgumentException("Error parsing XML file: " + fileName, e);
        }

        return scene;
    }

    // ================= Private Helper Methods =================

    private static void parseAmbientLight(Element rootElement, Scene scene) {
        NodeList ambientNodes = rootElement.getElementsByTagName("ambient-light");
        if (ambientNodes.getLength() > 0) {
            Element ambientElement = (Element) ambientNodes.item(0);
            String ambientColorStr = ambientElement.getAttribute("color");
            if (!ambientColorStr.isEmpty()) {
                Color ambientColor = XmlUtils.parseColor(ambientColorStr);
                String kAStr = ambientElement.getAttribute("kA");
                if (!kAStr.isEmpty()) {
                    scene.setAmbientLight(new AmbientLight(ambientColor, XmlUtils.parseDouble3(kAStr)));
                } else {
                    scene.setAmbientLight(new AmbientLight(ambientColor));
                }
            }
        }
    }

    private static void parseLights(Element lightsElement, Scene scene) {
        NodeList childNodes = lightsElement.getChildNodes();
        for (int i = 0; i < childNodes.getLength(); i++) {
            Node node = childNodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element lightElement = (Element) node;
                String lightType = lightElement.getNodeName();

                LightParser parser = lightParsers.get(lightType);
                if (parser != null) {
                    scene.lights.add(parser.parse(lightElement));
                }
            }
        }
    }

    private static Geometries parseGeometries(Element geometriesElement) {
        Geometries geometries = new Geometries();
        NodeList childNodes = geometriesElement.getChildNodes();

        for (int i = 0; i < childNodes.getLength(); i++) {
            Node node = childNodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element shapeElement = (Element) node;
                String shapeName = shapeElement.getNodeName();

                GeometryParser parser = geometryParsers.get(shapeName);
                if (parser != null) {
                    Geometry geometry = parser.parse(shapeElement);
                    applyCommonGeometryAttributes(geometry, shapeElement);
                    geometries.add(geometry);
                }
            }
        }
        return geometries;
    }

    /**
     * Applies common attributes such as emission and material properties
     * (including transparency and reflection) from an XML element to a geometry.
     *
     * @param geometry the geometry object to be updated
     * @param element  the XML element containing the attributes
     */
    private static void applyCommonGeometryAttributes(Geometry geometry, Element element) {
        // Emission
        String emissionStr = element.getAttribute("emission");
        if (!emissionStr.isEmpty()) {
            geometry.setEmission(XmlUtils.parseColor(emissionStr));
        }

        // Material
        Material material = new Material();
        boolean hasMaterialAttrs = false;

        if (!element.getAttribute("kA").isEmpty()) {
            material.setKa(XmlUtils.parseDouble3(element.getAttribute("kA")));
            hasMaterialAttrs = true;
        }
        if (!element.getAttribute("kD").isEmpty()) {
            material.setKD(XmlUtils.parseDouble3(element.getAttribute("kD")));
            hasMaterialAttrs = true;
        }
        if (!element.getAttribute("kS").isEmpty()) {
            material.setKS(XmlUtils.parseDouble3(element.getAttribute("kS")));
            hasMaterialAttrs = true;
        }
        if (!element.getAttribute("shininess").isEmpty()) {
            material.setShininess(Integer.parseInt(element.getAttribute("shininess")));
            hasMaterialAttrs = true;
        }

        // --- Stage 8 additions: Transparency and Reflection ---

        if (!element.getAttribute("kT").isEmpty()) {
            material.setKt(XmlUtils.parseDouble3(element.getAttribute("kT")));
            hasMaterialAttrs = true;
        }
        if (!element.getAttribute("kR").isEmpty()) {
            material.setKr(XmlUtils.parseDouble3(element.getAttribute("kR")));
            hasMaterialAttrs = true;
        }

        // Apply material to geometry if any attribute was found
        if (hasMaterialAttrs) {
            geometry.setMaterial(material);
        }
    }
}