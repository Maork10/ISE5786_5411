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


    /**
     * Parses a string into a Double3 object safely.
     * Supports both a single double value (e.g., "0.5") and a triplet (e.g., "0.1 0.2 0.3").
     *
     * @param str the string to parse
     * @return the parsed Double3, or null if the string is empty or null
     */
    public static Double3 parseDouble3Safely(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null; // Backward compatibility: attribute doesn't exist
        }

        String[] parts = str.trim().split("\\s+");
        if (parts.length == 1) {
            return new Double3(Double.parseDouble(parts[0]));
        } else if (parts.length == 3) {
            return new Double3(
                    Double.parseDouble(parts[0]),
                    Double.parseDouble(parts[1]),
                    Double.parseDouble(parts[2])
            );
        }
        throw new IllegalArgumentException("Invalid Double3 format: " + str);
    }
}