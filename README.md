# Airport Chaos

## CSC310 - Algorithms and Data Structures
CP3 Final Project
Instructor: Dr. Mohamed Watfa

## 1. Project Overview

Airport Chaos is a Java-based airport scheduling and
crisis recovery simulator. It manages flight records,
detects runway conflicts, handles emergency disruptions,
reschedules flights, and analyzes operational impact.

The system uses custom implementations of algorithms
and data structures required by the CP3 project.

## 2. Requirements

- Java JDK 17 or later
- Eclipse IDE or Java command-line tools
- Official airport_flights.csv dataset
- No external libraries required

## 3. Running the Application

Using Eclipse:

1. Import the AirportChaos Java project.
2. Open src/airport/Main.java.
3. Select Run As > Java Application.
4. Choose option 1.
5. Enter airport_flights.csv.
6. Select the desired operation from the menu.

Using the command line from the project directory:

javac -d bin src/airport/*.java

java -cp bin airport.Main

## 4. Algorithms and Data Structures

| Module | Algorithm |
|---|---|
| FlightHashTable | Universal hashing, linear probing |
| RunwayBST | Unbalanced binary search tree |
| CrisisRecovery | Deterministic greedy recovery |
| SortingAlgorithms | Counting sort and LSD radix sort |
| DisruptionAnalysis | Divide-and-conquer maximum subarray |
| MatrixAlgorithms | Classical and Strassen multiplication |
| PerfectHashing | Two-level FKS perfect hashing |

## 5. Interactive Menu

1. Load CSV
2. List runway
3. Find flight
4. Add flight
5. Cancel flight
6. Reschedule flight
7. Check conflict
8. Runway closure
9. Emergency insertion
10. Mass cancellation
11. Sort by priority
12. Sort by ID
13. Disruption analysis
14. Matrix multiplication
15. Perfect hashing
16. Statistics
17. Toggle TRACE
18. Run batch file
19. Benchmark
20. Exit

## 6. Batch Command Syntax

LOAD filename

LIST_RUNWAY runway

FIND flight_id

ADD flight_id airline origin destination runway "start_time" "end_time" priority

CANCEL flight_id

RESCHEDULE flight_id "new_start_time"

CHECK_CONFLICT runway "start_time" "end_time"

RUNWAY_CLOSURE runway "start_time" "end_time"

EMERGENCY_INSERT

EMERGENCY_INSERT ACCEPT

MASS_CANCEL "start_time" "end_time"

SORT_PRIORITY

SORT_ID

ANALYZE

ANALYZE YYYY-MM-DD

MATRIX

PERFECT_HASH

STATS

TRACE ON

TRACE OFF

BENCHMARK

Timestamp format: YYYY-MM-DD HH:MM

## 7. Mandatory Crisis Scenarios

Each scenario reloads the official CSV independently.

### Scenario A: Runway Closure

Runway R1 is closed between 09:00 and 11:00.

- Affected: 18
- Delayed: 1
- Cancelled: 17
- Total delay: 114 minutes

### Scenario B: Emergency Insertion

Emergency flight EM90001 requests the 09:00 slot.

- Conflicting flight: F910078
- Alternative start: 23:20
- Alternative end: 23:25
- Total delay: 860 minutes

### Scenario C: Mass Cancellation

Flights starting between 14:00 and 15:00 are cancelled.

- Cancelled: 45
- Remaining active flights: 955
- Registry records: 1000

## 8. Batch Execution

Select option 18 from the interactive menu and enter:

scenario_A.txt
scenario_B.txt
scenario_C.txt

Alternatively, run from the command line:

java -cp bin airport.Main scenario_A.txt

java -cp bin airport.Main scenario_B.txt

java -cp bin airport.Main scenario_C.txt

## 9. Automated Testing

Run TestRunner.java as a Java Application.

Alternatively:

java -cp bin airport.TestRunner

The test runner includes 23 automated checks covering
CSV validation, hashing, BST operations, conflict
detection, crisis recovery, sorting, matrix multiplication,
perfect hashing, and data structure consistency.

## 10. Performance Benchmarks

Run Benchmark.java or choose option 19 from the menu.

Experiments include:

- Hash lookups at different load factors.
- Sorted versus shuffled BST insertion and search.
- Counting and radix sorting versus comparison sorting.
- Classical versus Strassen matrix multiplication.

Each benchmark uses five repetitions.

## 11. Design Decisions

- Cancelled flights remain in the hash registry.
- Only active flights occupy runway BSTs.
- Flight intervals are half-open: [start, end).
- Original flight timestamps are preserved.
- Crisis recovery preserves flight duration.
- Recovery uses the original runway.
- The maximum closure-recovery delay is 120 minutes.
- Strassen uses a default recursion cutoff of 32.
- Random experiments use a fixed seed for reproducibility.

## 12. Limitations

- The BST is not self-balancing.
- Greedy crisis recovery does not guarantee a globally
  optimal schedule.
- Strassen may introduce overhead for small matrices.
- This system is an educational simulation, not
  real-world aviation dispatch software.

## 13. AI Assistance Disclosure

ChatGPT was used to assist with project implementation,
algorithm explanations, debugging, automated test design,
benchmark design, and documentation.

## 14. References

- CSC310 CP3 Airport Chaos Final Student Handout.
- Official airport_flights.csv dataset.
- Java Documentation:
  https://docs.oracle.com/en/java/