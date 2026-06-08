package parsing.Geometries;

import geometries.api.Geometry;
import geometries.impl.Triangle;
import org.w3c.dom.Element;
import parsing.ParsersInterfaces.GeometryParser;
import parsing.Utils.XmlUtils;
import primitives.Point;

public class TriangleParser implements GeometryParser {
    @Override
    public Geometry parse(Element element) {
        Point p0 = XmlUtils.parsePoint(element.getAttribute("p0"));
        Point p1 = XmlUtils.parsePoint(element.getAttribute("p1"));
        Point p2 = XmlUtils.parsePoint(element.getAttribute("p2"));
        return new Triangle(p0, p1, p2);
    }
}