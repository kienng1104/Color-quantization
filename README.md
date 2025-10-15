## Specifications:

1. You will need to implement a class named `BucketingMapGenerator` in
  `./app/src/main/java/cs1501/p5/BucketingMapGenerator.java` which implements
  the interface `ColorMapGenerator_Inter`. This class will thus include the
  method `generateColorMap` in order to return a color map.

    The color map in this implementation will be based on partitioning the color
    space into evenly-sized buckets. Specifically, consider the combined color
    (with red, green, and blue values) as a single 24-bit integer. Let the red
    value constitute the most significant 8 bits, the green value constitute the
    middle 8 bits, and the blue value constitute the least significant 8 bits.
    Then, partition this range of values (from 0 through $2^{24} - 1$) evenly.

    For instance, if 256 colors are desired, we note that $2^{24} / 256 =
    65536$. This means the $i^{th}$ bucket (starting with $i=0$) begins at
    color value $65536 \times i$. Thus, the first bucket contains any colors
    between 0 and 65,535, the next contains colors between 65,536 and 131,071,
    and so on, with the final bucket containing colors between 16,711,680 and
    16,777,215.

    The mapping, then, maps each original color to the color in the center of the
    bucket. Using the above 256-bucket example, any color in the first bucket
    would be mapped to 32768, any color in the second bucket would be mapped to
    98304, and so on. In general, the center of the $i^{th}$ bucket is $65536
    \times i + 32768$.

1. To provide distance metrics needed for $k$-means clustering,
two implementations of the interface `DistanceMetric_Inter`. Each one should
be a stateless class: that is, it should have no attributes, only methods.

  1. `SquaredEuclideanMetric` (in
    `./app/src/main/java/cs1501/p5/SquaredEuclideanMetric.java`) will implement
    the `colorDistance` method from `DistanceMetric_Inter` using squared
    Euclidean distance. That is, for two pixels $\left(r_1, g_1, b_1 \right)$
    and $\left(r_2, g_2, b_2 \right)$, the distance would be $(r_1-r_2)^2 +
    (g_1-g_2)^2 + (b_1-b_2)^2$. A full description of square Euclidean distance
    can be found at [Squared Euclidean distance](https://en.wikipedia.org/wiki/Euclidean_distance#Squared_Euclidean_distance).

  1. `CircularHueMetric` (in
    `./app/src/main/java/cs1501/p5/CircularHueMetric.java`) will implement the
    `colorDistance` method from `DistanceMetric_Inter` using circular hue
    distance. Note that the provided `Pixel` class has a `getHue` method which
    returns the *hue* of the color. The hue of a color ignores saturation
    and darkness and focuses on where the color falls along the "red, orange,
    yellow, green, blue, violet" spectrum. The hue is returned as an integer
    between 0 and 359. Note that 0 is pure red, 120 is pure green, and 240
    is pure blue. More details about hue can be found at [Hue](https://en.wikipedia.org/wiki/Hue).

      Because hue is a circular spectrum (e.g., 359 is visually in between 358
      and 0), the distance should be calculated with this in mind. As an
      example, the distance between hues 50 and 90 is 40. The distance between
      hues 20 and 340 *is also 40*; rather than measuring the distance from 20
      upward to 340, it’s shorter to go from 340 upward past 360, looping around
      to 20. Thus, the distance from this metric should never be higher than
      180.

3. You will need to implement a class named `ClusteringMapGenerator` in
  `./app/src/main/java/cs1501/p5/ClusteringMapGenerator.java` which implements
  the interface `ColorMapGenerator_Inter`. This class must have a constructor
  that accepts an object that is a subtype of `DistanceMetric_Inter`:

    `public ClusteringMapGenerator(DistanceMetric_Inter metric)`

    That is, when instantiating `ClusteringMapGenerator`, one must specify an
    object that can be used (via the `colorDistance` method) to determine the
    distance between two colors, each represented as an instance of `Pixel`.

    `ClusteringMapGenerator` will perform color quantization via a variation of
    $k$-means clustering as follows.

  1. `Pixel[] generateColorPalette(Pixel[][] pixelArray, int numColors);`

      - This method computes an initial color palette (centroids) by utilizing a
        custom initialization procedure that we will call `k-means--` that is
        described as follows.

          - Pick the first initial color as the first pixel in the `.bmp` image:
            the color of (0, 0)

          - Select the remaining `numColors - 1` colors by choosing the pixel
            with the greatest computed distance from its closest existing
            centroid. Distance is computed using whichever metric was specified
            at initialization of `ClusteringMapGenerator`. On ties, the pixel
            with the highest RGB value (when considered as a single 24-bit
            integer as described above) should be chosen.

  1. `Map<Pixel, Pixel> generateColorMap(Pixel[][] pixelArray, Pixel[] initialColorPalette);`

      - This method should implement the naive $k$-means clustering algorithm
        we discussed in lecture (Lloyd’s algorithm). The `initialColorPalette`
        parameter identifies the starting $k$ centroids. This clustering
        should produce a final color palette and then return a map of each
        distinct color in `pixelArray` to its value in the final color palette.

1. You will need to implement a class named `ColorQuantizer` in
  `./app/src/main/java/cs1501/p5/ColorQuantizer.java` which implements
  `ColorQuantizer_Inter`. This class must have two constructors.

    The first constructor must accept a two-dimensional `Pixel` array which
    represents the pixels from a `.bmp` file and an object that is a subtype of
    `ColorMapGenerator_Inter`. Similarly to how you specify which distance
    metric to use in your `ColorMapGenerator`, here you can specify which type of
    `ColorMapGenerator` to use in your color quantizer class.

    `public ColorQuantizer(Pixel[][] pixelArray, ColorMapGenerator_Inter gen)`

    The second constructor must accept the name of `.bmp` file to read (as a
    `String`) and a `ColorMapGenerator_Inter` as above.

    `public ColorQuantizer(String bmpFilename, ColorMapGenerator_Inter gen)`
