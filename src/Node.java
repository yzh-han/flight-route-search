import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Node {
    private static long counter = 0; // static variable to keep track of the number of nodes created
    private long sequenceNumber; // unique sequence number for each node

    private PolarCoord state;
    private Node parent;
    private String action;
    private double cost;

    // Added fScore field only used for informed search algorithms
    private int depth;
    private double fScore; 
    private boolean isLeaf = false; // flag to indicate if the node is a leaf node
    List<Node> forgotten = new ArrayList<>();


    /** Constructor for Uninformed Search */
    public Node(PolarCoord state, Node parent, String action, double cost) {
        this.state = state;
        this.parent = parent;
        this.action = action;
        this.cost = cost;

        this.sequenceNumber = counter++; // assign a unique sequence number
    }

    /** Construcor for Informed Search algorithms */
    public Node(PolarCoord state, Node parent, String action, double cost, double fScore) {
        this(state, parent, action, cost);
        this.fScore = fScore;
    }


    // Getters and Setters
    public PolarCoord getState() {
        return state;
    }
    public void setState(PolarCoord state) {
        this.state = state;
    }
    public Node getParent() {
        return parent;
    }
    public void setParent(Node parent) {
        this.parent = parent;
    }
    public String getAction() {
        return action;
    }
    public void setAction(String action) {
        this.action = action;
    }
    public double getCost() {
        return cost;
    }
    public void setCost(double cost) {
        this.cost = cost;
    }
    public long getSequenceNumber() {
        return sequenceNumber;
    }
    public double getFScore() {
        return fScore;
    }
    public void setFScore(double fScore) {
        this.fScore = fScore;
    }
    public int getDepth() {
        return depth;
    }
    public void setDepth(int depth) {
        this.depth = depth;
    }
    public boolean isLeaf() {
        return isLeaf;
    }
    public void setLeaf(boolean isLeaf) {
        this.isLeaf = isLeaf;
    }
    public void updateSequenceNumber() {
        this.sequenceNumber = counter++;
    }

    /**
     * Override equals method to compare nodes based on their state
     * @param obj the object to compare with
     * @return true if the states are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Node other = (Node) obj;
        // return Double.compare(other.cost, cost) == 0 && state.equals(other.state);
        return state.equals(other.state);
    }

    /**
     * Override hashCode method to generate hash based on state
     * @return the hash code of the node
     */
    @Override
    public int hashCode() {
        return Objects.hash(state);
    }
}
