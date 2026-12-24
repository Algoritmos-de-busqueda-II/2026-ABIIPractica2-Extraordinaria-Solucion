package es.urjc.grafo.ABII.Algorithms.Metaheuristics;

import es.urjc.grafo.ABII.Algorithms.LocalSearch.SwapLocalSearch;
import es.urjc.grafo.ABII.Algorithms.TimeBudget;
import es.urjc.grafo.ABII.Model.GroupingState;
import es.urjc.grafo.ABII.Model.Instance;

import java.util.Random;

/**
 * Optimización por colonias de hormigas, variante MAX-MIN Ant System (MMAS), con búsqueda
 * local aplicada a la mejor hormiga de cada iteración.
 * <p>
 * <b>Feromona</b>: {@code tau[i][j]} mide lo deseable que es que los humanos i y j compartan
 * hábitat (feromona sobre pares, independiente de la etiqueta del hábitat).
 * <p>
 * <b>Construcción de una hormiga</b>: se recorren los humanos en orden aleatorio y cada uno se
 * coloca en un hábitat no lleno g elegido con probabilidad proporcional a
 * <pre>
 *     tauMedia(i, g) * eta(i, g)^beta
 * </pre>
 * donde {@code tauMedia(i, g)} es la feromona media entre i y los humanos que ya están en g y
 * {@code eta(i, g)} es la heterogeneidad media entre i y esos humanos (información heurística).
 * Para un hábitat vacío se usan la feromona media y la heterogeneidad media de i con todos.
 * <p>
 * <b>Actualización</b>: evaporación {@code tau = (1 - rho) tau} y depósito {@code + rho} en los
 * pares que comparten hábitat en la solución de refuerzo (alternando entre la mejor de la
 * iteración y la mejor global). Los valores se limitan al intervalo [tauMin, 1].
 */
public class AntColonyOptimization {

    private final int numAnts;
    private final double rho;
    private final double beta;
    private final double tauMin;
    private final Random random;

    public AntColonyOptimization(int numAnts, double rho, double beta, double tauMin, Random random) {
        this.numAnts = numAnts;
        this.rho = rho;
        this.beta = beta;
        this.tauMin = tauMin;
        this.random = random;
    }

    public GroupingState run(Instance instance, TimeBudget budget) {
        int n = instance.getNumberOfElements();
        double[][] d = instance.getDistances();
        double[][] tau = new double[n][n];
        for (double[] row : tau) java.util.Arrays.fill(row, 1.0);

        // Heterogeneidad media de cada humano con el resto (heurística para hábitats vacíos).
        double[] meanD = new double[n];
        for (int i = 0; i < n; i++) {
            double sum = 0;
            for (int j = 0; j < n; j++) sum += d[i][j];
            meanD[i] = sum / Math.max(1, n - 1);
        }

        SwapLocalSearch localSearch = new SwapLocalSearch(random);
        GroupingState best = null;
        int iteration = 0;
        while (!budget.isOver()) {
            GroupingState iterationBest = null;
            for (int a = 0; a < numAnts; a++) {
                GroupingState ant = constructAnt(instance, tau, meanD);
                if (iterationBest == null || ant.getValue() > iterationBest.getValue()) {
                    iterationBest = ant;
                }
                if (budget.isOver() && best != null) break;
            }
            localSearch.improve(iterationBest, budget);
            if (best == null || iterationBest.getValue() > best.getValue()) {
                best = new GroupingState(iterationBest);
            }
            GroupingState reinforce = (iteration % 2 == 0) ? iterationBest : best;
            updatePheromone(tau, reinforce);
            iteration++;
        }
        return best;
    }

    private GroupingState constructAnt(Instance instance, double[][] tau, double[] meanD) {
        int n = instance.getNumberOfElements();
        int numGroups = instance.getNumberOfGroups();
        GroupingState s = new GroupingState(instance);
        double[][] tauSum = new double[n][numGroups]; // suma de feromona de i con los miembros de g
        double[] weights = new double[numGroups];

        int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = i;
        for (int i = n - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = order[i];
            order[i] = order[j];
            order[j] = t;
        }

        for (int idx = 0; idx < n; idx++) {
            int i = order[idx];
            double meanTau = 0;
            for (int k = 0; k < n; k++) meanTau += tau[i][k];
            meanTau /= n;

            double total = 0;
            for (int g = 0; g < numGroups; g++) {
                weights[g] = 0;
                if (s.isGroupFull(g)) continue;
                int size = s.getGroupSize(g);
                double t = size == 0 ? meanTau : tauSum[i][g] / size;
                double eta = (size == 0 ? meanD[i] : s.getContribution(i, g) / size) + 1e-6;
                weights[g] = t * Math.pow(eta, beta);
                total += weights[g];
            }
            // Selección por ruleta.
            double r = random.nextDouble() * total;
            int chosen = -1;
            for (int g = 0; g < numGroups; g++) {
                if (weights[g] <= 0) continue;
                chosen = g;
                r -= weights[g];
                if (r <= 0) break;
            }
            s.assign(i, chosen);
            for (int k = 0; k < n; k++) tauSum[k][chosen] += tau[k][i];
        }
        return s;
    }

    private void updatePheromone(double[][] tau, GroupingState reinforce) {
        int n = tau.length;
        double keep = 1.0 - rho;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                tau[i][j] *= keep;
            }
        }
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (reinforce.getGroup(i) == reinforce.getGroup(j)) {
                    tau[i][j] += rho;
                    tau[j][i] += rho;
                }
            }
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (tau[i][j] < tauMin) tau[i][j] = tauMin;
            }
        }
    }
}
