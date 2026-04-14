package geometries.impl;

import geometries.api.Intersectable;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import primitives.Point;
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
    private final List<Intersectable> geometries = new LinkedList<>();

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
        Collections.addAll(this.geometries, geometries);
    }

    @Override
    public List<Point> findIntersections(Ray ray) {
        List<Point> result = null;

        // Iterate through all geometries using delegation
        for (Intersectable item : geometries) {
            List<Point> itemIntersections = item.findIntersections(ray);

            if (itemIntersections != null) {
                // Lazy initialization: create the list object only when the first intersection is found
                if (result == null) {
                    result = new LinkedList<>();
                }
                // Add all found points to the master list
                result.addAll(itemIntersections);
            }
        }

        // Return null if no intersections were found (not an empty list)
        return result;
    }
}