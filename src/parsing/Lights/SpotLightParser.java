package parsing.Lights;

import lighting.LightSource;
import lighting.SpotLight;
import org.w3c.dom.Element;
import parsing.ParsersInterfaces.LightParser;
import parsing.Utils.XmlUtils;
import primitives.Color;
import primitives.Point;
import primitives.Vector;

public class SpotLightParser implements LightParser {
    @Override
    public LightSource parse(Element element) {
        Color intensity = XmlUtils.parseColor(element.getAttribute("color"));
        Point pos = XmlUtils.parsePoint(element.getAttribute("position"));
        Vector dir = XmlUtils.parseVector(element.getAttribute("direction"));
        SpotLight spotLight = new SpotLight(intensity, pos, dir);

        if (!element.getAttribute("kC").isEmpty()) {
            spotLight.setKc(Double.parseDouble(element.getAttribute("kC")));
        }
        if (!element.getAttribute("kL").isEmpty()) {
            spotLight.setKl(Double.parseDouble(element.getAttribute("kL")));
        }
        if (!element.getAttribute("kQ").isEmpty()) {
            spotLight.setKq(Double.parseDouble(element.getAttribute("kQ")));
        }


        return spotLight;
    }
}