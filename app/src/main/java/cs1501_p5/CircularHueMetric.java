package cs1501_p5;
public class CircularHueMetric implements DistanceMetric_Inter { 

    @Override
    public double colorDistance(Pixel p1, Pixel p2) {
        int hue1 = p1.getHue();
        int hue2 = p2.getHue();
        // Calculate the absolute difference between the two hues
        int directDistance = Math.abs(hue1 - hue2);
        // Calculate the "wrap-around" distance (going the other way around the circle)
        int wrapDistance = 360 - directDistance;
        // Return the shorter of the two distances
        return Math.min(directDistance, wrapDistance);
    }
}