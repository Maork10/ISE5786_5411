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

    // --- Camera Orientation ---
    private Point p0;
    private Vector vTo;
    private Vector vUp;
    private Vector vRight;

    // --- View Plane Configuration ---
    private double width = 0.0;
    private double height = 0.0;
    private double distance = 0.0;

    // Resolution defaults to 1 pixel (a fallback to make debugging easier) [cite: 42, 271]
    private int nX = 1;
    private int nY = 1;

    // --- Helper Fields (Calculated once to optimize performance) ---
    private Point vpCenter;
    private double pixelWidth;
    private double pixelHeight;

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
        Point pIJ = vpCenter;

        // Calculate the physical offset from the center of the view plane [cite: 355-356]
        double xJ = (j - (nX - 1) / 2d) * pixelWidth;
        double yI = -(i - (nY - 1) / 2d) * pixelHeight; // Notice the negative sign for the Y-axis inversion

        // We only move the point if the offset is not zero.
        // This explicitly prevents the "Vector Zero" IllegalArgumentException
        if (!isZero(xJ)) {
            pIJ = pIJ.add(vRight.scale(xJ));
        }
        if (!isZero(yI)) {
            pIJ = pIJ.add(vUp.scale(yI));
        }

        // Return a ray starting at the camera (P0) pointing towards the calculated pixel center (pIJ)
        return new Ray(p0, pIJ.subtract(p0));
    }

    /**
     * Convenience method to construct a ray using the camera's internal resolution fields.
     *
     * @param column column index
     * @param row    row index
     * @return the constructed Ray
     */
    public Ray constructRay(int column, int row) {
        return constructRay(this.nX, this.nY, column, row);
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
        private final Camera camera;

        // Temporary Builder fields to hold direction data before validation [cite: 64]
        private Point target = null;
        private Vector to = null;
        private Vector up = new Vector(0, 1, 0); // General up vector, initialized to Y-axis by default

        /**
         * Default constructor for the Builder.
         * Initializes a new empty Camera object.
         */
        public Builder() {
            this.camera = new Camera();
        }

        public Builder setLocation(Point location) {
            camera.p0 = location;
            return this;
        }

        public Builder setDirection(Vector to, Vector up) {
            this.to = to;
            this.up = up;
            return this;
        }

        public Builder setDirection(Point target, Vector up) {
            this.target = target;
            this.up = up;
            return this;
        }

        public Builder setDirection(Point target) {
            this.target = target;
            this.up = new Vector(0, 1, 0); // Re-initialize to default Y axis if using this overload
            return this;
        }

        public Builder setVpSize(double width, double height) {
            camera.width = width;
            camera.height = height;
            return this;
        }

        public Builder setVpDistance(double distance) {
            camera.distance = distance;
            return this;
        }

        public Builder setResolution(int nX, int nY) {
            camera.nX = nX;
            camera.nY = nY;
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
                return (Camera) camera.clone();
            } catch (CloneNotSupportedException e) {
                return null;
            }
        }

        // ================= Private Helper Methods =================

        /**
         * Checks that the resolution values are strictly positive.
         */
        private void checkResolution() {
            if (camera.nX <= 0 || camera.nY <= 0) {
                throw new IllegalArgumentException("Resolution must be strictly positive");
            }
        }

        /**
         * Validates the presence of location and direction data.
         * Calculates missing direction vectors, normalizes them, and ensures orthogonality.
         */
        private void checkLocationAndDirection() {
            final String className = "Camera";

            // 1. Check presence [cite: 77]
            if (camera.p0 == null) {
                throw new MissingResourceException("Missing camera location", className, "p0");
            }
            if (this.to == null && this.target == null) {
                throw new MissingResourceException("Missing camera direction", className, "direction");
            }
            if (this.up == null) {
                throw new MissingResourceException("Missing camera general up vector", className, "up");
            }

            // 2. Calculate and Normalize vTo [cite: 77]
            if (this.to == null) {
                if (camera.p0.equals(this.target)) {
                    throw new IllegalArgumentException("Camera location and target cannot be exactly the same point");
                }
                camera.vTo = this.target.subtract(camera.p0).normalize();
            } else {
                camera.vTo = this.to.normalize();
            }

            // 3. Calculate vRight and strictly orthogonal vUp [cite: 77]
            try {
                // If 'to' and 'up' are parallel, crossProduct will throw an exception. We catch it and throw a clearer one.
                camera.vRight = camera.vTo.crossProduct(this.up).normalize();
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Camera 'to' and 'up' direction vectors cannot be parallel");
            }

            // Re-calculate the actual vUp to guarantee it is strictly 90 degrees to both vTo and vRight [cite: 77]
            camera.vUp = camera.vRight.crossProduct(camera.vTo).normalize();
        }

        /**
         * Validates the View Plane dimensions and distance.
         * Calculates the helper fields (center point, pixel width, pixel height).
         */
        private void checkViewPlane() {
            // 1. Check bounds
            if (camera.width <= 0 || camera.height <= 0 || camera.distance <= 0) {
                throw new IllegalArgumentException("View plane size and distance must be strictly positive");
            }

            // 2. Calculate Helper Fields for Performance
            camera.vpCenter = camera.p0.add(camera.vTo.scale(camera.distance));
            camera.pixelWidth = camera.width / camera.nX;
            camera.pixelHeight = camera.height / camera.nY;
        }
    }
}