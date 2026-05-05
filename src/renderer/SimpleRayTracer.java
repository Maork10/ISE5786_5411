package renderer;

import java.util.List;
import primitives.Color;
import primitives.Point;
import primitives.Ray;
import scene.Scene;

/**
 * A simple implementation of the ray tracer.
 * Currently, it finds the closest intersection of a ray with the scene geometries
 * and returns the ambient light color if an intersection exists, or the background
 * color otherwise.
 */
class SimpleRayTracer extends RayTracerBase {

    /**
     * Constructor that initializes the simple ray tracer with a given scene.
     *
     * @param scene the 3D scene to render
     */
    public SimpleRayTracer(Scene scene) {
        super(scene);
    }

    @Override
    Color traceRay(Ray ray) {
        // 1. Find all intersections of the ray with the scene geometries
        List<Point> intersections = _scene.geometries.findIntersections(ray);

        // 2. If there are no intersections, return the scene's background color
        if (intersections == null) {
            return _scene.background;
        }

        // 3. Find the closest intersection point to the camera (ray's origin)
        Point closestPoint = ray.findClosestPoint(intersections);

        // 4. Calculate and return the color at that closest point
        return calcColor(closestPoint);
    }

    /**
     * Calculates the color of the scene at a specific intersection point.
     * Currently, it only returns the ambient light's intensity.
     *
     * @param point the intersection point
     * @return the calculated color (ambient light intensity)
     */
    private Color calcColor(Point point) {
        // In this stage, the color calculation is based solely on the ambient light
        return _scene.ambientLight.getIntensity();
    }
}