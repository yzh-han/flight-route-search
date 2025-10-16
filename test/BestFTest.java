import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.Test;

public class BestFTest extends SearchAlgorithmTest {
    @Override
    protected SearchAlgorithm getAlgorithm() {
        return BestF.getInstance();
    }
    
    @Override
    protected String getAlgorithmName() {
        return "BestF";
    }
    
    @Test
    public void testHeuristicBasedExpansion() {
        // BestF should expand nodes based on heuristic values
        PolarCoord start = new PolarCoord(2, 45);
        PolarCoord goal = new PolarCoord(9, 225);
        SearchProblem problem = new SearchProblem(start, goal, 10, true);
        
        List<PolarCoord> path = getAlgorithm().search(problem);
        
        assertNotNull(path, "BestF should find a path if one exists");
        
        // BestF does not guarantee the optimal path, but should find a path
        assertEquals(goal, path.get(path.size()-1), "Path should reach the goal");
    }
}
