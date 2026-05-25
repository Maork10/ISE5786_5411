package renderer;

import primitives.Color;
import primitives.Ray;
import scene.Scene;
import static geometries.api.Intersectable.Intersection;

/**
 * A simple implementation of the RayTracerBase class.
 * Traces rays through the scene and calculates the color of the intersected points.
 * * @author Maor
 */
public class SimpleRayTracer extends RayTracerBase {

    /**
     * Constructor for SimpleRayTracer.
     *
     * @param scene the scene to render
     */
    public SimpleRayTracer(Scene scene) {
        super(scene);
    }

    /**
     * Traces a ray and calculates the color of the point it hits.
     * If it hits nothing, returns the scene's background color.
     *
     * @param ray the ray to trace
     * @return the color of the intersected object, or the background color
     */
    @Override
    public Color traceRay(Ray ray) {
        // Step 1: Use the new NVI method calcIntersections instead of findIntersections
        // Using 'var' for clean code, as the type (List<Intersection>) is obvious from the method signature
        var intersections = _scene.geometries.calcIntersections(ray);

        if (intersections == null) {
            return _scene.background;
        }

        // Step 2: Use the new findClosestIntersection method on the Ray
        Intersection closestIntersection = ray.findClosestIntersection(intersections);

        // Step 3: Pass the full Intersection object to calcColor
        return calcColor(closestIntersection);
    }

    /**
     * Calculates the color of a given intersection.
     * Color = AmbientLight * kA + Emission.
     *
     * @param intersection the intersection point and its associated geometry
     * @return the calculated color
     */
    private Color calcColor(Intersection intersection) {
        return _scene.ambientLight.getIntensity()
                .scale(intersection.material.kA) //
                .add(intersection.geometry.getEmission()); //
    }
}