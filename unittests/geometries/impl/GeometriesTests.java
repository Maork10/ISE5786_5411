package geometries.impl;

import java.util.List;
import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for class {@link Geometries}.
 * Tests the Composite design pattern implementation for shape collections.
 */
class GeometriesTests {

    /**
     * Test method for {@link Geometries#findIntersections(Ray)}.
     */
    @Test
    void testFindIntersections() {
        // Arrange
        // Create the shapes for our testing environment
        Plane plane = new Plane(new Point(0, 0, 0), new Vector(0, 0, 1));
        Sphere sphere = new Sphere(new Point(0, 0, 2), 1d); // Sphere covers Z from 1 to 3
        Triangle triangle = new Triangle(
                new Point(1, -1, 4),
                new Point(-1, -1, 4),
                new Point(0, 1, 4)
        );

        // Create the composite collection and an empty collection for BVA
        Geometries geometries = new Geometries(plane, sphere, triangle);

        String errorMessage = "ERROR: Wrong number of intersection points collected";

        // ============ Equivalence Partitions Tests ==============

        // TC01: Some geometries are intersected (EP) [cite: 74]
        // Ray starts at Z = 0.5 pointing UP. It starts *after* the plane (misses it),
        // but hits the sphere (2 points) and the triangle (1 point). Total: 3 points.
        List<Point> result01 = geometries.findIntersections(
                new Ray(new Point(0, 0, 0.5), new Vector(0, 0, 1)));
        assertNotNull(result01, errorMessage);
        assertEquals(3, result01.size(), errorMessage);

        // =============== Boundary Values Tests ==================

        // TC11: Empty collection of geometries (BVA)
        // A ray shot into an empty list should return null
        assertNull(new Geometries().findIntersections(new Ray(new Point(0, 0, -1), new Vector(0, 0, 1))), errorMessage);

        // TC12: No geometries are intersected (BVA) [cite: 75]
        // Ray starts below the plane and points DOWN, away from everything.
        assertNull(geometries.findIntersections(new Ray(new Point(0, 0, -1), new Vector(0, 0, -1))), errorMessage);

        // TC13: Only one geometry is intersected (BVA) [cite: 75]
        // Ray starts at Z = 3.5 pointing UP. It starts after the plane and sphere, hitting only the triangle.
        List<Point> result13 = geometries.findIntersections(new Ray(new Point(0, 0, 3.5), new Vector(0, 0, 1)));
        assertNotNull(result13, errorMessage);
        assertEquals(1, result13.size(), errorMessage);

        // TC14: All geometries are intersected (BVA) [cite: 75]
        // Ray starts at Z = -1 pointing UP. Hits plane (1), sphere (2), and triangle (1). Total: 4 points.
        List<Point> result14 = geometries.findIntersections(new Ray(new Point(0, 0, -1), new Vector(0, 0, 1)));
        assertNotNull(result14, errorMessage);
        assertEquals(4, result14.size(), errorMessage);
    }
}