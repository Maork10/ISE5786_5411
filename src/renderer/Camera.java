package renderer;

import java.util.LinkedList;
import java.util.List;
import java.util.MissingResourceException;
import java.util.stream.IntStream;
import primitives.*;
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


    // Super-sampling parameters
    private int antiAliasingFactor = 1; // 1 means no Anti-aliasing (1x1 ray)
    private int dofFactor = 1;          // 1 means no Depth of Field (1x1 ray)
    private double apertureSize = 0d;   // 0 means pinhole camera (no DOF)
    private double focalDistance = 100d;// Distance to the focal plane
    private boolean useJitter = true;   // Bonus 3: Jittered sampling


    // Multi-threading parameters
    private int threadsCount = 0; // 0 means multi-threading is off
    private static final int SPARE_THREADS = 2; // Reserve cores for the OS/JVM
    private double printInterval = 0; // 0 means no printing
    private PixelManager pixelManager;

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

    private boolean useAdaptive = false;
    private int adaptiveMaxDepth = 3; // 3 means 5x5 equivalent. 4 means 9x9 equivalent.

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
     * Renders the image using the configured multi-threading level.
     *
     * @return this camera instance (for method chaining)
     */
    public Camera renderImage() {
        // Initialize the pixel manager
        pixelManager = new PixelManager(_nY, _nX, printInterval);

        switch (threadsCount) {
            case 0: // No threads
                renderImageNoThreads();
                break;
            case -1: // Java Parallel Streams
                renderImageStream();
                break;
            default: // Raw threads (threadsCount > 0)
                renderImageRawThreads();
                break;
        }

        return this;
    }

    private void castRay(int j, int i) {
        Color pixelColor = Color.BLACK;


        double rY = _height / _nY;
        double rX = _width / _nX;
        double yI = -(i - (_nY - 1) / 2d) * rY;
        double xJ = (j - (_nX - 1) / 2d) * rX;

        Point pIJ = _vpCenter;
        if (!primitives.Util.isZero(xJ)) pIJ = pIJ.add(_vRight.scale(xJ));
        if (!primitives.Util.isZero(yI)) pIJ = pIJ.add(_vUp.scale(yI));


        if (useAdaptive) {

            java.util.function.BiFunction<Double, Double, Color> colorProvider;


            if (dofFactor > 1 && apertureSize > 0) {


                Vector dir = pIJ.subtract(_p0).normalize();
                double t = focalDistance / _vTo.dotProduct(dir);
                Point focalPoint = _p0.add(dir.scale(t));


                colorProvider = (dx, dy) -> {
                    Point pStart = _p0;
                    if (!primitives.Util.isZero(dx)) pStart = pStart.add(_vRight.scale(dx));
                    if (!primitives.Util.isZero(dy)) pStart = pStart.add(_vUp.scale(dy));
                    return _rayTracer.traceRay(new Ray(pStart, focalPoint.subtract(pStart)));
                };


                double halfAperture = apertureSize / 2;
                pixelColor = AdaptiveSuperSampling.adaptGrid(0, 0, apertureSize, apertureSize, 1, adaptiveMaxDepth,
                        colorProvider.apply(-halfAperture, halfAperture),  // Top-Left
                        colorProvider.apply(halfAperture, halfAperture),   // Top-Right
                        colorProvider.apply(-halfAperture, -halfAperture), // Bottom-Left
                        colorProvider.apply(halfAperture, -halfAperture),  // Bottom-Right
                        colorProvider);

            } else {

                final Point finalPIJ = pIJ;
                colorProvider = (dx, dy) -> {
                    Point pSample = finalPIJ;
                    if (!primitives.Util.isZero(dx)) pSample = pSample.add(_vRight.scale(dx));
                    if (!primitives.Util.isZero(dy)) pSample = pSample.add(_vUp.scale(dy));
                    return _rayTracer.traceRay(new Ray(_p0, pSample.subtract(_p0)));
                };


                double halfRX = rX / 2;
                double halfRY = rY / 2;
                pixelColor = AdaptiveSuperSampling.adaptGrid(0, 0, rX, rY, 1, adaptiveMaxDepth,
                        colorProvider.apply(-halfRX, halfRY),  // Top-Left
                        colorProvider.apply(halfRX, halfRY),   // Top-Right
                        colorProvider.apply(-halfRX, -halfRY), // Bottom-Left
                        colorProvider.apply(halfRX, -halfRY),  // Bottom-Right
                        colorProvider);
            }

        } else {


            if (antiAliasingFactor == 1 && dofFactor == 1) {

                Ray ray = constructRay(_nX, _nY, j, i);
                pixelColor = _rayTracer.traceRay(ray);
            } else {

                List<Ray> rays = constructRaysThroughPixel(j, i);
                for (Ray ray : rays) {
                    pixelColor = pixelColor.add(_rayTracer.traceRay(ray));
                }
                pixelColor = pixelColor.reduce(rays.size());
            }
        }


        _imageWriter.writePixel(j, i, pixelColor);

        if (pixelManager != null) {
            pixelManager.pixelDone();
        }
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

    /**
     * Constructs a beam of rays through a specific pixel.
     *
     * @param j pixel X coordinate
     * @param i pixel Y coordinate
     * @return a List of Rays to be traced
     */
    public List<Ray> constructRaysThroughPixel(int j, int i) {
        List<Ray> rays = new java.util.LinkedList<>();

        double rY = _height / _nY;
        double rX = _width / _nX;
        double yI = -(i - (_nY - 1) / 2d) * rY;
        double xJ = (j - (_nX - 1) / 2d) * rX;

        Point pIJ = _vpCenter;
        if (!primitives.Util.isZero(xJ)) pIJ = pIJ.add(_vRight.scale(xJ));
        if (!primitives.Util.isZero(yI)) pIJ = pIJ.add(_vUp.scale(yI));


        // 2. Depth of Field (DoF) mode
        if (apertureSize > 0 && dofFactor > 1) {
            Vector dir = pIJ.subtract(_p0).normalize();
            double t = focalDistance / _vTo.dotProduct(dir);
            Point focalPoint = _p0.add(dir.scale(t));

            Blackboard blackboard = new Blackboard()
                    .setSize(apertureSize)
                    .setResolution(dofFactor)
                    .setCircle(true)
                    .setUseJitter(useJitter);

            for (Point2D offset : blackboard.generatePoints()) {
                Point pStart = _p0;
                if (!primitives.Util.isZero(offset.x)) pStart = pStart.add(_vRight.scale(offset.x));
                if (!primitives.Util.isZero(offset.y)) pStart = pStart.add(_vUp.scale(offset.y));

                rays.add(new Ray(pStart, focalPoint.subtract(pStart)));
            }
        }
        // 3. Anti-Aliasing (AA) mode
        else {
            Blackboard blackboard = new Blackboard()
                    .setSize(rX)
                    .setResolution(antiAliasingFactor)
                    .setCircle(false)
                    .setUseJitter(useJitter);

            for (Point2D offset : blackboard.generatePoints()) {
                Point pSample = pIJ;
                if (!primitives.Util.isZero(offset.x)) pSample = pSample.add(_vRight.scale(offset.x));
                if (!primitives.Util.isZero(offset.y)) pSample = pSample.add(_vUp.scale(offset.y));

                rays.add(new Ray(_p0, pSample.subtract(_p0)));
            }
        }

        return rays;
    }


    /**
     * Render image without multi-threading.
     */
    private void renderImageNoThreads() {
        for (int i = 0; i < _nY; ++i) {
            for (int j = 0; j < _nX; ++j) {
                castRay(j, i);
            }
        }
    }

    /**
     * Render image using multi-threading by parallel streaming.
     */
    private void renderImageStream() {
        IntStream.range(0, _nY).parallel().forEach(i ->
                IntStream.range(0, _nX).parallel().forEach(j ->
                        castRay(j, i)
                )
        );
    }

    /**
     * Render image using multi-threading by creating raw threads.
     */
    private void renderImageRawThreads() {
        var threads = new LinkedList<Thread>();
        int threadsToCreate = threadsCount;

        while (threadsToCreate-- > 0) {
            threads.add(new Thread(() -> {
                PixelManager.Pixel pixel;
                while ((pixel = pixelManager.nextPixel()) != null) {
                    castRay(pixel.col(), pixel.row());
                }
            }));
        }


        for (var thread : threads) thread.start();


        try {
            for (var thread : threads) thread.join();
        } catch (InterruptedException ignored) {
        }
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


        // Super-sampling parameters
        private int antiAliasingFactor = 1; // 1 means no Anti-aliasing (1x1 ray)
        private int dofFactor = 1;          // 1 means no Depth of Field (1x1 ray)
        private double apertureSize = 0d;   // 0 means pinhole camera (no DOF)
        private double focalDistance = 100d;// Distance to the focal plane
        private boolean useJitter = true;   // Bonus 3: Jittered sampling


        // Multi-threading parameters
        private int threadsCount = 0; // 0 means multi-threading is off
        private static final int SPARE_THREADS = 2; // Reserve cores for the OS/JVM
        private double printInterval = 0; // 0 means no printing
        private PixelManager pixelManager;


        private boolean useAdaptive = false;
        private int adaptiveMaxDepth = 3; // 3 means 5x5 equivalent. 4 means 9x9 equivalent.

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
         * Sets the Anti-Aliasing factor (resolution of the pixel grid).
         *
         * @param factor the N in an NxN grid (e.g., 9 for 81 rays). 1 turns it off.
         */
        public Builder setAntiAliasingFactor(int factor) {
            this.antiAliasingFactor = Math.max(1, factor);
            return this;
        }

        /**
         * Sets the Depth of Field parameters.
         *
         * @param apertureSize  the diameter of the camera lens opening (0 turns DOF off).
         * @param focalDistance the distance from the camera to the focal plane.
         * @param factor        the N in an NxN grid for the aperture.
         */
        public Builder setDepthOfField(double apertureSize, double focalDistance, int factor) {
            this.apertureSize = Math.max(0, apertureSize);
            this.focalDistance = Math.max(0.1, focalDistance);
            this.dofFactor = Math.max(1, factor);
            return this;
        }

        /**
         * Enables or disables Jittered sampling.
         */
        public Builder setUseJitter(boolean useJitter) {
            this.useJitter = useJitter;
            return this;
        }


        /**
         * Sets the multithreading level.
         * 0 = no multithreading (default)
         * -1 = parallel stream processing
         * -2 = use all available logical cores minus SPARE_THREADS
         * >0 = exact number of threads
         */
        public Builder setMultithreading(int threads) {
            if (threads < -2)
                throw new IllegalArgumentException("Multithreading parameter must be -2 or higher");

            if (threads == -2) {
                int cores = Runtime.getRuntime().availableProcessors() - SPARE_THREADS;
                this.threadsCount = Math.max(1, cores); // At least 1 core
            } else {
                this.threadsCount = threads;
            }
            return this;
        }

        /**
         * Sets the debug printing interval in seconds.
         */
        public Builder setDebugPrint(double interval) {
            if (interval < 0)
                throw new IllegalArgumentException("Interval parameter must be non-negative");
            this.printInterval = interval;
            return this;
        }


        /**
         * Enables and configures Adaptive Super-Sampling (ASS).
         *
         * @param enable   true to turn ON adaptive sampling
         * @param maxDepth the maximum recursion depth (e.g., 3 or 4)
         */
        public Builder setAdaptive(boolean enable, int maxDepth) {
            this.useAdaptive = enable;
            this.adaptiveMaxDepth = Math.max(1, maxDepth);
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

            _camera.antiAliasingFactor = this.antiAliasingFactor;
            _camera.dofFactor = this.dofFactor;
            _camera.apertureSize = this.apertureSize;
            _camera.focalDistance = this.focalDistance;
            _camera.useJitter = this.useJitter;


            _camera.threadsCount = this.threadsCount;
            _camera.printInterval = this.printInterval;

            _camera.useAdaptive = this.useAdaptive;
            _camera.adaptiveMaxDepth = this.adaptiveMaxDepth;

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