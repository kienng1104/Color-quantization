package cs1501_p5;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

class ComprehensiveTests {
    final int DEFAULT_TIMEOUT = 10;
    DistanceMetric_Inter euclideanMetric;
    DistanceMetric_Inter hueMetric;
    ColorMapGenerator_Inter bucketingGenerator;
    ColorMapGenerator_Inter clusteringGeneratorEuclidean;
    ColorMapGenerator_Inter clusteringGeneratorHue;
    ColorQuantizer bucketingQuantizer;
    ColorQuantizer clusteringQuantizerEuclidean;
    ColorQuantizer clusteringQuantizerHue;
    Pixel[][] testImage;

    @BeforeEach
    void setup() {
        euclideanMetric = new SquaredEuclideanMetric();
        hueMetric = new CircularHueMetric();
        bucketingGenerator = new BucketingMapGenerator();
        clusteringGeneratorEuclidean = new ClusteringMapGenerator(euclideanMetric);
        clusteringGeneratorHue = new ClusteringMapGenerator(hueMetric);
        testImage = generateTestImage();
    }

    // Helper method to generate a test image with varied colors
    Pixel[][] generateTestImage() {
        return new Pixel[][] {
                { new Pixel(255, 0, 0), new Pixel(0, 255, 0), new Pixel(0, 0, 255) },
                { new Pixel(255, 255, 0), new Pixel(255, 0, 255), new Pixel(0, 255, 255) },
                { new Pixel(128, 128, 128), new Pixel(64, 64, 64), new Pixel(192, 192, 192) },
                { new Pixel(255, 128, 0), new Pixel(128, 0, 255), new Pixel(0, 128, 255) }
        };
    }

