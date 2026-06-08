package parsing.ParsersInterfaces;

import lighting.LightSource;
import org.w3c.dom.Element;

public interface LightParser {
    LightSource parse(Element element);
}