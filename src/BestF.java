import java.util.Deque;
import java.util.LinkedList;
import java.util.PriorityQueue;

public class BestF extends SearchAlgorithm{
    // singleton
    private static final BestF INSTANCE = new BestF();
    public static BestF getInstance() { return INSTANCE; }
    private BestF() {}

    private PriorityQueue<Node> frontier;

    // default values
    boolean isInformedAlgorithm() {return true;}
    // boolean requiredActionsReverse() {return false;}
    // boolean shouldUpdateNodeInFrontier() {return false;}
    
    @Override
    void initFrontier() {
        accumulatedFrontierSize = 0;
        maxFrontierSize = 0;
        
        // create a priority queue for BestF
        frontier = new PriorityQueue<>(
            (n1, n2) -> {
                // order by fScore, ascending
                int fScoreCompare = Double.compare(n1.getFScore(), n2.getFScore());
                if (fScoreCompare != 0) return fScoreCompare;

                // if tie-breaking is used, order by distance and then angle
                if (problem.isUseTieBreaking()) {
                    int compareDistance = Double.compare(n1.getState().getDistance(), n2.getState().getDistance());
                    if (compareDistance != 0) return compareDistance;
                    int compareAngle = Double.compare(n1.getState().getAngle(), n2.getState().getAngle());
                    if (compareAngle != 0) return compareAngle;
                }

                // for no tie-breaking, order by sequence number
                return -Long.compare(n1.getSequenceNumber(), n2.getSequenceNumber());   // last in first out 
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
        if (explored.contains(node.getState()) 
            || containsStateInFrontier(node.getState())
        )  return;

        // Calculate fScore for the node
        double hScore = heuristic(node.getState()); // Heuristic cost to goal
        node.setFScore(hScore); // Set fScore, fScore = hScore
        frontier.add(node);
    }

    @Override
    protected Node getNextNode() {
        return frontier.poll();  // Get and remove the node with the lowest fScore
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
