package org.example;
import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.search.strategy.Search;
import org.chocosolver.solver.search.strategy.assignments.DecisionOperatorFactory;
import org.chocosolver.solver.search.strategy.selectors.values.IntDomainMin;
import org.chocosolver.solver.search.strategy.selectors.variables.FirstFail;
import org.chocosolver.solver.variables.IntVar;


public class Main {
    public static void CyclicLatinSquare(int n) {
        Model model = new Model(n + "-cyclic latin square problem");
        IntVar[][] vars = new IntVar[n][n];
        
        // Cyclic Latin Square - each cell is fixed to (i+j) % n + 1
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                // Fixed value for cyclic pattern
                vars[i][j] = model.intVar("C_" + i + "_" + j, (i + j) % n + 1);
            }
        }
        // Basic Latin Square constraints (all different in rows/cols)
        for (int i = 0; i < n; i++) {
            IntVar[] row = new IntVar[n];
            IntVar[] col = new IntVar[n];
            for (int j = 0; j < n; j++) {
                row[j] = vars[i][j];
                col[j] = vars[j][i];
            }
            model.allDifferent(row).post();
            model.allDifferent(col).post();
        }
        
        // Find all solutions
        int solutionCount = 0;
        while (model.getSolver().solve()) {
            solutionCount++;
        }
        System.out.println("Total solutions found: " + solutionCount);
        model.getSolver().printStatistics();
    }


    



    public static void SpatiallyBalancedLatinSquares(int n) {
        Model model = new Model(n + " spatially balanced latin squares");

        // latin square variables get 0 to n-1 
        IntVar[][] vars = new IntVar[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                vars[i][j] = model.intVar("V_" + i + "_" + j, 0, n - 1);
            }
        }

        // position[i][s] = column of symbol s in row i
    // inspiration from the research paper Streamlining local sarch for spatially balanced latin squares 
        IntVar[][] position = new IntVar[n][n];
        for (int i = 0; i < n; i++) {
            for (int s = 0; s < n; s++) {
                position[i][s] = model.intVar("Pos_" + i + "_" + s, 0, n - 1);
                        // link position and vars 
                model.element(model.intVar(s), vars[i], position[i][s], 0).post();
            }
            // Each symbol appears only once per row (so positions are different)
            model.allDifferent(position[i]).post();
        }
        // Basic Latin Square constraints (all different in rows/cols)
        for (int i = 0; i < n; i++) {
             // row i all different 
            model.allDifferent(vars[i]).post();
            IntVar[] col = new IntVar[n];
            for (int j = 0; j < n; j++) col[j] = vars[j][i];
            // column i all different 
            model.allDifferent(col).post();
        }

        // distance constraints between symbols
    // inspiration from the research paper Streamlining local sarch for spatially balanced latin squares
    // and the resarch paper in search of balance : thechallenge of generating balanced latin rectangles 
        IntVar[][] totalDistance = new IntVar[n][n];
        for (int a = 0; a < n; a++) {
            for (int b = a + 1; b < n; b++) {
                // Calculate the distance between a and b for each row i
                IntVar[] distancesInRows = new IntVar[n];
                for (int i = 0; i < n; i++) {
                    distancesInRows[i] = model.intVar("dist_row_" + i + "_symb_" + a + "_" + b, 0, n - 1);
                    // dist = |pos[i][a] - pos[i][b]|
                    model.distance(position[i][a], position[i][b], "=", distancesInRows[i]).post();
                }

                // The total distance for the pair (a,b) is the sum over all rows
                totalDistance[a][b] = model.intVar(0, n * (n - 1));
                model.sum(distancesInRows, "=", totalDistance[a][b]).post();
            }
        }
        
         // enforce all total distances to be equal 
        for (int a = 0; a < n; a++) {
            for (int b = a + 1; b < n; b++) {
                if (a == 0 && b == 1) continue;
                model.arithm(totalDistance[a][b], "=", totalDistance[0][1]).post();
            }
        }
    // Flatten vars for search strategy
     IntVar[] flatVars = new IntVar[n * n];
    int idx = 0;
    for (int i = 0; i < n; i++) {
        for (int j = 0; j < n; j++) {
            flatVars[idx++] = vars[i][j];
        }
    }

    // Set search strategy: FirstFail variable selector + IntDomainMin value selector
    Solver s = model.getSolver();
    s.setSearch(Search.intVarSearch(
        new FirstFail(model),
        new IntDomainMin(),
        DecisionOperatorFactory.makeIntEq(),
        flatVars
    ));
    s.limitTime("60m"); // 60m
    
    // Find all solutions
    int solutionCount = 0;
    while (model.getSolver().solve()) {
        solutionCount++;
    }
    System.out.println("Total solutions found: " + solutionCount);
    model.getSolver().printStatistics();
    
}

    public static void main(String[] args) {
        // Test from n=1 to n=6 (or until timeout)
        for (int n = 1; n <= 6; n++) {
            System.out.println("=====================================");
            SpatiallyBalancedLatinSquares(n);
            System.out.println("=====================================");
            CyclicLatinSquare(n);
        }
    }
}
