package renderer;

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
     * Calculates the color of a given intersection.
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

        // Step 2: Base Color = Ambient Light (scaled by Material's kA) + Geometry's Emission
        Color baseColor = _scene.ambientLight.getIntensity()
                .scale(intersection.material.kA)
                .add(intersection.geometry.getEmission());

        // Step 3: Add the local lighting effects (Diffuse + Specular) from all light sources
        return baseColor.add(calcLocalEffects(intersection));
    }


    /**
     * Calculates the local lighting effects (diffuse and specular) from all light sources.
     *
     * @param intersection the preprocessed intersection data
     * @return the combined color from all external light sources
     */
    private Color calcLocalEffects(Intersection intersection) {
        // We start with Black because the emission was already added in calcColor
        Color color = Color.BLACK;

        for (LightSource lightSource : _scene.lights) {
            // Check if the light source illuminates the correct side of the surface
            if (preprocessLightSource(intersection, lightSource)) {

                // Fetch the light intensity reaching this point
                Color lightIntensity = lightSource.getIntensity(intersection.point);

                // Calculate and add Diffuse and Specular reflection factors
                color = color.add(
                        lightIntensity.scale(
                                calcDiffuse(intersection).add(calcSpecular(intersection))
                        )
                );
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
        // Note: l is pointing TOWARDS the point, so we need to adjust standard formulas carefully,
        // or just use the standard reflection formula.

        // Since 'intersection.ln' is already calculated as l dot n:
        Vector projection = intersection.normal.scale(2 * intersection.ln);
        Vector r = intersection.l.subtract(projection).normalize();

        // Step 2: Calculate the cosine of the angle between -v and r
        // -v is the vector from the point towards the camera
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
}