package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * DirectionalLight represents a light source that is infinitely far away.
 * It has a constant direction and constant intensity anywhere in the scene.
 */
public class DirectionalLight extends Light implements LightSource {

    /**
     * The constant direction of the light
     */
    private final Vector _direction;

    /**
     * Constructor for DirectionalLight.
     * Normalizes the direction vector upon creation.
     *
     * @param intensity the intensity of the light
     * @param direction the direction of the light
     */
    public DirectionalLight(Color intensity, Vector direction) {
        super(intensity);
        this._direction = direction.normalize();
    }

    @Override
    public Color getIntensity(Point p) {
        // Directional light does not attenuate with distance
        return super.getIntensity();
    }

    @Override
    public Vector getL(Point p) {
        // The direction is constant for all points
        return _direction;
    }

    @Override
    public double getDistance(Point point) {
        return Double.POSITIVE_INFINITY;
    }
}