import java.util.List;

import org.junit.jupiter.api.Test;

public class AppendixPathsTest {
    private final int[][] testCases = {
        {5, 2, 0, 2, 135},     // ID 1
        {5, 1, 180, 4, 180},   // ID 2
        {5, 1, 315, 4, 45},    // ID 3
        {5, 3, 90, 0, 0},      // ID 4
        {8, 1, 135, 5, 315},   // ID 5
        {8, 4, 0, 7, 90},      // ID 6
        {8, 6, 270, 0, 45},    // ID 7
        {10, 9, 225, 2, 45},   // ID 8
        {10, 2, 45, 9, 225},   // ID 9
        {10, 7, 270, 7, 90}    // ID 10
    };
    
    private SearchAlgorithm[] algorithms = {
        DFS.getInstance(),
        BFS.getInstance(),
        UCS.getInstance(),
        BestF.getInstance(),
        AStar.getInstance(),
        SMAStar.getInstance(),
        BidirectionalBFS.getInstance()
    };
    
    @Test
    public void testAllAlgorithmsOnAppendixPaths() {
        for (int[] testCase : testCases) {
            int planetSize = testCase[0];
            PolarCoord start = new PolarCoord(testCase[1], testCase[2]);
            PolarCoord goal = new PolarCoord(testCase[3], testCase[4]);
            
            SearchProblem problem = new SearchProblem(start, goal, planetSize, true);
            
            System.out.println("Testing path: " + start + " to " + goal + " on Oedipus " + planetSize);
            
            for (SearchAlgorithm algorithm : algorithms) {
                SearchAlgorithm.isTest = false; // disable detailed output
                
                long startTime = System.nanoTime();
                List<PolarCoord> path = algorithm.search(problem);
                long endTime = System.nanoTime();
                
                boolean success = path != null;
                double cost = 0;
                if (success) {
                    TestPathCalculator calculator = new TestPathCalculator();
                    cost = calculator.calculatePathCost(path, problem);
                }
                
                System.out.printf("%-7s: %-7s, Cost: %-6.3f, Explored: %-3d, Time: %.3f ms%n",
                        algorithm.getClass().getSimpleName(),
                        success ? "Success" : "Fail",
                        cost,
                        algorithm.exploredStep,
                        (endTime - startTime) / 1_000_000.0);
                
                // special case for unreachable paths
                // if (testCase[3] == 0 && testCase[4] == 0) {
                //     assertNull(path, algorithm.getClass().getSimpleName() + 
                //             " should return null for impossible path to pole");
                // } else {
                //     assertNotNull(path, algorithm.getClass().getSimpleName() + 
                //             " should find a path for " + start + " to " + goal);
                // }
            }
            System.out.println();
        }
    }
}
