package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Util;
import primitives.Vector;

/**
 * SpotLight represents a point light source that emits light in a specific direction.
 * Its intensity attenuates both by distance and by the angle from its central direction.
 */
public class SpotLight extends PointLight {

    /**
     * The central direction of the spot light beam
     */
    private final Vector _direction;

    /**
     * Constructor for SpotLight.
     * Normalizes the direction vector upon creation.
     *
     * @param intensity the original intensity of the light
     * @param position  the location of the light source
     * @param direction the central direction of the light beam
     */
    public SpotLight(Color intensity, Point position, Vector direction) {
        super(intensity, position);
        this._direction = direction.normalize();
    }

    // --- Override Setters to return SpotLight for chaining ---

    @Override
    public SpotLight setKc(double kC) {
        return (SpotLight) super.setKc(kC);
    }

    @Override
    public SpotLight setKl(double kL) {
        return (SpotLight) super.setKl(kL);
    }

    @Override
    public SpotLight setKq(double kQ) {
        return (SpotLight) super.setKq(kQ);
    }

    @Override
    public Color getIntensity(Point p) {
        // Directional factor: cosine of the angle between spotlight direction and L
        double dirL = _direction.dotProduct(getL(p));

        // If the point is behind the spotlight, the intensity is 0
        if (Util.alignZero(dirL) <= 0) {
            return Color.BLACK;
        }

        // Get the intensity from the PointLight (which includes distance attenuation)
        // and scale it by the directional factor (dirL)
        return super.getIntensity(p).scale(dirL);
    }
}