import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

public class UCSTest extends SearchAlgorithmTest {
    @Override
    protected SearchAlgorithm getAlgorithm() {
        return UCS.getInstance();
    }
    
    @Override
    protected String getAlgorithmName() {
        return "UCS";
    }
    
    @Test
    public void testOptimalCostPath() {
        // UCS should find the optimal path with minimal cost
        PolarCoord start = new PolarCoord(1, 315);
        PolarCoord goal = new PolarCoord(4, 45);
        SearchProblem problem = new SearchProblem(start, goal, 5, true);
        
        List<PolarCoord> ucsPath = getAlgorithm().search(problem);
        List<PolarCoord> bfsPath = BFS.getInstance().search(problem);
        
        assertNotNull(ucsPath);
        assertNotNull(bfsPath);
        
        double ucsCost = pathCalculator.calculatePathCost(ucsPath, problem);
        double bfsCost = pathCalculator.calculatePathCost(bfsPath, problem);
        
        // UCS should find the path with minimal cost, lower or equal to BFS
        assertTrue(ucsCost <= bfsCost + 0.001, // allow a small margin of error
                "UCS should find the path with minimal cost");
    }
}
