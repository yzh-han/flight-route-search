import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

public class BidirectionalBFSTest extends SearchAlgorithmTest {
    @Override
    protected SearchAlgorithm getAlgorithm() {
        return BidirectionalBFS.getInstance();
    }
    
    @Override
    protected String getAlgorithmName() {
        return "BidBFS";
    }
    
    @Test
    public void testBidirectionalSearch() {
        // test basic function of BidirectionalSearch
        PolarCoord start = new PolarCoord(2, 45);
        PolarCoord goal = new PolarCoord(4, 180);
        SearchProblem problem = new SearchProblem(start, goal, 5, true);
        
        List<PolarCoord> path = getAlgorithm().search(problem);
        
        assertNotNull(path, "BidirectionalBFS should find a path if one exists");
        assertEquals(start, path.get(0), "Path should start at the start state");
        assertEquals(goal, path.get(path.size()-1), "Path should end at the goal state");
        
        // verify the path is continuous
        assertTrue(pathCalculator.isValidPath(path, problem), "Path should be valid");
    }
    
    @Test
    public void testCompareWithStandardBFS() {
        // compare the performance of BidirectionalBFS and BFS
        PolarCoord start = new PolarCoord(7, 270);
        PolarCoord goal = new PolarCoord(7, 90);
        SearchProblem problem = new SearchProblem(start, goal, 10, true);
        
        SearchAlgorithm.isTest = false; // disable detailed output
        
        long startTimeBidi = System.nanoTime();
        List<PolarCoord> bidiPath = getAlgorithm().search(problem);
        long endTimeBidi = System.nanoTime();
        double bidiTime = (endTimeBidi - startTimeBidi) / 1_000_000.0; // transform to milliseconds
        
        long startTimeBFS = System.nanoTime();
        List<PolarCoord> bfsPath = BFS.getInstance().search(problem);
        long endTimeBFS = System.nanoTime();
        double bfsTime = (endTimeBFS - startTimeBFS) / 1_000_000.0; // transform to milliseconds
        
        
        assertNotNull(bidiPath, "BidirectionalBFS should find a path");
        assertNotNull(bfsPath, "BFS should find a path");
        
        double bidiCost = pathCalculator.calculatePathCost(bidiPath, problem);
        double bfsCost = pathCalculator.calculatePathCost(bfsPath, problem);
        
        // output the performance comparison
        System.out.println("BidirectionalBFS vs BFS Performance:");
        System.out.printf("BidirectionalBFS: Cost=%.3f, ExploredStep=%d, Time=%.3f ms\n",
                bidiCost, ((BidirectionalBFS)getAlgorithm()).exploredStep, bidiTime);
        System.out.printf("BFS: Cost=%.3f, ExploredStep=%d, Time=%.3f ms\n",
                bfsCost, BFS.getInstance().exploredStep, bfsTime);
        
        // both paths should be valid
        assertTrue(pathCalculator.isValidPath(bidiPath, problem), "BidirectionalBFS path should be valid");
    }
}
