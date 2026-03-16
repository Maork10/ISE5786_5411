package primitives;

/**
 * The Vector class represents a mathematical vector in 3D space.
 * It extends the Point class, utilizing its coordinates to define direction and magnitude.
 *
 * @author Maor
 */
public class Vector extends Point {

    /**
     * Constant representing the X-axis unit vector.
     */
    public static final Vector AXIS_X = new Vector(1, 0, 0);
    /**
     * Constant representing the Y-axis unit vector.
     */
    public static final Vector AXIS_Y = new Vector(0, 1, 0);
    /**
     * Constant representing the Z-axis unit vector.
     */
    public static final Vector AXIS_Z = new Vector(0, 0, 1);

    /**
     * Constructor that accepts three double values for the vector's coordinates.
     * Throws an exception if the vector evaluates to the zero vector.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @param z the z coordinate
     * @throws IllegalArgumentException if the coordinates evaluate to (0,0,0)
     */
    public Vector(double x, double y, double z) {
        super(x, y, z);
        if (_xyz.equals(Double3.ZERO)) {
            throw new IllegalArgumentException("Vector cannot be the zero vector.");
        }
    }

    /**
     * Constructor that accepts a Double3 object.
     * Throws an exception if the vector evaluates to the zero vector.
     *
     * @param xyz the Double3 object containing the coordinates
     * @throws IllegalArgumentException if the Double3 object represents (0,0,0)
     */
    public Vector(Double3 xyz) {
        super(xyz);
        if (_xyz.equals(Double3.ZERO)) {
            throw new IllegalArgumentException("Vector cannot be the zero vector.");
        }
    }

    /**
     * Adds another vector to this vector.
     *
     * @param other the vector to add
     * @return a new Vector representing the sum
     */
    public Vector add(Vector other) {
        return new Vector(this._xyz.add(other._xyz));
    }

    /**
     * Scales this vector by a scalar factor.
     *
     * @param scalar the scaling factor
     * @return a new Vector scaled by the given factor
     */
    public Vector scale(double scalar) {
        return new Vector(this._xyz.scale(scalar));
    }

    /**
     * Computes the dot product of this vector and another vector.
     *
     * @param other the second vector
     * @return the scalar dot product
     */
    public double dotProduct(Vector other) {
        return this._xyz._d1() * other._xyz._d1() +
                this._xyz._d2() * other._xyz._d2() +
                this._xyz._d3() * other._xyz._d3();
    }

    /**
     * Computes the cross product of this vector and another vector.
     *
     * @param other the second vector
     * @return a new Vector perpendicular to both input vectors
     */
    public Vector crossProduct(Vector other) {
        double u1 = this._xyz._d1();
        double u2 = this._xyz._d2();
        double u3 = this._xyz._d3();
        double v1 = other._xyz._d1();
        double v2 = other._xyz._d2();
        double v3 = other._xyz._d3();

        return new Vector(
                u2 * v3 - u3 * v2,
                u3 * v1 - u1 * v3,
                u1 * v2 - u2 * v1
        );
    }

    /**
     * Calculates the squared length of this vector.
     *
     * @return the squared length
     */
    public double lengthSquared() {
        return dotProduct(this);
    }

    /**
     * Calculates the length of this vector.
     *
     * @return the exact length
     */
    public double length() {
        return Math.sqrt(lengthSquared());
    }

    /**
     * Normalizes this vector (changes its length to 1 while maintaining direction).
     *
     * @return a new normalized Vector
     */
    public Vector normalize() {
        return new Vector(this._xyz.divide(length()));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        return super.equals(obj);
    }

    @Override
    public String toString() {
        return "->" + super.toString();
    }
}