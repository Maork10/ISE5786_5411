package lighting;

import primitives.Color;
import primitives.Double3;

/**
 * AmbientLight class represents the ambient light in the scene.
 * It inherits from the abstract Light class.
 */
public class AmbientLight extends Light {


    public static final AmbientLight NONE = new AmbientLight(Color.BLACK);

    /**
     * Default constructor, initializing the ambient light to black (no light).
     */
    public AmbientLight() {
        super(Color.BLACK);
    }

    /**
     * Single parameter constructor for BACKWARD COMPATIBILITY.
     * Keeps old tests working where only a Color was passed.
     *
     * @param iA the color intensity (assumes attenuation kA is 1.0)
     */
    public AmbientLight(Color iA) {
        super(iA);
    }

    /**
     * Constructor that scales the primary intensity by an attenuation coefficient (Double3).
     *
     * @param iA the original color intensity
     * @param kA the attenuation factor
     */
    public AmbientLight(Color iA, Double3 kA) {
        super(iA.scale(kA));
    }

    /**
     * Constructor that scales the primary intensity by an attenuation coefficient (double).
     *
     * @param iA the original color intensity
     * @param kA the attenuation factor
     */
    public AmbientLight(Color iA, double kA) {
        super(iA.scale(kA));
    }
}