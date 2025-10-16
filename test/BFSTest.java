import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

public class BFSTest extends SearchAlgorithmTest {
    @Override
    protected SearchAlgorithm getAlgorithm() {
        return BFS.getInstance();
    }
    
    @Override
    protected String getAlgorithmName() {
        return "BFS";
    }
    
    @Test
    public void testShortestPath() {
        // BFS should find the shortest path
        PolarCoord start = new PolarCoord(2, 45);
        PolarCoord goal = new PolarCoord(4, 180);
        SearchProblem problem = new SearchProblem(start, goal, 5, true);
        
        List<PolarCoord> path = getAlgorithm().search(problem);
        
        assertNotNull(path);
        
        // verify the path is the shortest
        int pathSteps = path.size() - 1; // number of steps is number of nodes - 1
        
        // try DFS for the same problem
        List<PolarCoord> dfsPath = DFS.getInstance().search(problem);
        
        // BFS should find a path with fewer or equal steps than DFS
        assertTrue(pathSteps <= dfsPath.size() - 1, 
                "BFS should find the shortest path in terms of steps");
    }
}
