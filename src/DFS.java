import java.util.Deque;
import java.util.LinkedList;

public class DFS extends SearchAlgorithm {
    // singleton
    public static final DFS INSTANCE = new DFS();
    public static DFS getInstance() { return INSTANCE; }
    private DFS() {}

    // default values
    boolean requiredSortAction() {return true;}

    private Deque<Node> frontier;
    
    @Override
    protected void initFrontier() {
        frontier = new LinkedList<>();
    }

    @Override
    protected Node getNextNode() {
        return frontier.pop();
    }

    @Override
    protected void addNodeToFrontier(Node node) {
        // If the node is already explored, do not add it to the frontier
        if (explored.contains(node.getState()) 
            || containsStateInFrontier(node.getState())
        )  return;
        
        frontier.push(node);
    }

    @Override
    protected boolean isFrontierEmpty() {
        return frontier.isEmpty();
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

    @Override
    protected Deque<Node> prepareFrontier2Print() {
        return frontier;
    }

    @Override
    boolean requiredActionsReverse() {
        return true; // DFS requires actions to be reversed
    }
}
