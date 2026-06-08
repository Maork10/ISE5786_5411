package renderer;

import java.util.List;
import lighting.LightSource;
import primitives.Color;
import primitives.Double3;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;
import static geometries.api.Intersectable.Intersection;

/**
 * A simple implementation of the RayTracerBase class.
 * Traces rays through the scene and calculates the color of the intersected points.
 * * @author Maor
 */
public class SimpleRayTracer extends RayTracerBase {

    private static final double DELTA = 0.1;

    private static final int MAX_CALC_COLOR_LEVEL = 10;
    private static final double MIN_CALC_COLOR_K = 0.001;
    private static final Double3 INITIAL_K = Double3.ONE;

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
        return calcColor(closestIntersection, ray.direction());
    }

    /**
     * Calculates the color of a given intersection. This is the wrapper method
     * that adds the ambient light only once to avoid over-exposure.
     *
     * @param intersection the intersection point and its associated geometry
     * @param v            the direction vector of the ray that hit the geometry
     * @return the calculated color
     */
    private Color calcColor(Intersection intersection, Vector v) {
        // Step 1: Preprocess the geometric data. If invalid (tangent), return black.
        if (!preprocessIntersection(intersection, v)) {
            return Color.BLACK;
        }

        // Step 2: Calculate the color recursively starting from the maximum level
        Color color = calcColor(intersection, MAX_CALC_COLOR_LEVEL, INITIAL_K);

        // Step 3: Add Ambient Light only once at the base level
        return color.add(_scene.ambientLight.getIntensity().scale(intersection.material.kA));
    }

    /**
     * Recursive method to calculate the color including global effects.
     *
     * @param intersection the preprocessed intersection data
     * @param level        the current recursion level
     * @param k            the cumulative attenuation factor
     * @return the calculated color
     */
    private Color calcColor(Intersection intersection, int level, Double3 k) {
        Color color = calcLocalEffects(intersection, k).add(intersection.geometry.getEmission());
        return 1 == level ? color : color.add(calcGlobalEffects(intersection, level, k));
    }

    /**
     * Calculates the global effects (reflection and refraction/transparency) at a given intersection.
     *
     * @param intersection the preprocessed intersection data
     * @param level        the current recursion level
     * @param k            the cumulative attenuation factor
     * @return the color resulting from global effects
     */
    private Color calcGlobalEffects(Intersection intersection, int level, Double3 k) {
        Color color = Color.BLACK;

        Ray reflectionRay = constructReflectionRay(intersection);
        Color reflectionColor = calcGlobalEffect(reflectionRay, level, k, intersection.material.kR);

        Ray transparencyRay = constructTransparencyRay(intersection);
        Color transparencyColor = calcGlobalEffect(transparencyRay, level, k, intersection.material.kT);

        return color.add(reflectionColor, transparencyColor);
    }

    /**
     * Calculates a single global effect (either reflection or transparency).
     *
     * @param ray   the secondary ray (reflection or transparency)
     * @param level the current recursion level
     * @param k     the cumulative attenuation factor
     * @param kx    the attenuation factor of the specific effect (kR or kT)
     * @return the calculated color for the effect
     */
    private Color calcGlobalEffect(Ray ray, int level, Double3 k, Double3 kx) {
        Double3 kkx = k.product(kx);
        if (kkx.isLowerThan(MIN_CALC_COLOR_K)) {
            return Color.BLACK;
        }

        var intersections = _scene.geometries.calcIntersections(ray);
        if (intersections == null) {
            return _scene.background.scale(kx);
        }

        Intersection closest = ray.findClosestIntersection(intersections);

        // Preprocess the new intersection with the secondary ray's direction
        if (!preprocessIntersection(closest, ray.direction())) {
            return Color.BLACK;
        }

        return calcColor(closest, level - 1, kkx).scale(kx);
    }

    /**
     * Constructs a reflection ray.
     * Formula: r = v - 2 * (v dot n) * n
     *
     * @param intersection the preprocessed intersection data
     * @return the reflection ray
     */
    private Ray constructReflectionRay(Intersection intersection) {
        double vn = intersection.v.dotProduct(intersection.normal);
        if (primitives.Util.isZero(vn)) {
            return new Ray(intersection.point, intersection.v, intersection.normal);
        }
        Vector r = intersection.v.subtract(intersection.normal.scale(2 * vn));
        return new Ray(intersection.point, r, intersection.normal);
    }

    /**
     * Constructs a transparency/refraction ray.
     * The ray continues in the same direction.
     *
     * @param intersection the preprocessed intersection data
     * @return the transparency ray
     */
    private Ray constructTransparencyRay(Intersection intersection) {
        return new Ray(intersection.point, intersection.v, intersection.normal);
    }

    private Color calcLocalEffects(Intersection intersection, Double3 k) {
        Color color = Color.BLACK;

        for (LightSource lightSource : _scene.lights) {
            if (preprocessLightSource(intersection, lightSource)) {

                // CRITICAL: Ensure you are calling transparency() here, NOT unshaded()
                Double3 ktr = transparency(intersection, lightSource);

                // Ensure ktr is used to scale the intensity
                if (ktr.product(k).isGreaterThan(MIN_CALC_COLOR_K)) {
                    Color lightIntensity = lightSource.getIntensity(intersection.point).scale(ktr);

                    color = color.add(
                            lightIntensity.scale(calcDiffuse(intersection).add(calcSpecular(intersection)))
                    );
                }
            }
        }
        return color;
    }

    /**
     * Calculates the diffuse reflection factor.
     * Formula: kD * |l dot normal|
     *
     * @param intersection the preprocessed intersection data
     * @return the diffuse reflection factor as a Double3
     */
    private Double3 calcDiffuse(Intersection intersection) {
        // Note: intersection.ln holds the dot product of l and normal
        double absDotProduct = Math.abs(intersection.ln);
        return intersection.material.kD.scale(absDotProduct);
    }

    /**
     * Calculates the specular reflection factor.
     * Formula: kS * (max(0, -v dot r))^nShininess
     *
     * @param intersection the preprocessed intersection data
     * @return the specular reflection factor as a Double3
     */
    private Double3 calcSpecular(Intersection intersection) {
        // Step 1: Calculate the reflection vector (r)
        // Formula: r = l - 2 * (l dot n) * n
        Vector projection = intersection.normal.scale(2 * intersection.ln);
        Vector r = intersection.l.subtract(projection).normalize();

        // Step 2: Calculate the cosine of the angle between -v and r
        double minusVDotR = primitives.Util.alignZero(intersection.v.scale(-1).dotProduct(r));

        // If the reflection is pointing away from the camera, there is no specular reflection
        if (minusVDotR <= 0) {
            return Double3.ZERO;
        }

        // Step 3: Apply the shininess exponent
        double factor = Math.pow(minusVDotR, intersection.material.nShininess);

        // Step 4: Scale by the material's specular coefficient
        return intersection.material.kS.scale(factor);
    }

    /**
     * Checks if a point is unshaded by other objects in the scene.
     *
     * @param intersection the intersection point (contains cached data like normal, light, and l)
     * @return true if the point is unshaded, false if it is shaded
     */
    private boolean unshaded(Intersection intersection) {
        // Shadow ray is in the opposite direction to the light ray
        Vector lightDirection = intersection.l.scale(-1);

        // Create the shadow ray using the new constructor that shifts the head by DELTA
        Ray shadowRay = new Ray(intersection.point, lightDirection, intersection.normal);

        // Find intersections with the shadow ray
        List<Intersection> intersections = _scene.geometries.calcIntersections(shadowRay);

        // If there are no intersections, the point is definitely unshaded
        if (intersections == null) {
            return true;
        }

        // Get the distance from the point to the light source
        double lightDistance = intersection.light.getDistance(intersection.point);

        // Check if any intersection is closer than the light source
        for (Intersection geo : intersections) {
            // If the distance to the intersection is less than the distance to the light
            if (primitives.Util.alignZero(geo.point.distance(intersection.point) - lightDistance) <= 0) {
                // Temporary check for Part 2: Only opaque objects cast a shadow
                if (geo.material.kT.isLowerThan(MIN_CALC_COLOR_K)) {
                    return false; // The point is shaded
                }
            }
        }

        return true;
    }


    private Double3 transparency(Intersection intersection, LightSource lightSource) {
        Vector lightDirection = intersection.l.scale(-1);
        Ray shadowRay = new Ray(intersection.point, lightDirection, intersection.normal);

        double lightDistance = lightSource.getDistance(intersection.point);
        var intersections = _scene.geometries.calcIntersections(shadowRay);

        if (intersections == null) return Double3.ONE;

        Double3 ktr = Double3.ONE;
        for (Intersection geo : intersections) {

            // Only consider objects between the point and the light
            if (primitives.Util.alignZero(geo.point.distance(intersection.point) - lightDistance) <= 0) {
                // IMPORTANT: Accumulate the transparency factor of the geometry
                ktr = ktr.product(geo.material.kT);

                // Early exit if the object is too opaque
                if (ktr.isLowerThan(MIN_CALC_COLOR_K)) return Double3.ZERO;
            }
        }
        return ktr;
    }
}