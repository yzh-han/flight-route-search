import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.PriorityQueue;

public class AStar extends SearchAlgorithm {
    // singleton
    private static final AStar INSTANCE = new AStar();
    public static AStar getInstance() { return INSTANCE; }
    private AStar() {}

    // default values
    @Override boolean isInformedAlgorithm() {return true;}

    private PriorityQueue<Node> frontier;

    @Override
    void initFrontier() {
        accumulatedFrontierSize = 0;
        maxFrontierSize = 0;
        // Create a priority queue for A*
        frontier = new PriorityQueue<>(
            (n1, n2) -> {
                // Order by f-score (g + h)
                int fCompare = Double.compare(n1.getFScore(), n2.getFScore());
                if (fCompare != 0) return fCompare;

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

    /**
     * Calculate the heuristic value (Euclidean distance) for a state
     * @param state the state to calculate the heuristic for
     * @return the heuristic value
     */
    private double heuristic(PolarCoord currentState) {
        // Calculate the Euclidean distance between current state and goal state
        PolarCoord goal = problem.getGoalState();
        
        return PolarCoord.calculateEuclidean(currentState, goal);
    }

    @Override
    protected void addNodeToFrontier(Node node) {
        // If the node is already explored, do not add it to the frontier
        if (explored.contains(node.getState()))  return;

        // Update: If the node is already in the frontier, check if it is better
        Iterator<Node> iter = frontier.iterator();
        while (iter.hasNext()) {
            Node existingNode = iter.next();
            if (existingNode.getState().equals(node.getState())) {
                // If the node already exists in the frontier, check if it is better
                if (existingNode.getCost() > node.getCost()) {
                    iter.remove(); // Remove the existing node
                    break; // Exit the loop after removing
                } else return; // Node is not better, do not add
            }
        }

        // For A*, f-score = g-score + h-score
        double hScore = heuristic(node.getState());
        double gScore = node.getCost();
        node.setFScore(gScore + hScore);
        frontier.add(node);
    }

    @Override
    protected Node getNextNode() {
        return frontier.poll();  // Get and remove the node with the lowest f-score
    }
    @Override
    protected boolean isFrontierEmpty() {
        return frontier.isEmpty();
    }
    @Override
    protected Deque<Node> prepareFrontier2Print() {
        Deque<Node> frontier4Print = new LinkedList<>();
        PriorityQueue<Node> tempFrontier = new PriorityQueue<>(frontier);
        while (!tempFrontier.isEmpty()) {
            frontier4Print.addLast(tempFrontier.poll());
        }
        return frontier4Print;
    }

    @Override
    protected boolean containsStateInFrontier(PolarCoord state) {
        for (Node node : frontier) {
            if (node.getState().equals(state)) {
                return true;
            }
        }
        return false;
    }
}
