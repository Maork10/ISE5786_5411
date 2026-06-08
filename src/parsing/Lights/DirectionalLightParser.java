package parsing.Lights;

import lighting.DirectionalLight;
import lighting.LightSource;
import org.w3c.dom.Element;
import parsing.ParsersInterfaces.LightParser;
import parsing.Utils.XmlUtils;
import primitives.Color;
import primitives.Vector;

public class DirectionalLightParser implements LightParser {
    @Override
    public LightSource parse(Element element) {
        Color intensity = XmlUtils.parseColor(element.getAttribute("color"));
        Vector dir = XmlUtils.parseVector(element.getAttribute("direction"));
        return new DirectionalLight(intensity, dir);
    }
}