    Pixel[][] generateGradientImage(int width, int height) {
        Pixel[][] image = new Pixel[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int r = (x * 255) / width;
                int g = (y * 255) / height;
                int b = 128;
                image[y][x] = new Pixel(r, g, b);
            }
        }
        return image;
    }

    @Test
    @DisplayName("Squared Euclidean Distance - Basic Tests")
    void testSquaredEuclideanDistance() {
        // Test with identical pixels
        Pixel p1 = new Pixel(100, 100, 100);
        assertEquals(0, euclideanMetric.colorDistance(p1, p1), "Distance between identical pixels should be 0");

        // Test with extreme values
        Pixel black = new Pixel(0, 0, 0);
        Pixel white = new Pixel(255, 255, 255);
        assertEquals(195075, euclideanMetric.colorDistance(black, white), "Incorrect distance for black to white");

        // Test with RGB component differences
        Pixel red = new Pixel(255, 0, 0);
        Pixel green = new Pixel(0, 255, 0);
        Pixel blue = new Pixel(0, 0, 255);

        assertEquals(130050, euclideanMetric.colorDistance(red, green), "Incorrect red-green distance");
        assertEquals(130050, euclideanMetric.colorDistance(red, blue), "Incorrect red-blue distance");
        assertEquals(130050, euclideanMetric.colorDistance(green, blue), "Incorrect green-blue distance");
    }

    @Test
    @DisplayName("Circular Hue Distance - Basic Tests")
    void testCircularHueDistance() {
        // Test with identical pixels
        Pixel p1 = new Pixel(100, 100, 100);
        assertEquals(0, hueMetric.colorDistance(p1, p1), "Distance between identical pixels should be 0");

        // Test with primary colors
        Pixel red = new Pixel(255, 0, 0); // Hue = 0
        Pixel yellow = new Pixel(255, 255, 0); // Hue = 60
        Pixel green = new Pixel(0, 255, 0); // Hue = 120
        Pixel cyan = new Pixel(0, 255, 255); // Hue = 180
        Pixel blue = new Pixel(0, 0, 255); // Hue = 240
        Pixel magenta = new Pixel(255, 0, 255); // Hue = 300

        assertEquals(60, hueMetric.colorDistance(red, yellow), "Incorrect red-yellow hue distance");
        assertEquals(120, hueMetric.colorDistance(red, green), "Incorrect red-green hue distance");
        assertEquals(180, hueMetric.colorDistance(red, cyan), "Incorrect red-cyan hue distance");
        assertEquals(60, hueMetric.colorDistance(red, magenta), "Incorrect red-magenta hue distance");

        // Test circular property - going around the circle both ways
        assertEquals(120, hueMetric.colorDistance(red, blue), "Incorrect red-blue hue distance");
        assertEquals(120, hueMetric.colorDistance(blue, red), "Distance should be symmetric");

        // Test wrapping around (smallest distance around the circle)
        Pixel almostRed1 = new Pixel(255, 10, 0); // Slightly off from pure red
        Pixel almostRed2 = new Pixel(255, 0, 10); // Slightly off from pure red but in the other direction
        assertTrue(hueMetric.colorDistance(almostRed1, almostRed2) < 20,
                "Colors that are visually similar should have small hue distance");
    }

    @Test
    @DisplayName("BucketingMapGenerator - Color Palette Generation")
    void testBucketingColorPalette() {
        // Test with different numbers of colors
        int[] colorCounts = { 1, 2, 4, 8, 16, 256 };

        for (int numColors : colorCounts) {
            Pixel[] palette = bucketingGenerator.generateColorPalette(testImage, numColors);

            // Check correct number of colors returned
            assertEquals(numColors, palette.length, "Incorrect number of colors in palette");

            // Check that palette colors are valid
            for (Pixel p : palette) {
                assertNotNull(p, "Palette contains null pixel");
                assertTrue(p.getRed() >= 0 && p.getRed() <= 255, "Invalid red value in palette");
                assertTrue(p.getGreen() >= 0 && p.getGreen() <= 255, "Invalid green value in palette");
                assertTrue(p.getBlue() >= 0 && p.getBlue() <= 255, "Invalid blue value in palette");
            }

            // For powers of 2, the first bucket's center should be predictable
            if (numColors == 1) {
                // For 1 color, it should be the center of the entire color space
                assertEquals(new Pixel(128, 0, 0), palette[0], "Incorrect center for single bucket");
            } else if (numColors == 256) {
                // For 256 colors, the first bucket center should be at (0, 0, 128)
                assertEquals(new Pixel(0, 128, 0), palette[0], "Incorrect center for first of 256 buckets");
            }
        }
    }

    @Test
    @DisplayName("BucketingMapGenerator - Color Map Generation")
    void testBucketingColorMap() {
        int numColors = 8;
        Pixel[] palette = bucketingGenerator.generateColorPalette(testImage, numColors);
        Map<Pixel, Pixel> colorMap = bucketingGenerator.generateColorMap(testImage, palette);

        // Check that all unique pixels in the image are mapped
        Set<Pixel> uniquePixels = getUniquePixels(testImage);
        assertEquals(uniquePixels.size(), colorMap.keySet().size(), "Not all unique pixels are mapped");

        // Check that all pixels are mapped to colors from the palette
        Set<Pixel> paletteSet = new HashSet<>();
        for (Pixel p : palette) {
            paletteSet.add(p);
        }

        for (Map.Entry<Pixel, Pixel> entry : colorMap.entrySet()) {
            assertTrue(paletteSet.contains(entry.getValue()),
                    "Pixel mapped to a color not in the palette");
        }

        // Check consistency - same input pixel should map to same output pixel
        for (Pixel p : uniquePixels) {
            Pixel mappedPixel = colorMap.get(p);

            // Find which bucket this pixel belongs to
            long totalColors = 1L << 24; // 2^24
            double bucketSize = (double) totalColors / numColors;
            int pixelVal = (p.getRed() << 16) | (p.getGreen() << 8) | p.getBlue();
            int expectedBucketIndex = (int) (pixelVal / bucketSize);
            if (expectedBucketIndex >= numColors)
                expectedBucketIndex = numColors - 1;

            assertEquals(palette[expectedBucketIndex], mappedPixel,
                    "Pixel not mapped to the expected bucket center");
        }
    }

    @Test
    @DisplayName("ClusteringMapGenerator - Initial Palette with Euclidean")
    void testClusteringPaletteEuclidean() {
        // Test with different numbers of colors
        Pixel[][] gradientImage = generateGradientImage(10, 10);
        int numColors = 5;

        Pixel[] palette = clusteringGeneratorEuclidean.generateColorPalette(gradientImage, numColors);

        // Check correct number of colors returned
        assertEquals(numColors, palette.length, "Incorrect number of colors in palette");

        // First color should be the top-left pixel
        assertEquals(gradientImage[0][0], palette[0], "First color should be the first pixel in the image");

        // Check that all colors in the palette are unique
        Set<Pixel> uniquePalette = new HashSet<>();
        for (Pixel p : palette) {
            uniquePalette.add(p);
        }
        assertEquals(numColors, uniquePalette.size(), "Palette contains duplicate colors");
    }

    @Test
    @DisplayName("ClusteringMapGenerator - Initial Palette with Circular Hue")
    void testClusteringPaletteHue() {
        int numColors = 5;

        Pixel[] palette = clusteringGeneratorHue.generateColorPalette(testImage, numColors);

        // Check correct number of colors returned
        assertEquals(numColors, palette.length, "Incorrect number of colors in palette");

        // First color should be the top-left pixel
        assertEquals(testImage[0][0], palette[0], "First color should be the first pixel in the image");

        // Check that all colors in the palette are unique
        Set<Pixel> uniquePalette = new HashSet<>();
        for (Pixel p : palette) {
            uniquePalette.add(p);
        }
        assertEquals(numColors, uniquePalette.size(), "Palette contains duplicate colors");
    }

    @Test
    @DisplayName("ClusteringMapGenerator - Color Map Generation with Euclidean")
    void testClusteringColorMapEuclidean() {
        int numColors = 4;
        Pixel[] palette = clusteringGeneratorEuclidean.generateColorPalette(testImage, numColors);
        Map<Pixel, Pixel> colorMap = clusteringGeneratorEuclidean.generateColorMap(testImage, palette);

        // Check that all unique pixels in the image are mapped
        Set<Pixel> uniquePixels = getUniquePixels(testImage);
        assertEquals(uniquePixels.size(), colorMap.keySet().size(), "Not all unique pixels are mapped");

        // Check that every pixel is mapped to its closest centroid
        for (Pixel originalPixel : uniquePixels) {
            Pixel mappedPixel = colorMap.get(originalPixel);

            // Find what should be the closest centroid
            Pixel closestCentroid = null;
            double minDistance = Double.MAX_VALUE;

            for (Map.Entry<Pixel, Pixel> entry : colorMap.entrySet()) {
                double distance = euclideanMetric.colorDistance(originalPixel, entry.getValue());
                if (distance < minDistance) {
                    minDistance = distance;
                    closestCentroid = entry.getValue();
                }
            }

            assertEquals(closestCentroid, mappedPixel, "Pixel not mapped to its closest centroid");
        }
    }

    @Test
    @DisplayName("ClusteringMapGenerator - Color Map Generation with Hue")
    void testClusteringColorMapHue() {
        int numColors = 4;
        Pixel[] palette = clusteringGeneratorHue.generateColorPalette(testImage, numColors);
        Map<Pixel, Pixel> colorMap = clusteringGeneratorHue.generateColorMap(testImage, palette);

        // Check that all unique pixels in the image are mapped
        Set<Pixel> uniquePixels = getUniquePixels(testImage);
        assertEquals(uniquePixels.size(), colorMap.keySet().size(), "Not all unique pixels are mapped");

        // Check that mapped colors are valid
        for (Map.Entry<Pixel, Pixel> entry : colorMap.entrySet()) {
            Pixel mappedPixel = entry.getValue();
            assertNotNull(mappedPixel, "Pixel mapped to null");
            assertTrue(mappedPixel.getRed() >= 0 && mappedPixel.getRed() <= 255, "Invalid red value");
            assertTrue(mappedPixel.getGreen() >= 0 && mappedPixel.getGreen() <= 255, "Invalid green value");
            assertTrue(mappedPixel.getBlue() >= 0 && mappedPixel.getBlue() <= 255, "Invalid blue value");
        }
    }

    @Test
    @DisplayName("ColorQuantizer - Quantization to 2D Array with Bucketing")
    void testQuantizeTo2DArrayBucketing() {
        bucketingQuantizer = new ColorQuantizer(testImage, bucketingGenerator);

        // Test with different numbers of colors
        int[] colorCounts = { 1, 2, 4 };

        for (int numColors : colorCounts) {
            Pixel[][] quantized = bucketingQuantizer.quantizeTo2DArray(numColors);

            // Check dimensions match original
            assertEquals(testImage.length, quantized.length, "Incorrect number of rows");
            assertEquals(testImage[0].length, quantized[0].length, "Incorrect number of columns");

            // Check number of unique colors in result
            Set<Pixel> uniqueQuantizedColors = getUniquePixels(quantized);
            assertTrue(uniqueQuantizedColors.size() <= numColors,
                    "Too many unique colors in quantized image");

            // Generate the expected color map
            Pixel[] palette = bucketingGenerator.generateColorPalette(testImage, numColors);
            Map<Pixel, Pixel> expectedColorMap = bucketingGenerator.generateColorMap(testImage, palette);

            // Check that each pixel is mapped correctly
            for (int y = 0; y < testImage.length; y++) {
                for (int x = 0; x < testImage[y].length; x++) {
                    Pixel original = testImage[y][x];
                    Pixel expected = expectedColorMap.get(original);
                    Pixel actual = quantized[y][x];

                    assertEquals(expected, actual, "Pixel not quantized correctly");
                }
            }
        }
    }

    @Test
    @DisplayName("ColorQuantizer - Quantization to 2D Array with Clustering Euclidean")
    void testQuantizeTo2DArrayClusteringEuclidean() {
        clusteringQuantizerEuclidean = new ColorQuantizer(testImage, clusteringGeneratorEuclidean);

        int numColors = 3;
        Pixel[][] quantized = clusteringQuantizerEuclidean.quantizeTo2DArray(numColors);

        // Check dimensions match original
        assertEquals(testImage.length, quantized.length, "Incorrect number of rows");
        assertEquals(testImage[0].length, quantized[0].length, "Incorrect number of columns");

        // Check number of unique colors in result
        Set<Pixel> uniqueQuantizedColors = getUniquePixels(quantized);
        assertTrue(uniqueQuantizedColors.size() <= numColors,
                "Too many unique colors in quantized image");

        // Check that the result is consistent - same input color should map to same
        // output color
        Map<Pixel, Pixel> observedMapping = new HashMap<>();

        for (int y = 0; y < testImage.length; y++) {
            for (int x = 0; x < testImage[y].length; x++) {
                Pixel original = testImage[y][x];
                Pixel quantizedColor = quantized[y][x];

                if (observedMapping.containsKey(original)) {
                    assertEquals(observedMapping.get(original), quantizedColor,
                            "Inconsistent mapping for the same input color");
                } else {
                    observedMapping.put(original, quantizedColor);
                }
            }
        }
    }

    @Test
    @DisplayName("ColorQuantizer - Quantization to 2D Array with Clustering Hue")
    void testQuantizeTo2DArrayClusteringHue() {
        clusteringQuantizerHue = new ColorQuantizer(testImage, clusteringGeneratorHue);

        int numColors = 3;
        Pixel[][] quantized = clusteringQuantizerHue.quantizeTo2DArray(numColors);

        // Check dimensions match original
        assertEquals(testImage.length, quantized.length, "Incorrect number of rows");
        assertEquals(testImage[0].length, quantized[0].length, "Incorrect number of columns");

        // Check number of unique colors in result
        Set<Pixel> uniqueQuantizedColors = getUniquePixels(quantized);
        assertTrue(uniqueQuantizedColors.size() <= numColors,
                "Too many unique colors in quantized image");
    }

    @Test
    @DisplayName("ColorQuantizer - BMP File Output")
    void testQuantizeToBMP() {
        bucketingQuantizer = new ColorQuantizer(testImage, bucketingGenerator);
        clusteringQuantizerEuclidean = new ColorQuantizer(testImage, clusteringGeneratorEuclidean);
        clusteringQuantizerHue = new ColorQuantizer(testImage, clusteringGeneratorHue);

        String bucketingFile = "test_bucketing.bmp";
        String clusteringEuclideanFile = "test_clustering_euclidean.bmp";
        String clusteringHueFile = "test_clustering_hue.bmp";

        // Delete files if they already exist
        new File(bucketingFile).delete();
        new File(clusteringEuclideanFile).delete();
        new File(clusteringHueFile).delete();

        // Generate output files
        bucketingQuantizer.quantizeToBMP(bucketingFile, 4);
        clusteringQuantizerEuclidean.quantizeToBMP(clusteringEuclideanFile, 4);
        clusteringQuantizerHue.quantizeToBMP(clusteringHueFile, 4);

        // Check that files were created
        assertTrue(new File(bucketingFile).exists(), "Bucketing BMP file not created");
        assertTrue(new File(clusteringEuclideanFile).exists(), "Clustering Euclidean BMP file not created");
        assertTrue(new File(clusteringHueFile).exists(), "Clustering Hue BMP file not created");

        // Clean up
        new File(bucketingFile).delete();
        new File(clusteringEuclideanFile).delete();
        new File(clusteringHueFile).delete();
    }

    @Test
    @DisplayName("Edge Cases - Empty Image")
    void testEmptyImage() {
        Pixel[][] emptyImage = new Pixel[0][0];

        // Test with bucketing
        ColorMapGenerator_Inter gen = new BucketingMapGenerator();
        Pixel[] palette = gen.generateColorPalette(emptyImage, 4);
        assertEquals(4, palette.length, "Should still return the requested number of colors for empty image");

        Map<Pixel, Pixel> colorMap = gen.generateColorMap(emptyImage, palette);
        assertTrue(colorMap.isEmpty(), "Color map should be empty for empty image");

        // Test with clustering
        gen = new ClusteringMapGenerator(euclideanMetric);
        palette = gen.generateColorPalette(emptyImage, 4);
        assertEquals(4, palette.length, "Should return requested number of colors for empty image");

        colorMap = gen.generateColorMap(emptyImage, palette);
        assertTrue(colorMap.isEmpty(), "Color map should be empty for empty image");
    }

    @Test
    @DisplayName("Edge Cases - Single Color Image")
    void testSingleColorImage() {
        Pixel[][] singleColorImage = new Pixel[3][3];
        Pixel singleColor = new Pixel(100, 150, 200);

        for (int y = 0; y < singleColorImage.length; y++) {
            for (int x = 0; x < singleColorImage[y].length; x++) {
                singleColorImage[y][x] = singleColor;
            }
        }

        // Test with bucketing
        ColorQuantizer quantizer = new ColorQuantizer(singleColorImage, bucketingGenerator);
        Pixel[][] quantized = quantizer.quantizeTo2DArray(4);

        // All pixels should be mapped to the same color
        Pixel firstPixel = quantized[0][0];
        for (int y = 0; y < quantized.length; y++) {
            for (int x = 0; x < quantized[y].length; x++) {
                assertEquals(firstPixel, quantized[y][x], "All pixels should map to the same color");
            }
        }

        // Test with clustering
        quantizer = new ColorQuantizer(singleColorImage, clusteringGeneratorEuclidean);
        quantized = quantizer.quantizeTo2DArray(4);

        // All pixels should be mapped to the same color
        firstPixel = quantized[0][0];
        for (int y = 0; y < quantized.length; y++) {
            for (int x = 0; x < quantized[y].length; x++) {
                assertEquals(firstPixel, quantized[y][x], "All pixels should map to the same color");
            }
        }
    }

    @Test
    @DisplayName("Edge Cases - Invalid Arguments")
    void testInvalidArguments() {
        // Test with negative number of colors
        assertThrows(IllegalArgumentException.class, () -> {
            bucketingGenerator.generateColorPalette(testImage, -1);
        }, "Should throw exception for negative number of colors");

        // Test with zero colors
        assertThrows(IllegalArgumentException.class, () -> {
            bucketingGenerator.generateColorPalette(testImage, 0);
        }, "Should throw exception for zero colors");
    }

    // Helper method to get unique pixels from an image
    private Set<Pixel> getUniquePixels(Pixel[][] image) {
        Set<Pixel> uniquePixels = new HashSet<>();
        for (Pixel[] row : image) {
            for (Pixel pixel : row) {
                uniquePixels.add(pixel);
            }
        }
        return uniquePixels;
    }
}