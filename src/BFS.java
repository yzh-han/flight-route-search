import java.util.Deque;
import java.util.LinkedList;

public class BFS extends SearchAlgorithm {
    // singleton
    private static final BFS INSTANCE = new BFS();
    public static BFS getInstance() { return INSTANCE; }
    private BFS() {}

    // default values
    boolean requiredSortAction() {return true;}

    
    private Deque<Node> frontier;

    @Override
    protected void initFrontier() {
        accumulatedFrontierSize = 0;
        maxFrontierSize = 0;
        
        frontier = new LinkedList<>();
    }

    @Override
    protected Node getNextNode() {
        return frontier.removeFirst(); 
    }
    
    @Override
    protected void addNodeToFrontier(Node node) {
        // If the node is already explored, do not add it to the frontier
        if (explored.contains(node.getState()) 
            || containsStateInFrontier(node.getState())
        )  return;

        frontier.addLast(node);
    }

    @Override
    protected boolean isFrontierEmpty() {
        return frontier.isEmpty();
    }

    @Override
    protected Deque<Node> prepareFrontier2Print() {
        return frontier;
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
