import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.Test;

public class DFSTest extends SearchAlgorithmTest {
    @Override
    protected SearchAlgorithm getAlgorithm() {
        return DFS.getInstance();
    }
    
    @Override
    protected String getAlgorithmName() {
        return "DFS";
    }
    
    @Test
    public void testTieBreakingEffect() {
        PolarCoord start = new PolarCoord(2, 45);
        PolarCoord goal = new PolarCoord(2, 135);
        
        // using tie-breaking
        SearchProblem problemWithTie = new SearchProblem(start, goal, 5, true);
        SearchAlgorithm.isTest = false; //  disable detailed output
        List<PolarCoord> pathWithTie = getAlgorithm().search(problemWithTie);
        
        // using no tie-breaking
        SearchProblem problemWithoutTie = new SearchProblem(start, goal, 5, false);
        List<PolarCoord> pathWithoutTie = getAlgorithm().search(problemWithoutTie);
        
        // verify that both paths are found
        assertNotNull(pathWithTie);
        assertNotNull(pathWithoutTie);
        
        // because of the nature of DFS, it may find the same path even with different tie-breaking
        // Here we only ensure that a path is found, but not necessarily different
    }
}
