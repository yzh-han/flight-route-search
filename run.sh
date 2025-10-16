# test

# my own tests
mvn clean test

# common tests
stacscheck /cs/studres/CS5011/Coursework/P2/Tests

# compile
cd src
javac *.java

# run benchmarks
java BenchmarkRunner

# run visualize
cd ..
pip install -r requirements.txt
python visualize.py

# run test again to show the test result
# my own tests
mvn clean test
