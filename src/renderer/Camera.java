package renderer;

import java.util.MissingResourceException;
import primitives.Color;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;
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

    private int _nX = DEFAULT_RESOLUTION;
    private int _nY = DEFAULT_RESOLUTION;

    // --- Rendering Engine Components ---
    /**
     * The image writer responsible for creating the image file
     */
    private ImageWriter _imageWriter;
    /**
     * The ray tracer responsible for calculating pixel colors
     */
    private RayTracerBase _rayTracer;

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

    // ================= Rendering Methods =================

    /**
     * Renders the image by casting a ray for every pixel in the view plane.
     * Loops through all pixels and calculates their color.
     *
     * @return this camera instance (for method chaining)
     */
    public Camera renderImage() {
        for (int i = 0; i < _nY; ++i) {
            for (int j = 0; j < _nX; ++j) {
                castRay(j, i);
            }
        }
        return this;
    }

    /**
     * Helper method to cast a single ray through a specific pixel,
     * trace it, and write the resulting color to the image.
     *
     * @param xIndex the column index of the pixel (X-axis)
     * @param yIndex the row index of the pixel (Y-axis)
     */
    private void castRay(int xIndex, int yIndex) {
        // 1. Construct the ray through the center of the pixel
        Ray ray = constructRay(_nX, _nY, xIndex, yIndex);

        // 2. Trace the ray using the RayTracer to get the calculated color
        Color pixelColor = _rayTracer.traceRay(ray);

        // 3. Write the color to the ImageWriter
        _imageWriter.writePixel(xIndex, yIndex, pixelColor);
    }

    /**
     * Overlays a grid on the rendered image.
     *
     * @param interval the size of each grid square in pixels
     * @param color    the color of the grid lines
     * @return this camera instance (for method chaining)
     */
    public Camera printGrid(int interval, Color color) {
        for (int i = 0; i < _nY; ++i) {
            for (int j = 0; j < _nX; ++j) {
                // If the pixel is on the border of an interval, paint it with the grid color
                if (i % interval == 0 || j % interval == 0) {
                    _imageWriter.writePixel(j, i, color);
                }
            }
        }
        return this;
    }

    /**
     * Delegates the final image writing process to the ImageWriter.
     *
     * @param fileName the name of the file to save the image as
     */
    public void writeToImage(String fileName) {
        _imageWriter.writeToImage(fileName);
    }

    // ================= Original Methods =================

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

        double xJ = (j - (nX - 1) / 2d) * _pixelWidth;
        double yI = -(i - (nY - 1) / 2d) * _pixelHeight;

        if (!isZero(xJ)) {
            pIJ = pIJ.add(_vRight.scale(xJ));
        }
        if (!isZero(yI)) {
            pIJ = pIJ.add(_vUp.scale(yI));
        }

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

    // =======================================================================
    // Builder Class
    // =======================================================================

    /**
     * Builder class for Camera.
     */
    public static class Builder {

        private final Camera _camera;
        private Point _target = null;
        private Vector _to = null;
        private Vector _up = DEFAULT_UP;

        /**
         * Default constructor for the Builder.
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
         * Sets the RayTracer for the camera.
         *
         * @param scene the scene to trace
         * @param type  the type of RayTracer to instantiate
         * @return this builder
         */
        public Builder setRayTracer(Scene scene, RayTracerType type) {
            if (type == RayTracerType.SIMPLE) {
                _camera._rayTracer = new SimpleRayTracer(scene);
            } else {
                throw new IllegalArgumentException("Unsupported RayTracerType");
            }
            return this;
        }

        /**
         * Finalizes the construction of the Camera.
         *
         * @return the fully constructed Camera
         */
        public Camera build() {
            checkResolution(); // Automatically initializes ImageWriter
            checkLocationAndDirection();
            checkViewPlane();

            // Default safe initialization if no ray tracer was provided
            if (_camera._rayTracer == null) {
                setRayTracer(new Scene("test"), RayTracerType.SIMPLE);
            }

            try {
                return (Camera) _camera.clone();
            } catch (CloneNotSupportedException e) {
                return null;
            }
        }

        // ================= Private Helper Methods =================

        /**
         * Checks resolution values and instantiates the ImageWriter.
         */
        private void checkResolution() {
            if (_camera._nX <= 0 || _camera._nY <= 0) {
                throw new IllegalArgumentException("Resolution must be strictly positive");
            }
            // Initialize the ImageWriter based on the checked resolution[cite: 4]
            _camera._imageWriter = new ImageWriter(_camera._nX, _camera._nY);
        }

        private void checkLocationAndDirection() {
            final String className = "Camera";

            if (_camera._p0 == null) {
                throw new MissingResourceException("Missing camera location", className, "p0");
            }
            if (this._to == null && this._target == null) {
                throw new MissingResourceException("Missing camera direction", className, "direction");
            }
            if (this._up == null) {
                throw new MissingResourceException("Missing camera general up vector", className, "up");
            }

            if (this._to == null) {
                if (_camera._p0.equals(this._target)) {
                    throw new IllegalArgumentException("Camera location and target cannot be exactly the same point");
                }
                _camera._vTo = this._target.subtract(_camera._p0).normalize();
            } else {
                _camera._vTo = this._to.normalize();
            }

            try {
                _camera._vRight = _camera._vTo.crossProduct(this._up).normalize();
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Camera 'to' and 'up' direction vectors cannot be parallel");
            }

            _camera._vUp = _camera._vRight.crossProduct(_camera._vTo).normalize();
        }

        private void checkViewPlane() {
            if (_camera._width <= 0 || _camera._height <= 0 || _camera._distance <= 0) {
                throw new IllegalArgumentException("View plane size and distance must be strictly positive");
            }
            _camera._vpCenter = _camera._p0.add(_camera._vTo.scale(_camera._distance));
            _camera._pixelWidth = _camera._width / _camera._nX;
            _camera._pixelHeight = _camera._height / _camera._nY;
        }
    }
}