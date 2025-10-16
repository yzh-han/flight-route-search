import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.TreeSet;

public class SMAStar extends SearchAlgorithm {
    // singleton
    private static final SMAStar INSTANCE = new SMAStar();
    public static SMAStar getInstance() { return INSTANCE; }
    private SMAStar() {}

    private static final double INFINITY = 10000.0; // Infinity value as specified
    private static final double EPSILON = 1e-8;
    private int maxMemory = 0;
    public void setMaxMemory(int maxMemory) {this.maxMemory = maxMemory;}

    // default values
    @Override boolean isInformedAlgorithm() {return true;}
    @Override double infinite() {return INFINITY;} // for SMAStar, if the node is infinite, fail
    
    @Override protected boolean isFrontierEmpty() {return frontier.isEmpty();}

    int unchangedFrontierCount = 0;
    @Override boolean equalsLastFrontier() {
        if (frontier.equals(lastFrontier)) unchangedFrontierCount++;
        else unchangedFrontierCount = 0;
        if (unchangedFrontierCount >= 2) return true; // Stop the search
        return false;
    }
    @Override void setLastFrontier() {lastFrontier = new TreeSet<>(frontier);}
    int maxMemory() {return maxMemory;} // Maximum memory limit

    private TreeSet<Node> frontier;
    private TreeSet<Node> lastFrontier = null;

    @Override
    void initFrontier() {
        accumulatedFrontierSize = 0;
        maxFrontierSize = 0;

        // Create a TreeSet for SMA*
        setMaxMemory(problem.getPlanetSize());
        frontier = new TreeSet<>(
            (n1, n2) -> {
                if (n1.getFScore() + EPSILON < n2.getFScore()) return -1;
                if (n1.getFScore() > n2.getFScore() + EPSILON) return 1;

                if (problem.isUseTieBreaking()) {
                    // First tie-breaking: compare distances
                    int distCompare = Integer.compare(n1.getState().getDistance(), n2.getState().getDistance());
                    if (distCompare != 0) return distCompare;
                    
                    // Second tie-breaking: compare angles
                    int angleCompare = Integer.compare(n1.getState().getAngle(), n2.getState().getAngle());
                    if (angleCompare != 0) return angleCompare;
                }
                
                // For no tie-breaking, prioritize the newest node
                return -Long.compare(n1.getSequenceNumber(), n2.getSequenceNumber());
            }
        );
    }

    @Override
    protected void addNodeToFrontier(Node node) {
        // if node in Parent's forgotten list, remove it
        if (node.getParent() != null 
            && !node.getParent().forgotten.isEmpty() 
            && node.getParent().forgotten.contains(node)) {
            node.getParent().forgotten.remove(node);
        }
        // if node is not goal and depth is maxMemory, set f-score to infinity
        else if (!node.getState().equals(problem.getGoalState()) 
            && node.getDepth() >= maxMemory()
        )   node.setFScore(INFINITY);
        // Set the f-score of the node
        else {   
            double hScore = PolarCoord.calculateEuclidean(node.getState(), problem.getGoalState());
            double gScore = node.getCost();
            node.setFScore(gScore + hScore);
        }

        // if exproled node is in frontier, check if it is better
        // if so, remove existing node from the frontier
        Iterator<Node> iter = frontier.iterator();
        while (iter.hasNext()) {
            Node existingNode = iter.next();
            if (existingNode.getState().equals(node.getState())) {
                if (existingNode.getCost() > node.getCost()) {
                    iter.remove(); // Remove the existing node
                    break;
                } 
                else return; 
            }
        }

        node.updateSequenceNumber();
        frontier.add(node);

        node.setLeaf(true); // Mark the node as a leaf
        if (node.getParent() != null) node.getParent().setLeaf(false); // Mark parent as not a leaf
    }


    @Override
    protected Node getNextNode() {
        Iterator<Node> iter = frontier.iterator();
        while (iter.hasNext()) {
            Node node = iter.next();
            if (node.isLeaf()) {
                return node; // Return the first leaf node
            }
        }
        return null; // No leaf node found
    }

    void shrinkFrontier() {   
        // List<Node> toForget = new ArrayList<>();
        while (frontier.size() > maxMemory()) {
            // 1. Get the worst node in the frontier, and remove it
            Node node = null;
            // Remove nodes from the frontier until the memory limit is satisfied
            Iterator<Node> iter = frontier.descendingIterator();
            while (iter.hasNext()) {
                node = iter.next();
                if (node.isLeaf()) {
                    iter.remove(); // remove the node from the frontier
                    break; // Exit the loop after removing one leaf node
                }
            }
            node.setLeaf(false); // Mark the node as not a leaf

            // 2. Update the parent node
            Node parent = node.getParent();
            if (parent == null) continue; // No parent, nothing to do
            
            // using remove and add to keep the order
            frontier.remove(parent); // Remove from the frontier
            // --- Start updating parent---------------------------------
            parent.forgotten.add(node); // Add to forgotten children
            parent.setFScore(parent.forgotten.stream().mapToDouble(n -> n.getFScore()).min().orElse(INFINITY));
            // Mark parent as leaf if no children in frontier
            if (!hasChildrenInFrontier(node.getParent())) node.getParent().setLeaf(true);
            // --- finish updating parent, and save to the frontier -------
            frontier.add(parent); // Add parent back to the frontier
        }
    }
    
    boolean hasChildrenInFrontier(Node parent) {
        for (Node node : frontier) {
            if (node.getParent() == parent) return true;
        }
        return false;
    }

    @Override
    protected Deque<Node> prepareFrontier2Print() {
        Deque<Node> frontier4Print = new LinkedList<>();
        TreeSet<Node> tempFrontier = new TreeSet<>(frontier);
        while (!tempFrontier.isEmpty()) {
            Node node = tempFrontier.pollFirst();
            if (node.isLeaf()) frontier4Print.addLast(node);
        }
        return frontier4Print;
    }

    @Override
    protected boolean containsStateInFrontier(PolarCoord state) {
        for (Node node : frontier) {
            if (node.getState().equals(state)) return true;
        }
        return false;
    }
}
