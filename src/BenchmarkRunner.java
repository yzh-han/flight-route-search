import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class BenchmarkRunner {
    // test cases from the assignment appendix
    private static final int[][] TEST_CASES = {
        // {planetSize, startDistance, startAngle, goalDistance, goalAngle}
        {5, 2, 0, 2, 135},     // ID 1
        {5, 1, 180, 4, 180},   // ID 2
        {5, 1, 315, 4, 45},    // ID 3
        {5, 3, 90, 0, 0},      // ID 4 - can not reach
        {8, 1, 135, 5, 315},   // ID 5
        {8, 4, 0, 7, 90},      // ID 6
        {8, 6, 270, 0, 45},    // ID 7 - can not reach
        {10, 9, 225, 2, 45},   // ID 8
        {10, 2, 45, 9, 225},   // ID 9
        {10, 7, 270, 7, 90},    // ID 10
        // {1000, 7, 270, 700, 90}    // ID 11
    };
    
    // algoorithms to be tested
    private static final SearchAlgorithm[] ALGORITHMS = {
        DFS.getInstance(),
        BFS.getInstance(),
        UCS.getInstance(),
        BestF.getInstance(),
        AStar.getInstance(),
        SMAStar.getInstance(),
        BidirectionalBFS.getInstance()
    };
    
    // repeat count for each test case
    private static final int REPEAT_COUNT = 5;
    
    // write the performance metrics to a CSV file
    private static void writeResultsToCSV(BenchmarkResult[][][] results) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("../results.csv"))) {
            // header
            writer.print("TestCase,PlanetSize,StartCoord,GoalCoord,TieBreaking,Algorithm,Success,PathLength,PathCost,StepsCount,ExploredSize,AverageFrontierSize,MaxFrontierSize,ExecutionTime(ms)\n");
            // averageFrontierSize, MaxFrontierSize, MemoryUsed(B)
            // write each test case result
            for (int t = 0; t < 2; t++) {
                String tieInfo = t == 0 ? "Tie" : "NoTie";
                for (int i = 0; i < TEST_CASES.length; i++) {
                    int[] testCase = TEST_CASES[i];
                    String testInfo = String.format("ID%d,%d,(%d:%d),(%d:%d)", 
                            i+1, testCase[0], testCase[1], testCase[2], testCase[3], testCase[4]);
                    
                    for (int j = 0; j < ALGORITHMS.length; j++) {
                        BenchmarkResult result = results[t][i][j];
                        String algName = ALGORITHMS[j].getClass().getSimpleName();
                        
                        writer.printf("%s,%s,%s,%b,%.1f,%.3f,%d,%d,%.1f,%d,%.3f\n", 
                                testInfo, tieInfo, algName, result.success, result.pathLength, 
                                result.pathCost, result.stepsCount, result.nodesExplored,
                                result.averageFrontierSize, result.maxFrontierSize, result.executionTime);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error writing to results.csv: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {

        // warm up JIT, to get more reliable results
        runTest(DFS.getInstance(), 10, new PolarCoord(-5,0), new PolarCoord(5,180), true);

        System.out.println("Starting performance benchmark for search algorithms...");
        
        // disable detailed output for testing
        SearchAlgorithm.isTest = false;
        
        // store results for each test case and algorithm
        BenchmarkResult[][][] results = new BenchmarkResult[2][TEST_CASES.length][ALGORITHMS.length];
        
        boolean tie = true;

        // execute each test case
        for (int t = 0; t < 2; t++) {
            if (t == 0)  System.out.println("\nTesting with tie breaking...");
            else {
                System.out.println("\nTesting without tie breaking...");
                tie = false;
            }
        
        
            for (int i = 0; i < TEST_CASES.length; i++) {
                int[] testCase = TEST_CASES[i];
                int planetSize = testCase[0];
                PolarCoord start = new PolarCoord(testCase[1], testCase[2]);
                PolarCoord goal = new PolarCoord(testCase[3], testCase[4]);
                
                System.out.printf("\nTest Case ID%d: Oedipus %d, (%d:%d) -> (%d:%d)\n", 
                        i+1, planetSize, start.getDistance(), start.getAngle(), 
                        goal.getDistance(), goal.getAngle());
                
                for (int j = 0; j < ALGORITHMS.length; j++) {
                    SearchAlgorithm algorithm = ALGORITHMS[j];
                    
                    // accumulate results to get more reliable results
                    BenchmarkResult accResult = new BenchmarkResult();
                    
                    // repeat the test for each algorithm
                    for (int rep = 0; rep < REPEAT_COUNT; rep++) {
                        BenchmarkResult runResult = runTest(algorithm, planetSize, start, goal, tie);
                        
                        // accumulate results
                        accResult.success |= runResult.success;
                        if (runResult.success) {
                            accResult.pathLength += runResult.pathLength;
                            accResult.pathCost += runResult.pathCost;
                        }
                        accResult.nodesExplored += runResult.nodesExplored;
                        accResult.stepsCount += runResult.stepsCount;
                        accResult.executionTime += runResult.executionTime;
                        accResult.averageFrontierSize += runResult.averageFrontierSize;

                        accResult.maxFrontierSize = Math.max(accResult.maxFrontierSize, runResult.maxFrontierSize);

                    }
                    
                    // calculate average results
                    if (accResult.success) {
                        accResult.pathLength /= REPEAT_COUNT;
                        accResult.pathCost /= REPEAT_COUNT;
                    }
                    accResult.nodesExplored /= REPEAT_COUNT;
                    accResult.stepsCount /= REPEAT_COUNT;
                    accResult.executionTime /= REPEAT_COUNT;
                    accResult.averageFrontierSize /= REPEAT_COUNT;

                    
                    // save results
                    results[t][i][j] = accResult;
                    
                    // print results
                    // printf("%-7s: %-7s, Cost: %-6.3f, Explored: %-3d, Time: %.3f ms%n",
                    System.out.printf(
                            "  %-17s: %s, Length: %6.1f, Cost: %8.3f, Steps: %5d, ExploredSize: %5d, aveFronSize: %5.1f , maxFronSize: %4d , Time: %7.3f ms\n",
                            algorithm.getClass().getSimpleName(),
                            accResult.success ? "Success" : "Failure",
                            accResult.pathLength,
                            accResult.pathCost,
                            accResult.stepsCount,
                            accResult.nodesExplored,
                            accResult.averageFrontierSize,
                            accResult.maxFrontierSize,
                            accResult.executionTime);
                }
            }
        }
        
        // save results to CSV
        writeResultsToCSV(results);
        System.out.println("\nResults saved to results.csv");
    }
    
    /**
     * execute once
     */
    private static BenchmarkResult runTest(SearchAlgorithm algorithm, int planetSize, PolarCoord start, PolarCoord goal, boolean tie) {
        SearchProblem problem = new SearchProblem(start, goal, planetSize, tie);
        
        BenchmarkResult result = new BenchmarkResult();
    

        // record start time
        long startTime = System.nanoTime();
        
        // execute the search algorithm
        List<PolarCoord> path = algorithm.search(problem);
        
        // record end time
        long endTime = System.nanoTime();

        result.executionTime = (endTime - startTime) / 1_000_000.0; // transform to milliseconds
        
        // record other results
        result.success = (path != null);
        result.stepsCount = algorithm.exploredStep;
        result.maxFrontierSize = algorithm.maxFrontierSize;

        if (algorithm.exploredStep != 0) result.averageFrontierSize = algorithm.accumulatedFrontierSize/algorithm.exploredStep;
        else result.averageFrontierSize = algorithm.accumulatedFrontierSize;
        
        // for BidirectionalBFS, the explored node number is twice steps
        if (algorithm instanceof SMAStar) {
            result.nodesExplored = 0;
        } else {
            result.nodesExplored = algorithm.exploredSize;
        }
        
        if (result.success) {
            result.pathLength = path.size();
            result.pathCost = calculatePathCost(path, problem);
        }
        
        return result;
    }
    
    /**
     * calculate the path cost
     */
    private static double calculatePathCost(List<PolarCoord> path, SearchProblem problem) {
        if (path == null || path.size() <= 1) return 0.0;
        
        double totalCost = 0.0;
        for (int i = 0; i < path.size() - 1; i++) {
            PolarCoord current = path.get(i);
            PolarCoord next = path.get(i + 1);
            
            for (String action : problem.getAllowedActions(current)) {
                if (problem.transition(current, action).equals(next)) {
                    totalCost += problem.actionCost(current, action);
                    break;
                }
            }
        }
        
        return totalCost;
    }
    
    /**
     * store the benchmark result
     */
    static class BenchmarkResult {
        boolean success = false;
        double pathLength = 0;
        double pathCost = 0;
        int nodesExplored = 0;  // explored nodes
        int stepsCount = 0;     // explored steps
        int maxFrontierSize = 0; // max frontier size
        double averageFrontierSize = 0; // accumulated frontier size
        double executionTime = 0;
    }
}
