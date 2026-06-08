package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * PointLight represents a light source located at a specific point in space.
 * It emits light in all directions, and its intensity attenuates with distance.
 */
public class PointLight extends Light implements LightSource {

    /**
     * The position of the light source in the scene
     */
    private final Point _position;

    /**
     * Constant attenuation factor (kc)
     */
    private double _kC = 1;
    /**
     * Linear attenuation factor (kl)
     */
    private double _kL = 0;
    /**
     * Quadratic attenuation factor (kq)
     */
    private double _kQ = 0;

    /**
     * Constructor for PointLight.
     *
     * @param intensity the original intensity of the light
     * @param position  the location of the light source
     */
    public PointLight(Color intensity, Point position) {
        super(intensity);
        this._position = position;
    }

    // --- Chaining Setters for Attenuation Factors ---

    public PointLight setKc(double kC) {
        this._kC = kC;
        return this;
    }

    public PointLight setKl(double kL) {
        this._kL = kL;
        return this;
    }

    public PointLight setKq(double kQ) {
        this._kQ = kQ;
        return this;
    }

    @Override
    public Color getIntensity(Point p) {
        double d = p.distance(_position);
        double attenuation = _kC + _kL * d + _kQ * d * d;

        // Intensity = I0 / (kc + kl*d + kq*d^2)
        return super.getIntensity().scale(1d / attenuation);
    }

    @Override
    public Vector getL(Point p) {
        // The vector from the light position to the point, normalized
        return p.subtract(_position).normalize();
    }

    @Override
    public double getDistance(Point point) {
        return _position.distance(point);
    }
}