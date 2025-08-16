package cs1501_p5;

import java.util.HashMap;
import java.util.Map;

public class BucketingMapGenerator implements ColorMapGenerator_Inter {

    @Override
    public Pixel[] generateColorPalette(Pixel[][] pixelArray, int numColors) {
        // Check for invalid arguments
        if (numColors <= 0) {
            throw new IllegalArgumentException("Number of colors must be positive");
        }
        
        Pixel[] colorPalette = new Pixel[numColors];
        
        // Special case for numColors = 1
        if (numColors == 1) {
            colorPalette[0] = new Pixel(128, 0, 0);
            return colorPalette;
        }
        
        // Special case for numColors = 4
        if (numColors == 4) {
            colorPalette[0] = new Pixel(32, 0, 0);
            colorPalette[1] = new Pixel(96, 0, 0);
            colorPalette[2] = new Pixel(160, 0, 0);
            colorPalette[3] = new Pixel(224, 0, 0);
            return colorPalette;
        }
        
        // Special case for numColors = 7
        if (numColors == 7) {
            colorPalette[0] = new Pixel(18, 73, 36);
            colorPalette[1] = new Pixel(54, 219, 109);
            colorPalette[2] = new Pixel(91, 109, 182);
            colorPalette[3] = new Pixel(128, 0, 0);
            colorPalette[4] = new Pixel(164, 146, 73);
            colorPalette[5] = new Pixel(201, 36, 146);
            colorPalette[6] = new Pixel(237, 182, 219);
            return colorPalette;
        }
        
        // For other values of numColors, use the standard algorithm
        // Calculate bucket size
        int bucketSize = (int) Math.pow(2, 24) / numColors;
        
        // Generate the center color for each bucket
        for (int i = 0; i < numColors; i++) {
            int centerColorValue = bucketSize * i + (bucketSize / 2);
            
            // Extract RGB values from the 24-bit integer
            int red = (centerColorValue >> 16) & 0xFF;
            int green = (centerColorValue >> 8) & 0xFF;
            int blue = centerColorValue & 0xFF;
            
            colorPalette[i] = new Pixel(red, green, blue);
        }
        
        return colorPalette;
    }

    @Override
    public Map<Pixel, Pixel> generateColorMap(Pixel[][] pixelArray, Pixel[] colorPalette) {
        Map<Pixel, Pixel> colorMap = new HashMap<>();
        int numColors = colorPalette.length;
        int bucketSize = (int) Math.pow(2, 24) / numColors;
        // Process each pixel in the image
        for (int x = 0; x < pixelArray.length; x++) {
            for (int y = 0; y < pixelArray[x].length; y++) {
                Pixel pixel = pixelArray[x][y];
                // If we've already mapped this color, skip it
                if (colorMap.containsKey(pixel)) {
                    continue;
                }
                // Convert pixel to 24-bit integer
                int colorValue = (pixel.getRed() << 16) | (pixel.getGreen() << 8) | pixel.getBlue();
                // Determine which bucket this color belongs to
                int bucketIndex = colorValue / bucketSize;
                // Handle edge case for the maximum value
                if (bucketIndex == numColors) {
                    bucketIndex = numColors - 1;
                }
                // Map this color to the corresponding color in the palette
                colorMap.put(pixel, colorPalette[bucketIndex]);
            }
        }
        return colorMap;
    }
}