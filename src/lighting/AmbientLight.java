package lighting;

import primitives.Color;

/**
 * Represents ambient lighting in a 3D scene.
 * Ambient light represents a fixed-intensity and fixed-color light source
 * that affects all objects in the scene equally.
 * This class is strictly immutable.
 */
public class AmbientLight {

    /**
     * Constant representing no ambient light (pitch black).
     * Used as a safe default to prevent NullPointerExceptions.
     */
    public static final AmbientLight NONE = new AmbientLight(Color.BLACK);

    /**
     * The intensity (color) of the ambient light
     */
    private final Color _intensity;

    /**
     * Constructor to initialize the ambient light with a specific color intensity.
     *
     * @param intensity the color intensity of the ambient light
     */
    public AmbientLight(Color intensity) {
        this._intensity = intensity;
    }

    /**
     * Getter for the ambient light intensity.
     *
     * @return the color intensity
     */
    public Color getIntensity() {
        return _intensity;
    }
}