import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * General search algorithm base class
 */
public abstract class SearchAlgorithm {
    static public boolean isTest = true; // for test

    // need to be implemented in all algorithms
    abstract void initFrontier();   // [all] create frontier
    abstract Node getNextNode();    // [all] explore net node in frontier
    abstract void addNodeToFrontier(Node node);     // [all] add node to frontier
    abstract boolean isFrontierEmpty();             // [all] check if frontier is empty
    abstract Deque<Node> prepareFrontier2Print();   // [all] prepare frontier for print
    abstract boolean containsStateInFrontier(PolarCoord state); // [all] check if state in frontier

    // need to be implemented in some algorithms
    boolean equalsLastFrontier() {return false;}        // [SMAStar] 
    void setLastFrontier() {}                           // [SMAStar] set last frontier
    void shrinkFrontier() {}                            // [SMAStar], shrink the frontier
    double infinite() {return 0;}                       // [SMAStar] get infinite value 

    // some default values
    boolean isInformedAlgorithm() {return false;}       // [A*, SMAStar]
    boolean requiredSortAction() {return false;}        // [BFS, DFS]
    boolean requiredActionsReverse() {return false;}    // [DFS]
    

    SearchProblem problem;
    Set<PolarCoord> explored;
    int exploredSize = 0; // size of the explored set
    int exploredStep = 0; // number of explored nodes
    int accumulatedFrontierSize = 0; // size of the frontier
    int maxFrontierSize = 0; // size of the frontier

    Node root = null; // root node

    /**
     * Search the path from start to goal
     * @param problem
     * @return
     */
    public List<PolarCoord> search(SearchProblem problem) {
        // INITIALIZE
        accumulatedFrontierSize = 0; // size of the frontier
        maxFrontierSize = 0; // size of the frontier
        exploredSize = 0; // size of the explored set

        // 1. initialize the search problem
        this.problem = problem;

        // 2. initialize the search algorithm， set this.frontier
        initFrontier();

        // 3. initialize the explored set
        exploredStep = 0;
        explored = new HashSet<>();     // record explored states

        // 2. add the start node to the frontier
        root = new Node(problem.getInitialState(), null, null, 0.0); // create the root node
        root.setDepth(1); // set the depth of the root node
        addNodeToFrontier(root);  // add initial node

        
        
        // START SEARCH
        while (!isFrontierEmpty()) {
            // [SMA*] if the frontier is empty, stop the search
            if (this instanceof SMAStar && equalsLastFrontier()) break;

            // [TEST] for test, print the frontier
            if (isTest) printFrontier(prepareFrontier2Print());

            // 1. explore the next node in frontier
            Node node = getNextNode();     // get the next expanded node in frontier
            exploredStep++; // increase the number of explored nodes
            // [except SMA*] record state of node will be explored, SMA* not use
            if (!(this instanceof SMAStar)) explored.add(node.getState());
            exploredSize = explored.size(); // update the size of the explored set

            // record the size of the frontier
            int frontierSize = prepareFrontier2Print().size();
            if (frontierSize > maxFrontierSize) maxFrontierSize = frontierSize;
            accumulatedFrontierSize += frontierSize;

            // 2. check if the node is the goal state, if so, find and reture the path
            if (problem.isGoalState(node.getState())) {
                // find the goal state, and construct the path to the goal state
                List<PolarCoord> path = constructPath(node);
                // [TEST] print the path
                if (isTest) printSearchResult(path, node.getCost(), exploredStep);
                return path;
            }

            // [SMA*] for SMAStar, if the node is infinite, fail
            if (this instanceof SMAStar && node.getFScore() == infinite()) break;
            // [SMA*] for SMAStar, if the node is a leaf node, set the last frontier
            if (this instanceof SMAStar) setLastFrontier(); 

            // 3. get the allowed actions from the current state
            List<String> actions = problem.getAllowedActions(node.getState());

            // [...] need to sort the actions
            if (requiredSortAction()) actions = sortAction(node.getState(), actions);

            // [DFS] need to add child nodes in reverse order
            if (requiredActionsReverse()) actions = actions.reversed();
            
            // 4. build expand the node, prepare for adding to the frontier
            List<Node> expandedNodes = new ArrayList<>(); // list of child nodes
            if (!(this instanceof SMAStar) || node.forgotten.isEmpty()) 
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

            // [SMA*] if current node has forgotten child nodes
            // if this instanceof SMAStar && !node.forgotten.isEmpty()
            else expandedNodes = node.forgotten; // use the forgotten child nodes

            List<Node> copy = new ArrayList<>(expandedNodes);
            for (Node expandedNode : copy) {
                addNodeToFrontier(expandedNode);
            }

            if (this instanceof SMAStar) shrinkFrontier();
        }
        
        // no solution found
        if(isTest) printSearchResult(null, 0, exploredStep);  // [TEST]
        return null;
    }

    /** Sort actions based on the distance and angle of the next state */
    List<String> sortAction(PolarCoord state, List<String> actions) {
        
        if (problem.isUseTieBreaking()) {
            // using tie-breaking
            Collections.sort(actions, (a1, a2) -> {
                PolarCoord next1 = problem.transition(state, a1);
                PolarCoord next2 = problem.transition(state, a2);

                if (next1.getDistance() != next2.getDistance()) {
                    return Integer.compare(next1.getDistance(), next2.getDistance());
                }
                return Integer.compare(next1.getAngle(), next2.getAngle());
            });
        }
        return actions;
    }

    /**
     * Print the frontier
     * @param frontier
     */
    void printFrontier(Deque<Node> frontier) {  // print e.g. [(1:45),(2:0)] / [(2:0)0.000,(1:45)1.474]
        System.out.print("[");
        for (Node node : frontier) {
            System.out.print(node.getState());
            if (isInformedAlgorithm()) System.out.print(String.format("%.3f",node.getFScore()));
            if (node != frontier.getLast()) System.out.print(",");
        }
        System.out.println("]");
    }

    /**
     * Print the search result
     * @param path
     * @param cost
     * @param exploredCount
     */
    void printSearchResult(List<PolarCoord> path,double cost, int exploredCount) {
        // print the path
        if (path != null) {
            for (PolarCoord state : path) {
                System.out.print(state);
            }
            System.out.println();
            
            // print the cost
            System.out.printf("%.3f%n", cost);
        } else {
            System.out.println("fail");
        }
        
        // print the explored count
        System.out.println(exploredCount);
    }
    
    /**
     * Construct the path from the goal node to the initial node
     * @param node
     * @return
     */
    List<PolarCoord> constructPath(Node node) {
        // List<String> actions = new ArrayList<>();
        List<PolarCoord> states = new ArrayList<>();
        
        // from goal node to initial node
        Node current = node;
        while (current != null) {
            states.add(0, current.getState());
            // if (current.getAction() != null) {
            //     actions.add(0, current.getAction());
            // }
            current = current.getParent();
        }
        
        // return actions; this can reture actions if needed
        return states; // return the path
    }
}
