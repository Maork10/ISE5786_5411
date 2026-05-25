package geometries.api;

import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;

/**
 * The Geometry abstract class serves as the base class for all geometric shapes.
 * It inherits the ability to find intersections from Intersectable.
 * * @author Maor
 */
public abstract class Geometry extends Intersectable {


    /**
     * The emission color of the geometry.
     * Default is black (no emission) to maintain backward compatibility.
     */
    protected Color _emission = Color.BLACK;


    /**
     * Getter for the emission color.
     *
     * @return the emission color of the geometry
     */
    public Color getEmission() {
        return _emission;
    }


    /**
     * Setter for the emission color (Builder pattern style).
     *
     * @param emission the new emission color
     * @return this geometry object for method chaining
     */
    public Geometry setEmission(Color emission) {
        this._emission = emission;
        return this;
    }

    /**
     * Calculates the normal vector to the geometry at a specific point.
     *
     * @param point the point on the geometry surface
     * @return the normal vector
     */


    /**
     * The material of the geometry, determining its interaction with light.
     * Default is a new basic Material to maintain backward compatibility.
     */
    private Material _material = new Material();

    /**
     * Getter for the material.
     *
     * @return the material of the geometry
     */
    public Material getMaterial() { // [cite: 441]
        return _material;
    }

    /**
     * Setter for the material (Builder pattern style).
     *
     * @param material the new material
     * @return this geometry object for method chaining
     */
    public Geometry setMaterial(Material material) {
        this._material = material;
        return this;
    }


    /**
     * Calculates the normal vector to the geometry at a given point.
     *
     * @param point the point on the geometry's surface
     * @return the normal vector at the given point
     */
    public abstract Vector getNormal(Point point);


}