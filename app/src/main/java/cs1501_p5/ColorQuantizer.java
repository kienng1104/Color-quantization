package cs1501_p5;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import javax.imageio.ImageIO;

public class ColorQuantizer implements ColorQuantizer_Inter {
    
    private Pixel[][] pixelArray;
    private ColorMapGenerator_Inter generator;
    /**
     * Constructor that accepts a pixel array and a color map generator.
     * 
     * @param pixelArray The 2D array of pixels from the image
     * @param gen The color map generator to use
     */
    public ColorQuantizer(Pixel[][] pixelArray, ColorMapGenerator_Inter gen) {
        this.pixelArray = pixelArray;
        this.generator = gen;
    }
    
    /**
     * Constructor that accepts a BMP filename and a color map generator.
     * 
     * @param bmpFilename The name of the BMP file to read
     * @param gen The color map generator to use
     * @throws IOException If there is an error reading the file
     */
    public ColorQuantizer(String bmpFilename, ColorMapGenerator_Inter gen) throws IOException {
        BufferedImage image = ImageIO.read(new File(bmpFilename));
        this.pixelArray = Util.convertBitmapToPixelMatrix(image);
        this.generator = gen;
    }

    @Override
    public Pixel[][] quantizeTo2DArray(int numColors) {
        // Generate the color palette
        Pixel[] colorPalette = generator.generateColorPalette(pixelArray, numColors);
        // Generate the color map
        Map<Pixel, Pixel> colorMap = generator.generateColorMap(pixelArray, colorPalette);
        // Create a new pixel array for the quantized image
        Pixel[][] quantizedArray = new Pixel[pixelArray.length][pixelArray[0].length];
        // Replace each pixel with its mapped color
        for (int x = 0; x < pixelArray.length; x++) {
            for (int y = 0; y < pixelArray[x].length; y++) {
                Pixel originalPixel = pixelArray[x][y];
                Pixel mappedPixel = colorMap.get(originalPixel);
                quantizedArray[x][y] = mappedPixel;
            }
        }
        return quantizedArray;
    }

    @Override
    public void quantizeToBMP(String outputFilename, int numColors) {
        try {
            // Quantize the image
            Pixel[][] quantizedArray = quantizeTo2DArray(numColors);
            // Convert the quantized pixel array to a BufferedImage
            BufferedImage outputImage = new BufferedImage(
                quantizedArray.length, 
                quantizedArray[0].length, 
                BufferedImage.TYPE_INT_RGB
            );
            // Set the RGB values in the output image
            for (int x = 0; x < quantizedArray.length; x++) {
                for (int y = 0; y < quantizedArray[x].length; y++) {
                    Pixel pixel = quantizedArray[x][y];
                    int rgb = (pixel.getRed() << 16) | (pixel.getGreen() << 8) | pixel.getBlue();
                    outputImage.setRGB(x, y, rgb);
                }
            }
            // Write the output image to a file
            ImageIO.write(outputImage, "bmp", new File(outputFilename));
        } catch (IOException e) {
            // Handle the IOException internally since we can't throw it
            System.err.println("Error writing to file: " + outputFilename);
            e.printStackTrace();
        }
    }
}