import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;

public class UCS extends SearchAlgorithm {
    // singleton
    private static final UCS INSTANCE = new UCS();
    public static UCS getInstance() { return INSTANCE; }
    private UCS() {}

    private PriorityQueue<Node> frontier;

    @Override
    protected void initFrontier() {
        accumulatedFrontierSize = 0;
        maxFrontierSize = 0;
        
        // create a priority queue for UCS
        frontier = new PriorityQueue<>(
            (n1, n2) -> {
                // order by cost, ascending
                int costCompare = Double.compare(n1.getCost(), n2.getCost());
                if (costCompare != 0) return costCompare;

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
     * Sorting actions
     */
    @Override
    protected List<String> sortAction(PolarCoord state, List<String> actions) {
        return actions;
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

        frontier.add(node);
    }
    
    @Override
    protected Node getNextNode() {
        return frontier.poll();  // 获取并移除优先级最高的元素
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
            boolean equals = node.getState().equals(state);
            if (equals) {
                return true;
            }
        }
        return false;
    }
}
