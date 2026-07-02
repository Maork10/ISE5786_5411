package renderer;

import java.util.function.BiFunction;
import primitives.Color;

/**
 * Helper class for calculating Adaptive Super-Sampling recursively.
 */
public class AdaptiveSuperSampling {

    /**
     * Recursively computes the average color of a rectangular region.
     * Prevents duplicate calculations by receiving the colors of the 4 corners from the parent call.
     *
     * @param centerX       the X offset of the current region's center
     * @param centerY       the Y offset of the current region's center
     * @param width         the width of the current region
     * @param height        the height of the current region
     * @param depth         the current recursion depth
     * @param maxDepth      the maximum allowed recursion depth
     * @param cTopL         the pre-calculated color of the top-left corner
     * @param cTopR         the pre-calculated color of the top-right corner
     * @param cBottomL      the pre-calculated color of the bottom-left corner
     * @param cBottomR      the pre-calculated color of the bottom-right corner
     * @param colorProvider a function that takes (offsetX, offsetY) and returns a Color
     * @return the average Color of the region
     */
    public static Color adaptGrid(double centerX, double centerY, double width, double height,
                                  int depth, int maxDepth,
                                  Color cTopL, Color cTopR, Color cBottomL, Color cBottomR,
                                  BiFunction<Double, Double, Color> colorProvider) {

        // Stopping condition: reached max depth OR all 4 corners have same color (no sharp change)
        if (depth == maxDepth || (cTopL.equals(cTopR) && cTopL.equals(cBottomL) && cTopL.equals(cBottomR))) {
            // Return average of 4 corners
            return cTopL.add(cTopR, cBottomL, cBottomR).reduce(4);
        }

        // Calculate dimensions of sub-squares (each square is one quarter of area)
        double halfW = width / 2;
        double halfH = height / 2;
        double qW = width / 4;
        double qH = height / 4;

        // Calculate 5 new points: center of square and midpoints of 4 edges.
        // By doing this, we don't recalculate any of the 4 original corner points!
        Color cTopMid = colorProvider.apply(centerX, centerY + halfH);
        Color cBottomMid = colorProvider.apply(centerX, centerY - halfH);
        Color cLeftMid = colorProvider.apply(centerX - halfW, centerY);
        Color cRightMid = colorProvider.apply(centerX + halfW, centerY);
        Color cCenter = colorProvider.apply(centerX, centerY);

        // Recursive calls for 4 quadrants.
        // Note how we pass to each call the relevant corner points that were already calculated.
        Color topL = adaptGrid(centerX - qW, centerY + qH, halfW, halfH, depth + 1, maxDepth, cTopL, cTopMid, cLeftMid, cCenter, colorProvider);
        Color topR = adaptGrid(centerX + qW, centerY + qH, halfW, halfH, depth + 1, maxDepth, cTopMid, cTopR, cCenter, cRightMid, colorProvider);
        Color bottomL = adaptGrid(centerX - qW, centerY - qH, halfW, halfH, depth + 1, maxDepth, cLeftMid, cCenter, cBottomL, cBottomMid, colorProvider);
        Color bottomR = adaptGrid(centerX + qW, centerY - qH, halfW, halfH, depth + 1, maxDepth, cCenter, cRightMid, cBottomMid, cBottomR, colorProvider);

        // Average 4 quadrants to return the final color of the current square
        return topL.add(topR, bottomL, bottomR).reduce(4);
    }
}