package renderer;

import java.util.MissingResourceException;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import static primitives.Util.isZero;

/**
 * Camera class representing a virtual camera in a 3D scene.
 * Uses the Builder design pattern for safe and flexible initialization.
 */
public class Camera implements Cloneable {

    // --- Constants ---
    private static final int DEFAULT_RESOLUTION = 1;
    private static final Vector DEFAULT_UP = new Vector(0, 1, 0);

    // --- Camera Orientation ---
    private Point _p0;
    private Vector _vTo;
    private Vector _vUp;
    private Vector _vRight;

    // --- View Plane Configuration ---
    private double _width = 0.0;
    private double _height = 0.0;
    private double _distance = 0.0;

    // Resolution defaults to 1 pixel (a fallback to make debugging easier)
    private int _nX = DEFAULT_RESOLUTION;
    private int _nY = DEFAULT_RESOLUTION;

    // --- Helper Fields (Calculated once to optimize performance) ---
    private Point _vpCenter;
    private double _pixelWidth;
    private double _pixelHeight;

    /**
     * Private default constructor.
     * Prevents direct instantiation from outside, enforcing the use of the Builder.
     */
    private Camera() {
    }

    /**
     * Factory method to create a new Builder for the Camera.
     *
     * @return a new Builder instance
     */
    public static Builder getBuilder() {
        return new Builder();
    }

    /**
     * Constructs a ray passing through the center of a specific pixel on the view plane.
     *
     * @param nX total number of columns
     * @param nY total number of rows
     * @param j  X index of the pixel (column)
     * @param i  Y index of the pixel (row)
     * @return the constructed Ray
     */
    public Ray constructRay(int nX, int nY, int j, int i) {
        Point pIJ = _vpCenter;

        // Calculate the physical offset from the center of the view plane
        double xJ = (j - (nX - 1) / 2d) * _pixelWidth;
        double yI = -(i - (nY - 1) / 2d) * _pixelHeight; // Notice the negative sign for the Y-axis inversion

        // We only move the point if the offset is not zero.
        // This explicitly prevents the "Vector Zero" IllegalArgumentException
        if (!isZero(xJ)) {
            pIJ = pIJ.add(_vRight.scale(xJ));
        }
        if (!isZero(yI)) {
            pIJ = pIJ.add(_vUp.scale(yI));
        }

        // Return a ray starting at the camera (P0) pointing towards the calculated pixel center (pIJ)
        return new Ray(_p0, pIJ.subtract(_p0));
    }

    /**
     * Convenience method to construct a ray using the camera's internal resolution fields.
     *
     * @param column column index
     * @param row    row index
     * @return the constructed Ray
     */
    public Ray constructRay(int column, int row) {
        return constructRay(this._nX, this._nY, column, row);
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    /**
     * Builder class for Camera.
     * Implements the Builder design pattern to construct a Camera object safely.
     */
    public static class Builder {

        private final Camera _camera;

        // Temporary Builder fields to hold direction data before validation
        private Point _target = null;
        private Vector _to = null;
        private Vector _up = DEFAULT_UP;

        /**
         * Default constructor for the Builder.
         * Initializes a new empty Camera object.
         */
        public Builder() {
            this._camera = new Camera();
        }

        public Builder setLocation(Point location) {
            _camera._p0 = location;
            return this;
        }

        public Builder setDirection(Vector to, Vector up) {
            this._to = to;
            this._up = up;
            return this;
        }

        public Builder setDirection(Point target, Vector up) {
            this._target = target;
            this._up = up;
            return this;
        }

        public Builder setDirection(Point target) {
            this._target = target;
            this._up = DEFAULT_UP;
            return this;
        }

        public Builder setVpSize(double width, double height) {
            _camera._width = width;
            _camera._height = height;
            return this;
        }

        public Builder setVpDistance(double distance) {
            _camera._distance = distance;
            return this;
        }

        public Builder setResolution(int nX, int nY) {
            _camera._nX = nX;
            _camera._nY = nY;
            return this;
        }

        /**
         * Finalizes the construction of the Camera.
         * Calls helper methods in a strict order and returns a cloned Camera object.
         *
         * @return the fully constructed Camera
         */
        public Camera build() {
            checkResolution();
            checkLocationAndDirection();
            checkViewPlane();
            try {
                return (Camera) _camera.clone();
            } catch (CloneNotSupportedException e) {
                return null;
            }
        }

        // ================= Private Helper Methods =================

        /**
         * Checks that the resolution values are strictly positive.
         */
        private void checkResolution() {
            if (_camera._nX <= 0 || _camera._nY <= 0) {
                throw new IllegalArgumentException("Resolution must be strictly positive");
            }
        }

        /**
         * Validates the presence of location and direction data.
         * Calculates missing direction vectors, normalizes them, and ensures orthogonality.
         */
        private void checkLocationAndDirection() {
            final String className = "Camera";

            // 1. Check presence
            if (_camera._p0 == null) {
                throw new MissingResourceException("Missing camera location", className, "p0");
            }
            if (this._to == null && this._target == null) {
                throw new MissingResourceException("Missing camera direction", className, "direction");
            }
            if (this._up == null) {
                throw new MissingResourceException("Missing camera general up vector", className, "up");
            }

            // 2. Calculate and Normalize vTo
            if (this._to == null) {
                if (_camera._p0.equals(this._target)) {
                    throw new IllegalArgumentException("Camera location and target cannot be exactly the same point");
                }
                _camera._vTo = this._target.subtract(_camera._p0).normalize();
            } else {
                _camera._vTo = this._to.normalize();
            }

            // 3. Calculate vRight and strictly orthogonal vUp
            try {
                _camera._vRight = _camera._vTo.crossProduct(this._up).normalize();
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Camera 'to' and 'up' direction vectors cannot be parallel");
            }

            // Re-calculate the actual vUp to guarantee it is strictly 90 degrees to both vTo and vRight
            _camera._vUp = _camera._vRight.crossProduct(_camera._vTo).normalize();
        }

        /**
         * Validates the View Plane dimensions and distance.
         * Calculates the helper fields (center point, pixel width, pixel height).
         */
        private void checkViewPlane() {
            // 1. Check bounds
            if (_camera._width <= 0 || _camera._height <= 0 || _camera._distance <= 0) {
                throw new IllegalArgumentException("View plane size and distance must be strictly positive");
            }

            // 2. Calculate Helper Fields for Performance
            _camera._vpCenter = _camera._p0.add(_camera._vTo.scale(_camera._distance));
            _camera._pixelWidth = _camera._width / _camera._nX;
            _camera._pixelHeight = _camera._height / _camera._nY;
        }
    }
}