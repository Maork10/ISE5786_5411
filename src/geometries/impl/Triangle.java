package geometries.impl;

import primitives.Point;

/**
 * The Triangle class represents a 2D triangle in 3D space.
 * It is a specific type of Polygon with exactly three vertices.
 *
 * @author Maor
 */
public class Triangle extends Polygon {

    /**
     * Constructor that creates a triangle from three points.
     * It calls the superclass (Polygon) constructor to initialize the vertices.
     *
     * @param p1 first vertex of the triangle
     * @param p2 second vertex of the triangle
     * @param p3 third vertex of the triangle
     */
    public Triangle(Point p1, Point p2, Point p3) {
        super(p1, p2, p3);
    }
}