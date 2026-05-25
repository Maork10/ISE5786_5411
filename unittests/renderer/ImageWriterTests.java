package renderer;

import static java.awt.Color.RED;

import org.junit.jupiter.api.Test;
import primitives.Color;

/**
 * Unit tests for the {@link ImageWriter} class.
 * The goal is to verify the ability to create an image and write pixels to it.
 */
class ImageWriterTests {

    /**
     * The width of the generated image in pixels
     */
    private static final int IMAGE_WIDTH = 800;

    /**
     * The height of the generated image in pixels
     */
    private static final int IMAGE_HEIGHT = 500;

    /**
     * The size of each grid square in pixels
     */
    private static final int SQUARE_SIZE = 50;

    /**
     * The color of the grid lines (e.g., Red)
     */
    private static final Color GRID_COLOR = new Color(RED);//new Color(255, 0, 0);

    /**
     * The background color of the image (e.g., Yellow)
     */
    private static final Color BACKGROUND_COLOR = new Color(255, 255, 0);

    /**
     * Test method for creating a basic image with a grid pattern.
     * <p>
     * This test does not use assertions. Its success is determined by visually
     * inspecting the generated image file in the 'images' directory.
     * </p>
     */
    @Test
    void testImageWriter() {
        ImageWriter imageWriter = new ImageWriter(IMAGE_WIDTH, IMAGE_HEIGHT);

        // Loop through all pixels in the image resolution
        for (int i = 0; i < IMAGE_HEIGHT; ++i) {
            for (int j = 0; j < IMAGE_WIDTH; ++j) {

                // Determine if the current pixel is on a grid line.
                // A pixel is on a grid line if its X (j) or Y (i) index is a multiple of the square size.
                boolean isGridLine = (i % SQUARE_SIZE == 0) || (j % SQUARE_SIZE == 0);

                // Select the appropriate color using a ternary operator to avoid code duplication (DRY)
                Color pixelColor = isGridLine ? GRID_COLOR : BACKGROUND_COLOR;

                // Write the chosen color to the pixel
                imageWriter.writePixel(j, i, pixelColor);
            }
        }

        // Export the buffered image to a PNG file
        imageWriter.writeToImage("test_image");
    }
}