package lighting;

import primitives.Color;

/**
 * Abstract class representing a generic light.
 * It holds the original intensity of the light, independent of distance or direction.
 */
abstract class Light {

    /**
     * The original intensity of the light.
     */
    protected final Color _intensity; // [cite: 741]

    /**
     * Protected constructor to initialize the light intensity.
     *
     * @param intensity the initial color/intensity of the light
     */
    protected Light(Color intensity) { //
        this._intensity = intensity;
    }

    /**
     * Getter for the light intensity.
     *
     * @return the original intensity of the light
     */
    public Color getIntensity() { // [cite: 742]
        return _intensity;
    }
}