package parsing.Utils;

import primitives.Color;
import primitives.Double3;
import primitives.Point;
import primitives.Vector;

/**
 * Utility class for parsing common primitives from strings.
 */
public class XmlUtils {

    public static Color parseColor(String colorStr) {
        String[] parts = colorStr.trim().split("\\s+");
        return new Color(
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2])
        );
    }

    public static Point parsePoint(String pointStr) {
        String[] parts = pointStr.trim().split("\\s+");
        return new Point(
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2])
        );
    }

    public static Vector parseVector(String vectorStr) {
        String[] parts = vectorStr.trim().split("\\s+");
        return new Vector(
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2])
        );
    }

    public static Double3 parseDouble3(String double3Str) {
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