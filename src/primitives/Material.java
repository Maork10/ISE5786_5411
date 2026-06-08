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
     * Diffuse attenuation factor
     */
    public Double3 kD = Double3.ZERO;
    /**
     * Specular attenuation factor
     */
    public Double3 kS = Double3.ZERO;
    /**
     * Shininess factor (power/exponent for specular reflection)
     */
    public int nShininess = 0;

    public Double3 kT = Double3.ZERO;
    public Double3 kR = Double3.ZERO;

    /**
     * Sets the transparency attenuation factor.
     *
     * @param kT the transparency attenuation factor
     * @return this material object for chaining
     */
    public Material setKt(Double3 kT) {
        this.kT = kT;
        return this;
    }

    /**
     * Sets the transparency attenuation factor using a double value.
     *
     * @param kT the transparency attenuation factor
     * @return this material object for chaining
     */
    public Material setKt(double kT) {
        this.kT = new Double3(kT);
        return this;
    }

    /**
     * Sets the reflection attenuation factor.
     *
     * @param kR the reflection attenuation factor
     * @return this material object for chaining
     */
    public Material setKr(Double3 kR) {
        this.kR = kR;
        return this;
    }

    /**
     * Sets the reflection attenuation factor using a double value.
     *
     * @param kR the reflection attenuation factor
     * @return this material object for chaining
     */
    public Material setKr(double kR) {
        this.kR = new Double3(kR);
        return this;
    }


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

    // --- Chaining Setters for kD ---
    public Material setKD(Double3 kD) {
        this.kD = kD;
        return this;
    }

    public Material setKD(double kD) {
        this.kD = new Double3(kD);
        return this;
    }

    // --- Chaining Setters for kS ---
    public Material setKS(Double3 kS) {
        this.kS = kS;
        return this;
    }

    public Material setKS(double kS) {
        this.kS = new Double3(kS);
        return this;
    }

    // --- Chaining Setter for nShininess ---
    public Material setShininess(int nShininess) {
        this.nShininess = nShininess;
        return this;
    }
}