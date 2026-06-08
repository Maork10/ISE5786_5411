package parsing.ParsersInterfaces;

import geometries.api.Geometry;
import org.w3c.dom.Element;

public interface GeometryParser {
    Geometry parse(Element element);
}