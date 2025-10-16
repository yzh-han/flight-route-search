    import java.util.ArrayList;
    import java.util.List;

    /**
     * SearchProblem
     */
    public class SearchProblem {
        private PolarCoord initialState;
        private PolarCoord goalState;
        private int planetSize; // N
        private boolean useTieBreaking;

        /**
         * Constructor with parameters
         * @param initialState
         * @param goalState
         * @param planetSize
         * @param useTieBreaking
         */
        public SearchProblem(PolarCoord initialState, PolarCoord goalState, int planetSize, boolean useTieBreaking) {
            this.initialState = initialState;
            this.goalState = goalState;
            this.planetSize = planetSize;
            this.useTieBreaking = useTieBreaking;
        }

        /**
         * Constructor with parameters
         * @param initialState
         * @param goalState
         * @param planetSize
         */
        public SearchProblem (PolarCoord initialState, PolarCoord goalState, int planetSize) {
            this(initialState, goalState, planetSize, false);
        }

        /**
         * get allowed actions
         * @param state
         * @return allowed actions
         */
        public List<String> getAllowedActions(PolarCoord state) {
            List<String> actions = new ArrayList<>();
            
            // North, decrease distance 1, can't got to the north pole
            if (state.getDistance() > 1) {
                actions.add("North");
            }

            // East, increase angle 45 degrees
            actions.add("East");
            
            // Sorth, increase distance 1
            if (state.getDistance() < planetSize - 1) {
                actions.add("South");
            }
            
            // West, decrease angle 45 degrees
            actions.add("West");
            
            return actions;
        }
        
        // transition function
        /**
         * transition function
         * @param state
         * @param action
         * @return new state
         */
        public PolarCoord transition(PolarCoord state, String action) {
            int newDistance = state.getDistance();
            int newAngle = state.getAngle();
            
            switch (action) {
                case "North":
                    newDistance--;
                    break;
                case "South":
                    newDistance++;
                    break;
                case "East":
                    newAngle = (newAngle + 45) % 360;
                    break;
                case "West":
                    newAngle = (newAngle - 45 + 360) % 360;
                    break;
            }
            
            return new PolarCoord(newDistance, newAngle);
        }
        
        /**
         * check if the state is goal state
         * @param state
         * @return true if the state is goal state, false otherwise
         */
        public boolean isGoalState(PolarCoord state) {
            return state.equals(goalState);
        }
        
        // calculate cost
        public double actionCost(PolarCoord state, String action) {
            if ("North".equals(action) || "South".equals(action)) {
                return 1.0;
            } else { // "East"或"West"
                double circumference = 2 * Math.PI * state.getDistance();
                return circumference / 8.0; 
            }
        }

        // getters
        public int getPlanetSize() {
            return planetSize;
        }
        public PolarCoord getInitialState() {
            return initialState;
        }
        public PolarCoord getGoalState() {
            return goalState;
        }
        public boolean isUseTieBreaking() {
            return useTieBreaking;
        }

    }
