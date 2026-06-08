package parsing.Geometries;

import geometries.api.Geometry;
import geometries.impl.Sphere;
import org.w3c.dom.Element;
import parsing.ParsersInterfaces.GeometryParser;
import parsing.Utils.XmlUtils;
import primitives.Point;

public class SphereParser implements GeometryParser {
    @Override
    public Geometry parse(Element element) {
        Point center = XmlUtils.parsePoint(element.getAttribute("center"));
        double radius = Double.parseDouble(element.getAttribute("radius"));
        return new Sphere(center, radius);
    }
}