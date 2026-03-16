package primitives;

/**
 * The Point class represents a 3D point in space.
 * It is used as a fundamental geometric primitive in the rendering engine.
 *
 * @author Maor
 */
public class Point {

    /**
     * The coordinates of the point, stored as a Double3 object.
     */
    protected final Double3 _xyz; // שים לב להרשאה ולקידומת הקו התחתון

    /**
     * A constant representing the origin point (0, 0, 0).
     */
    public static final Point ZERO = new Point(Double3.ZERO);

    /**
     * Constructor that accepts three double values for the coordinates.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @param z the z coordinate
     */
    public Point(double x, double y, double z) {
        _xyz = new Double3(x, y, z);
    }

    /**
     * Constructor that accepts a Double3 object.
     *
     * @param xyz the Double3 object containing the coordinates
     */
    public Point(Double3 xyz) {
        _xyz = xyz;
    }

    /**
     * Subtracts a point from this point to create a vector.
     *
     * @param other the second point to subtract from this point
     * @return a new Vector representing the direction and distance from the other point to this point
     */
    public Vector subtract(Point other) {
        return new Vector(this._xyz.subtract(other._xyz));
    }

    /**
     * Adds a vector to this point.
     *
     * @param vector the vector to add
     * @return a new Point representing the translated point
     */
    public Point add(Vector vector) {
        return new Point(this._xyz.add(vector._xyz));
    }

    /**
     * Calculates the squared distance between this point and another point.
     *
     * @param other the second point
     * @return the squared distance between the points
     */
    public double distanceSquared(Point other) {
        double dx = this._xyz._d1() - other._xyz._d1();
        double dy = this._xyz._d2() - other._xyz._d2();
        double dz = this._xyz._d3() - other._xyz._d3();
        return dx * dx + dy * dy + dz * dz;
    }

    /**
     * Calculates the distance between this point and another point.
     *
     * @param other the second point
     * @return the distance between the points
     */
    public double distance(Point other) {
        return Math.sqrt(distanceSquared(other));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Point other = (Point) obj;
        return _xyz.equals(other._xyz);
    }

    @Override
    public String toString() {
        return "Point: " + _xyz;
    }
}