# Dylan Malaussena - SBLS Project

Spatially Balanced Latin Squares (SBLS) solver using Constraint Programming with Choco Solver.

## Project Description

This project implements a complete CP model to find Spatially Balanced Latin Squares of order n, where the sum of distances between each pair of symbols is equal across all rows.

## Requirements

- **Java:** JDK 17 or higher
- **Maven:** 3.6+
- **Operating System:** Windows 10/11, Linux, or macOS

## Installation

1. Clone the repository:
```bash
git clone https://github.com/[your-username]/Dylan_Malaussena_SBLS.git
cd Dylan_Malaussena_SBLS
```
(or download the Zip and extract the repository)
"rainzne-Dylan-Malaussena-SBLS-main" and do the following instructions

2. Build the project:
```bash
mvn clean compile
```

## Execution

### Run the benchmark (tests n=1 to n=6):
```bash
mvn exec:java "-Dexec.mainClass=org.example.Main"
```

### Save results to file:
```bash
mvn exec:java "-Dexec.mainClass=org.example.Main" > results.txt
```
## References

- Choco Solver: https://choco-solver.org/
- Report: See `Rapport-Dylan-Malaussena-SBLS.pdf` for detailed analysis

## Author

**Dylan Malaussena**  
Decision Intelligence Project - January 2026
