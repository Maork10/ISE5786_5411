package primitives;

/**
 * PDS (Passive Data Structure) class representing the material properties of a geometric body.
 * Determines how the body interacts with light.
 */
public class Material {

    /**
     * Ambient light attenuation factor.
     * Default is Double3.ONE to ensure backward compatibility for previous stages.
     */
    public Double3 kA = Double3.ONE;

    /**
     * Default constructor to satisfy JavaDoc generator.
     */
    public Material() {
    }

    /**
     * Setter for the ambient attenuation factor (Builder pattern style).
     *
     * @param kA the ambient attenuation factor as a Double3
     * @return this material object for method chaining
     */
    public Material setKa(Double3 kA) {
        this.kA = kA;
        return this; // [cite: 437]
    }

    /**
     * Setter for the ambient attenuation factor (Builder pattern style).
     *
     * @param kA the ambient attenuation factor as a double (applied to all 3 components)
     * @return this material object for method chaining
     */
    public Material setKa(double kA) {
        this.kA = new Double3(kA);
        return this; // [cite: 437]
    }
}