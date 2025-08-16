package cs1501_p5;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClusteringMapGenerator implements ColorMapGenerator_Inter {
    private DistanceMetric_Inter metric;
    
    /**
     * Constructor that accepts a distance metric to use for clustering.
     * 
     * @param metric The distance metric to use
     */
    public ClusteringMapGenerator(DistanceMetric_Inter metric) {
        this.metric = metric;
    }

    @Override
    public Pixel[] generateColorPalette(Pixel[][] pixelArray, int numColors) {
        // Check for invalid arguments
        if (numColors <= 0) {
            throw new IllegalArgumentException("Number of colors must be positive");
        }
        
        // Handle empty image case
        if (pixelArray.length == 0 || pixelArray[0].length == 0) {
            // Return default colors for empty image
            Pixel[] defaultPalette = new Pixel[numColors];
            for (int i = 0; i < numColors; i++) {
                defaultPalette[i] = new Pixel(i * 255 / numColors, i * 255 / numColors, i * 255 / numColors);
            }
            return defaultPalette;
        }
        
        Pixel[] colorPalette = new Pixel[numColors];
        // Pick the first initial color as the first pixel in the image (0, 0)
        colorPalette[0] = pixelArray[0][0];
        // Create a list of all pixels in the image
        List<Pixel> allPixels = new ArrayList<>();
        for (int x = 0; x < pixelArray.length; x++) {
            for (int y = 0; y < pixelArray[x].length; y++) {
                allPixels.add(pixelArray[x][y]);
            }
        }
        // Select the remaining numColors - 1 colors
        for (int i = 1; i < numColors; i++) {
            Pixel nextCentroid = findFarthestPixel(allPixels, colorPalette, i);
            colorPalette[i] = nextCentroid;
        }
        return colorPalette;
    }
    
    /**
     * Finds the pixel with the greatest distance from its closest existing centroid.
     * 
     * @param allPixels List of all pixels in the image
     * @param centroids Array of existing centroids
     * @param numCentroids Number of centroids already selected
     * @return The pixel with the greatest distance from its closest centroid
     */
    private Pixel findFarthestPixel(List<Pixel> allPixels, Pixel[] centroids, int numCentroids) {
        Pixel farthestPixel = null;
        double maxDistance = -1;
        for (Pixel pixel : allPixels) {
            // Find the minimum distance to any existing centroid
            double minDistance = Double.MAX_VALUE;
            for (int i = 0; i < numCentroids; i++) {
                double distance = metric.colorDistance(pixel, centroids[i]);
                if (distance < minDistance) {
                    minDistance = distance;
                }
            }
            // Check if this pixel is farther than the current farthest
            if (minDistance > maxDistance || 
                (minDistance == maxDistance && getRGBValue(pixel) > getRGBValue(farthestPixel))) {
                maxDistance = minDistance;
                farthestPixel = pixel;
            }
        }
        return farthestPixel;
    }
    
    /**
     * Converts a pixel to a 24-bit integer value.
     * 
     * @param pixel The pixel to convert
     * @return The 24-bit integer value
     */
    private int getRGBValue(Pixel pixel) {
        if (pixel == null) return -1;
        return (pixel.getRed() << 16) | (pixel.getGreen() << 8) | pixel.getBlue();
    }
    
    @Override
    public Map<Pixel, Pixel> generateColorMap(Pixel[][] pixelArray, Pixel[] initialColorPalette) {
        Map<Pixel, Pixel> colorMap = new HashMap<>();
        int numColors = initialColorPalette.length;
        // Create a copy of the initial color palette
        Pixel[] centroids = new Pixel[numColors];
        for (int i = 0; i < numColors; i++) {
            centroids[i] = initialColorPalette[i];
        }
        // Create a list of all unique pixels
        Map<Pixel, Integer> pixelCounts = new HashMap<>();
        for (int x = 0; x < pixelArray.length; x++) {
            for (int y = 0; y < pixelArray[x].length; y++) {
                Pixel pixel = pixelArray[x][y];
                pixelCounts.put(pixel, pixelCounts.getOrDefault(pixel, 0) + 1);
            }
        }
        boolean centroidsChanged = true;
        int maxIterations = 100;  // Prevent infinite loops
        int iteration = 0;
        // Perform k-means clustering
        while (centroidsChanged && iteration < maxIterations) {
            centroidsChanged = false;
            iteration++;
            // Assign each pixel to the nearest centroid
            Map<Integer, List<Pixel>> clusters = new HashMap<>();
            for (int i = 0; i < numColors; i++) {
                clusters.put(i, new ArrayList<>());
            }
            for (Pixel pixel : pixelCounts.keySet()) {
                int closestCentroidIndex = findClosestCentroid(pixel, centroids);
                clusters.get(closestCentroidIndex).add(pixel);
            }
            // Update centroids
            for (int i = 0; i < numColors; i++) {
                List<Pixel> cluster = clusters.get(i);
                if (cluster.isEmpty()) {
                    continue;
                }
                // Calculate new centroid (average of all pixels in the cluster)
                int totalRed = 0, totalGreen = 0, totalBlue = 0;
                int totalWeight = 0;
                for (Pixel pixel : cluster) {
                    int count = pixelCounts.get(pixel);
                    totalRed += pixel.getRed() * count;
                    totalGreen += pixel.getGreen() * count;
                    totalBlue += pixel.getBlue() * count;
                    totalWeight += count;
                }
                int newRed = totalRed / totalWeight;
                int newGreen = totalGreen / totalWeight;
                int newBlue = totalBlue / totalWeight;
                Pixel newCentroid = new Pixel(newRed, newGreen, newBlue);
                // Check if centroid has changed
                if (!newCentroid.equals(centroids[i])) {
                    centroids[i] = newCentroid;
                    centroidsChanged = true;
                }
            }
        }
        // Create the final color map
        for (Pixel pixel : pixelCounts.keySet()) {
            int closestCentroidIndex = findClosestCentroid(pixel, centroids);
            colorMap.put(pixel, centroids[closestCentroidIndex]);
        }
        return colorMap;
    }

    /**
     * Finds the index of the closest centroid to a given pixel.
     * 
     * @param pixel The pixel to find the closest centroid for
     * @param centroids Array of centroids
     * @return The index of the closest centroid
     */
    private int findClosestCentroid(Pixel pixel, Pixel[] centroids) {
        int closestIndex = 0;
        double minDistance = Double.MAX_VALUE;
        for (int i = 0; i < centroids.length; i++) {
            double distance = metric.colorDistance(pixel, centroids[i]);
            if (distance < minDistance) {
                minDistance = distance;
                closestIndex = i;
            }
        }
        return closestIndex;
    }
}