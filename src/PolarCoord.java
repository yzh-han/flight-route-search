import java.util.Objects;

/**
 * PolarCoord
 */
public class PolarCoord {
    /**
     * Calculate the Euclidean distance between two polar coordinates
     * @param current
     * @param goal
     * @return the Euclidean distance
     */
    public static double calculateEuclidean(PolarCoord current, PolarCoord goal) {
        // Convert polar coordinates to Cartesian coordinates
        double x1 = current.getDistance() * Math.cos(Math.toRadians(current.getAngle()));
        double y1 = current.getDistance() * Math.sin(Math.toRadians(current.getAngle()));
        
        double x2 = goal.getDistance() * Math.cos(Math.toRadians(goal.getAngle()));
        double y2 = goal.getDistance() * Math.sin(Math.toRadians(goal.getAngle()));
        
        // Calculate Euclidean distance
        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
    }

    private int distance;
    private int angle;

    /**
     * Default constructor
     */
    public PolarCoord() {
        this.distance = 0;
        this.angle = 0;
    }

    /**
     * Constructor with parameters
     * @param distance the distance from the origin
     * @param angle the angle in degrees
     */
    public PolarCoord(int distance, int angle) {
        this.distance = distance;
        this.angle = angle;
    }

    // Getters and Setters
    public int getDistance() {
        return distance;
    }
    public void setDistance(int distance) {
        this.distance = distance;
    }
    public int getAngle() {
        return angle;
    }
    public void setAngle(int angle) {
        this.angle = angle;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PolarCoord other = (PolarCoord) obj;
        return distance == other.distance && angle == other.angle;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(distance, angle);
    }
    
    @Override
    public String toString() {
        return "(" + distance + ":" + angle + ")";
    }
}
