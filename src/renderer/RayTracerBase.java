package renderer;

import primitives.Color;
import primitives.Ray;
import scene.Scene;

/**
 * Abstract base class for all ray tracers in the rendering engine.
 * This class holds the 3D scene and defines the method for tracing a ray
 * to determine the color of the pixel it intersects.
 * The class is designed to be immutable.
 */
abstract class RayTracerBase {

    /**
     * The 3D scene to be rendered
     */
    protected final Scene _scene;

    /**
     * Constructor that initializes the ray tracer with a given scene.
     *
     * @param scene the 3D scene to render
     */
    public RayTracerBase(Scene scene) {
        this._scene = scene;
    }

    /**
     * Traces a given ray through the scene and calculates the color
     * at the intersection point.
     *
     * @param ray the ray to trace
     * @return the calculated color at the intersection point
     */
    abstract Color traceRay(Ray ray);
}