# Search - Flight route planner

## Overall

This project implements multiple classic search algorithms to solve flight route planning problems. It uses polar coordinate systems to model flight paths and supports comparison and performance analysis of various search strategies.

### Implemented Algorithms

#### **Uninformed Search**
- **DFS** (Depth-First Search)
- **BFS** (Breadth-First Search)
- **UCS** (Uniform Cost Search)

#### **Informed Search**
- **A*** (A-Star)
- **BestF** (Best-First Search)

#### **Memory-bounded Search**
- **SMA*** (Simplified Memory-bounded A*)

#### **Bidirectional Search**
- **BidirectionalBFS**

## Features

- **Unified Search Framework**: All algorithms inherit from `SearchAlgorithm` base class
- **Polar Coordinate Modeling**: Uses distance and angle to represent flight states
- **Tie-breaking Strategy**: Supports tie-breaking options (`no-tie` parameter)
- **Performance Benchmarking**: Automated benchmark testing and visualization
- **Comprehensive Testing**: Maven test framework + course standard tests

## Usage

### shell script

Using shell script, `run.sh` for automating the compilation, testing, and experiment execution.

```bash
./run.sh
```

### run search algorithm

```bash
# 1. move to src/
cd src

# 2. compile
javac *.java

# 3. run Search 
java P2main <DFS|BFS|UCS|AStar|BestF|SMAStar|BidirectionalBFS...> <N> <d_s:angle_s> <d_g:angle_g> [no-tie]

# e.g. 
java P2main BidirectionalBFS 5 2:45 1:180            # with tie
java P2main BidirectionalBFS 5 2:45 1:180 no-tie     # no tie
```

### run test

```bash
# run common test
stacscheck /cs/studres/CS5011/Coursework/P2/Tests

# run my own test
mvn clean test
```

### run benchmark

```bash
# 1. move to src/
cd src

# 2. compile
javac *.java

# 3. run
java BenchmarkRunner
```

results will save at `results.csv`

### run visualize results

```bash
# 1. pip install dependencies
pip install -r requirements.txt

# 2. run visualize.py, it based on results_reported
python visualize.py
```

generated plots will save in `plots_reported/`

## Project Structure

```bash
repo
├── plots_reported  # experiment visulization
│   ├── plots_reported_average_steps_count_and_execution_time.png
│   ├── plots_reported_frontier_size_explored_size.png
│   ├── plots_reported_pathLength_cost.png
│   └── plots_reported_success_count.png
├── pom.xml
├── README.md
├── requirements.txt
├── results_reported.csv    # experiment result
├── run.sh          # shell script, automating the compilation, testing, and experiment execution
├── src             # source file, include implementation
│   ├── AStar.java
│   ├── BenchmarkRunner.java    # Benchmark experiment
│   ├── BestF.java
│   ├── BFS.java
│   ├── BidirectionalBFS.java
│   ├── DFS.java
│   ├── Node.java
│   ├── P2main.java             # Main entrance
│   ├── PolarCoord.java
│   ├── SearchAlgorithm.java    # Common Search Framework
│   ├── SearchProblem.java      # Search Problem
│   ├── SMAStar.java
│   └── UCS.java
├── test            # my own test
│   ├── AppendixPathsTest.java
│   ├── AStarTest.java
│   ├── BestFTest.java
│   ├── BFSTest.java
│   ├── BidirectionalBFSTest.java
│   ├── DFSTest.java
│   ├── SearchAlgorithmTest.java
│   ├── SMAStarTest.java
│   ├── TestPathCalculator.java
│   └── UCSTest.java
└── visualize.py    # script for generate plots for experiment
```