import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;


public abstract class SearchAlgorithmTest {
    protected abstract SearchAlgorithm getAlgorithm();
    protected abstract String getAlgorithmName();
    
    protected TestPathCalculator pathCalculator;
    
    @BeforeEach
    public void setUp() {
        pathCalculator = new TestPathCalculator();
    }
    
    // shared test cases, will be run for all algorithms
    @Test
    public void testPathToGoal() {
        PolarCoord start = new PolarCoord(2, 45);
        PolarCoord goal = new PolarCoord(1, 180);
        SearchProblem problem = new SearchProblem(start, goal, 5, true);
        
        getAlgorithm().isTest = false; // disable detailed output


        List<PolarCoord> path = getAlgorithm().search(problem);
        
        assertNotNull(path, getAlgorithmName() + " failed to find a path");
        assertEquals(start, path.get(0), "Path should start at the start state");
        assertEquals(goal, path.get(path.size()-1), "Path should end at the goal state");
        
        // test continuity
        assertTrue(pathCalculator.isValidPath(path, problem), "Path should be valid");
    }
    
    // shared test cases, will be run for all algorithms
    @Test
    public void testImpossiblePath() {
        PolarCoord start = new PolarCoord(2, 45);
        PolarCoord goal = new PolarCoord(0, 0); // [0, 0] is unreachable
        SearchProblem problem = new SearchProblem(start, goal, 5, true);

        getAlgorithm().isTest = false; // disable detailed output
        
        List<PolarCoord> path = getAlgorithm().search(problem);
        
        assertNull(path, getAlgorithmName() + " should return null for impossible paths");
    }
}
