package parsing.Lights;

import lighting.LightSource;
import lighting.PointLight;
import org.w3c.dom.Element;
import parsing.ParsersInterfaces.LightParser;
import parsing.Utils.XmlUtils;
import primitives.Color;
import primitives.Point;

public class PointLightParser implements LightParser {
    @Override
    public LightSource parse(Element element) {
        Color intensity = XmlUtils.parseColor(element.getAttribute("color"));
        Point pos = XmlUtils.parsePoint(element.getAttribute("position"));
        PointLight pointLight = new PointLight(intensity, pos);

        if (!element.getAttribute("kC").isEmpty()) {
            pointLight.setKc(Double.parseDouble(element.getAttribute("kC")));
        }
        if (!element.getAttribute("kL").isEmpty()) {
            pointLight.setKl(Double.parseDouble(element.getAttribute("kL")));
        }
        if (!element.getAttribute("kQ").isEmpty()) {
            pointLight.setKq(Double.parseDouble(element.getAttribute("kQ")));
        }

        return pointLight;
    }
}