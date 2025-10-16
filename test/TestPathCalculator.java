import java.util.List;

public class TestPathCalculator {
    /**
     * check if the path is valid, next node can be reached from current node
     */
    public boolean isValidPath(List<PolarCoord> path, SearchProblem problem) {
        if (path == null || path.size() <= 1) return true;
        
        for (int i = 0; i < path.size() - 1; i++) {
            PolarCoord current = path.get(i);
            PolarCoord next = path.get(i + 1);
            
            boolean connected = false;
            for (String action : problem.getAllowedActions(current)) {
                if (problem.transition(current, action).equals(next)) {
                    connected = true;
                    break;
                }
            }
            
            if (!connected) return false;
        }
        
        return true;
    }
    
    /**
     * calculate the cost of the path
     */
    public double calculatePathCost(List<PolarCoord> path, SearchProblem problem) {
        if (path == null || path.size() <= 1) return 0.0;
        
        double cost = 0.0;
        for (int i = 0; i < path.size() - 1; i++) {
            PolarCoord current = path.get(i);
            PolarCoord next = path.get(i + 1);
            
            for (String action : problem.getAllowedActions(current)) {
                if (problem.transition(current, action).equals(next)) {
                    cost += problem.actionCost(current, action);
                    break;
                }
            }
        }
        
        return cost;
    }
}