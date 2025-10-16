import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;

public class SMAStarTest extends SearchAlgorithmTest {
    @Override
    protected SearchAlgorithm getAlgorithm() {
        return SMAStar.getInstance();
    }
    
    @Override
    protected String getAlgorithmName() {
        return "SMAStar";
    }
    
    @Test
    public void testMemoryConstraint() {
        // Test SMA* under memory constraints
        PolarCoord start = new PolarCoord(4, 225);
        PolarCoord goal = new PolarCoord(2, 45);
        SearchProblem problem = new SearchProblem(start, goal, 5, true);
        
        ((SMAStar)(getAlgorithm())).setMaxMemory(2); // set memory limit to 2

        List<PolarCoord> path = getAlgorithm().search(problem);
        
        assertNull(path, "SMA* should not find a path even with memory constraints");
    }
    
    @Test
    public void testComparisonWithAStarLargeMemory() {
        // when memory is sufficient, SMA* should behave similarly to A*
        PolarCoord start = new PolarCoord(1, 135);
        PolarCoord goal = new PolarCoord(5, 315);
        
        // using large memory limit for SMA*
        ((SMAStar)(getAlgorithm())).setMaxMemory(100); // set memory limit to 100
        SearchProblem problemLarge = new SearchProblem(start, goal, 20, true);
        
        SearchAlgorithm.isTest = false; // disable detailed output
        List<PolarCoord> smaPath = getAlgorithm().search(problemLarge);
        List<PolarCoord> aStarPath = AStar.getInstance().search(problemLarge);
        
        assertNotNull(smaPath);
        assertNotNull(aStarPath);
        
        double smaCost = pathCalculator.calculatePathCost(smaPath, problemLarge);
        double aStarCost = pathCalculator.calculatePathCost(aStarPath, problemLarge);
        
        // when memory is sufficient, SMA* should find a similar cost path as A*
        assertEquals(aStarCost, smaCost, 0.001, 
                "With sufficient memory, SMA* should find similar cost path as A*");
    }
}
