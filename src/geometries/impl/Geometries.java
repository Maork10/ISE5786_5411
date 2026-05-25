package geometries.impl;

import geometries.api.Intersectable;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import primitives.Ray;

/**
 * Composite class to manage a collection of intersectable geometries.
 * Implements the Composite Design Pattern.
 * * @author Maor
 */
public class Geometries extends Intersectable {
    /**
     * The collection of geometries.
     * Initialized at definition according to requirements[cite: 68].
     */
    private final List<Intersectable> _geometries = new LinkedList<>();

    /**
     * Default constructor creating an empty collection.
     */
    public Geometries() {
    }

    /**
     * Constructor receiving a list of geometries to add.
     * Uses the add method to maintain the DRY principle[cite: 69, 71].
     * * @param geometries variable amount of geometries
     */
    public Geometries(Intersectable... geometries) {
        add(geometries);
    }

    /**
     * Adds geometries to the collection.
     * Uses a for-each loop and Java's addAll where applicable[cite: 70, 72].
     * * @param geometries variable amount of geometries to add
     */
    public void add(Intersectable... geometries) {
        Collections.addAll(this._geometries, geometries);
    }

    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        List<Intersection> result = null;

        for (Intersectable geometry : _geometries) {
            List<Intersection> geoIntersections = geometry.calcIntersections(ray);

            if (geoIntersections != null) {
                if (result == null) {
                    result = new java.util.LinkedList<>(geoIntersections);
                } else {
                    result.addAll(geoIntersections);
                }
            }
        }
        return result;
    }
}