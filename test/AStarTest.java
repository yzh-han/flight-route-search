import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.Test;

public class AStarTest extends SearchAlgorithmTest {
    @Override
    protected SearchAlgorithm getAlgorithm() {
        return AStar.getInstance();
    }
    
    @Override
    protected String getAlgorithmName() {
        return "AStar";
    }
    
    @Test
    public void testOptimalityCost() {
        // A* Should find the same optimal solution as UCS
        PolarCoord start = new PolarCoord(7, 270);
        PolarCoord goal = new PolarCoord(7, 90);
        SearchProblem problem = new SearchProblem(start, goal, 10, true);
        
        SearchAlgorithm.isTest = false; // disable detailed output
        List<PolarCoord> aStarPath = getAlgorithm().search(problem);
        List<PolarCoord> ucsPath = UCS.getInstance().search(problem);
        
        assertNotNull(aStarPath);
        assertNotNull(ucsPath);
        
        double aStarCost = pathCalculator.calculatePathCost(aStarPath, problem);
        double ucsCost = pathCalculator.calculatePathCost(ucsPath, problem);
        
        // A* should find the same optimal path as UCS
        assertEquals(ucsCost, aStarCost, 0.001, 
                "A* should find the same optimal path as UCS");
    }
}
