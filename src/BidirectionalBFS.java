import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Bidirectional BFS algorithm
 */
public class BidirectionalBFS extends SearchAlgorithm{
    // singleton
    private static final BidirectionalBFS INSTANCE = new BidirectionalBFS();
    public static BidirectionalBFS getInstance() { return INSTANCE; }
    private BidirectionalBFS() {}

    // default values
    boolean requiredSortAction() {return true;}

    PolarCoord start;   // start state
    PolarCoord goal;    // goal state
    Deque<Node> frontA; // frontier from start
    Deque<Node> frontB; // frontier from goal
    Map<PolarCoord, Node> exploredA;    // explored set from start
    Map<PolarCoord, Node> exploredB;    // explored set from goal



    /**
     * Search the path from start to goal
     * @param problem
     * @return
     */
    @Override
    public List<PolarCoord> search(SearchProblem problem) {
        this.problem = problem;
        start = problem.getInitialState();
        goal = problem.getGoalState();
        exploredStep = 0;

        initFrontier();
        
        addNodeToFrontier(new Node(start, null, null, 0.0), frontA);
        addNodeToFrontier(new Node(goal, null, null, 0.0), frontB);


        while (!frontA.isEmpty() && !frontB.isEmpty()) {
            if (goal.getDistance()==0) break; // goal is (0, 0), no need to search
            // [TEST] for test, print the frontier
            if (isTest) {
                System.out.print("frontA:");
                printFrontier(frontA);
                System.out.print(" frontB:");
                printFrontier(frontB);
                System.out.println();
            }

            // explore the next node in the frontier, forwardA and backwardB
            Node nodeA = getNextNode(frontA);
            Node nodeB = getNextNode(frontB);
            exploredA.put(nodeA.getState(), nodeA);
            exploredB.put(nodeB.getState(), nodeB);
            exploredStep += 1;
            exploredSize = exploredA.size() + exploredB.size();

            // record the size of the frontier
            if (frontA.size() + frontB.size() > maxFrontierSize) maxFrontierSize = frontA.size() + frontB.size();
            accumulatedFrontierSize += frontA.size() + frontB.size();

            // check if the two search frontiers meet
            Node meetNode = null;
            if (exploredB.containsKey(nodeA.getState())) meetNode = nodeA;
            else if (exploredA.containsKey(nodeB.getState())) meetNode = nodeB;
            if (meetNode != null) {
                List<PolarCoord> path = constructPath(meetNode);
                if (isTest) printSearchResult(
                    path,
                    exploredA.get(meetNode.getState()).getCost() + exploredB.get(meetNode.getState()).getCost(),
                    exploredStep);
                return constructPath(meetNode);
            }
            
            // add the expanded nodes to the frontier
            for (Node expandedNode : getExpandedNodes(nodeA)) 
                addNodeToFrontier(expandedNode, frontA);
            for (Node expandedNode : getExpandedNodes(nodeB)) 
                addNodeToFrontier(expandedNode, frontB);
        }
        // no solution found
        if(isTest) printSearchResult(null, 0, exploredStep);
        return null;
    }

    /**
     * Initialize the frontier
     */
    @Override
    protected void initFrontier() {
        accumulatedFrontierSize = 0;
        maxFrontierSize = 0;
        exploredSize = 0;

        frontA = new LinkedList<>();
        frontB = new LinkedList<>();
        exploredA = new HashMap<>();
        exploredB = new HashMap<>();
    }

    /**
     * Get the expanded nodes from the current node
     * @param node
     * @return
     */
    List<Node> getExpandedNodes(Node node) {
        List<String> actions = problem.getAllowedActions(node.getState());
        actions = sortAction(node.getState(), actions);
        List<Node> expandedNodes = new ArrayList<>();
        for (String action : actions) {
            // get the next state
            PolarCoord nextState = problem.transition(node.getState(), action);
            // get the cost of the action
            double cost = node.getCost() + problem.actionCost(node.getState(), action);
            // create a child node
            Node expandedNode = new Node(nextState, node, action, cost);
            // set the depth of the child node
            expandedNode.setDepth(expandedNode.getParent().getDepth() + 1); 
            expandedNodes.add(expandedNode);
        }
        return expandedNodes;
    }

    /**
     * Add node to the frontier
     * @param node
     * @param frontier
     */
    void addNodeToFrontier(Node node, Deque<Node> frontier) {
        // If the node is already explored, do not add it to the frontier
        if (exploredA.containsKey(node.getState())
            || containsStateInFrontier(node.getState(), frontier)
        )  return;

        frontier.addLast(node);
    }

    /**
     * Get the next node from the frontier
     * @param frontier
     * @return
     */
    protected Node getNextNode(Deque<Node> frontier) {
        return frontier.removeFirst(); 
    }

    /**
     * Construct the path from start to goal
     */
    @ Override
    List<PolarCoord> constructPath(Node meetNode) {
        // forward part: start → ... → meetA
        List<PolarCoord> path = new ArrayList<>();
        Node cur = exploredA.get(meetNode.getState());
        while (cur != null) {
            path.add(cur.getState());
            cur = cur.getParent();
        }
        Collections.reverse(path);

        // backward part : backwardB's parent → ... → goal
        cur = exploredB.get(meetNode.getState()).getParent(); // 跳过重复的 meet 节点
        while (cur != null) {
            path.add(cur.getState());
            cur = cur.getParent();
        }
        return path;
    }

    /**
     * Check if the state is in the frontier
     * @param state
     * @param frontier
     * @return
     */
    protected boolean containsStateInFrontier(PolarCoord state, Deque<Node> frontier) {
        for (Node node : frontier) {
            if (node.getState().equals(state)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Print the frontier
     * @param frontier
     */
    void printFrontier(Deque<Node> frontier) {
        System.out.print("[");
        for (Node node : frontier) {
            System.out.print(node.getState());
            if (isInformedAlgorithm()) System.out.print(String.format("%.3f",node.getFScore()));
            if (node != frontier.getLast()) System.out.print(",");
        }
        System.out.print("]");
    }


    @Override
    Node getNextNode() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getNextNode'");
    }
    @Override
    void addNodeToFrontier(Node node) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addNodeToFrontier'");
    }
    @Override
    boolean isFrontierEmpty() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'isFrontierEmpty'");
    }
    @Override
    Deque<Node> prepareFrontier2Print() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'prepareFrontier2Print'");
    }
    @Override
    boolean containsStateInFrontier(PolarCoord state) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'containsStateInFrontier'");
    }

}
