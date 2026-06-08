package renderer;

import geometries.api.Intersectable;
import lighting.LightSource;
import primitives.Color;
import primitives.Ray;
import primitives.Vector;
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

    /**
     * Precalculates common intersection parameters (normal, view vector, etc.).
     *
     * @param intersection the intersection point data
     * @param v            the direction of the ray from the camera
     * @return true if the intersection is valid for lighting calculation (not tangent), false otherwise
     */
    protected boolean preprocessIntersection(Intersectable.Intersection intersection, Vector v) {
        intersection.normal = intersection.geometry.getNormal(intersection.point);
        intersection.v = v;
        intersection.vn = primitives.Util.alignZero(intersection.v.dotProduct(intersection.normal));

        // If the ray is perfectly tangent to the surface, ignore lighting calculations
        return intersection.vn != 0;
    }

    /**
     * Precalculates parameters specific to a given light source at the intersection point.
     * Checks if the light and the camera are on the same side of the surface.
     *
     * @param intersection the intersection point data
     * @param light        the light source being processed
     * @return true if the light affects the surface facing the camera, false otherwise
     */
    protected boolean preprocessLightSource(Intersectable.Intersection intersection, LightSource light) {
        intersection.light = light;
        intersection.l = light.getL(intersection.point);
        intersection.ln = primitives.Util.alignZero(intersection.l.dotProduct(intersection.normal));

        // The light and the viewer must be on the same side of the surface
        return intersection.ln * intersection.vn > 0;
    }


}