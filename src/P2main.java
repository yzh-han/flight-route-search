import java.util.List;

public class P2main 
{
    private static void printInvalidAndExit() {
		System.out.println("Invalid arguments!");
		System.out.println("Usage: java P2main <DFS|BFS|UCS|AStar|BestF|SMAStar|...> <N> <d_s,angle_s> <d_g,angle_g> [no-tie]");
		System.exit(1);
	 }

	public static void main(String[] args) {
		// check arguments
        if (args.length < 4 || args.length > 5) {
            printInvalidAndExit();
        }
        else if (args.length == 5 && !args[4].equals("no-tie")) {
            printInvalidAndExit();
        }

        try {
            // get algorithm type
            String algorithm = args[0];
            if (!isValidAlgorithm(algorithm)) {
                printInvalidAndExit();
            }

            // get planet size
            int planetSize;
            try {
                planetSize = Integer.parseInt(args[1]);
                if (planetSize <= 0) {
                    printInvalidAndExit();
                }
            } catch (NumberFormatException e) {
                printInvalidAndExit();
                return; // will not reach here
            }

            // get start coordinates
            PolarCoord startCoord = parseCoordinate(args[2]);
            if (startCoord == null || !isValidCoordinate(startCoord, planetSize)) {
                printInvalidAndExit();
            }

            // get goal coordinates
            PolarCoord goalCoord = parseCoordinate(args[3]);
            if (goalCoord == null || !isValidCoordinate(goalCoord, planetSize)) {
                printInvalidAndExit();
            }

            // check if tie-breaking is used
            boolean useTieBreaking = true;
            if (args.length > 4 && "no-tie".equals(args[4])) {
                useTieBreaking = false;
            }

            // create search problem instance
            SearchProblem problem = new SearchProblem(startCoord, goalCoord, planetSize, useTieBreaking);

            // print problem information
            System.out.println("World: Oedipus " + problem.getPlanetSize());
            System.out.println("Departure airport -- Start: " + problem.getInitialState().getDistance() + ":" + problem.getInitialState().getAngle());
            System.out.println("Destination airport -- Goal: " + problem.getGoalState().getDistance() + ":" + problem.getGoalState().getAngle());
            System.out.println("Search algorithm: " + algorithm);

            // execute search algorithm
            List<PolarCoord> path = null;
            switch (algorithm) {
                case "DFS":
                    path = DFS.getInstance().search(problem);
                    break;
                case "BFS":
                    path = BFS.getInstance().search(problem);
                    break;
                case "UCS":
                    path = UCS.getInstance().search(problem);
                    break;
                case "BestF":
                    path = BestF.getInstance().search(problem);
                    break;
                case "AStar":
                    path = AStar.getInstance().search(problem);
                    break;
                case "SMAStar":
                    path = SMAStar.getInstance().search(problem);
                    break;
                case "BidirectionalBFS":
                    path = BidirectionalBFS.getInstance().search(problem);
                    break;
                default:
                    // add other algorithms here
                    System.out.println("Algorithm not implemented yet: " + algorithm);
                    System.exit(1);
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            printInvalidAndExit();
        }
    }

    // check if the algorithm is valid
    private static boolean isValidAlgorithm(String algorithm) {
        return algorithm.equals("DFS") || algorithm.equals("BFS") || algorithm.equals("UCS") ||
               algorithm.equals("AStar") || algorithm.equals("BestF") || algorithm.equals("SMAStar")
               || algorithm.equals("BidirectionalBFS");
    }

    // coordinate to "d:angle"
    private static PolarCoord parseCoordinate(String coordStr) {
        try {
            String[] parts = coordStr.split(":");
            if (parts.length != 2) {
                return null;
            }
            
            int distance = Integer.parseInt(parts[0]);
            int angle = Integer.parseInt(parts[1]);
            
            // check angle valid（0, 45, 90, 135, 180, 225, 270, 315）
            if (angle % 45 != 0 || angle < 0 || angle >= 360) {
                return null;
            }
            
            return new PolarCoord(distance, angle);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // check if the coordinate is valid
    private static boolean isValidCoordinate(PolarCoord coord, int planetSize) {
        // distance must be in range [0, planetSize)
        if (coord.getDistance() < 0 || coord.getDistance() >= planetSize) {
            return false;
        }
        return true;
	}
}
