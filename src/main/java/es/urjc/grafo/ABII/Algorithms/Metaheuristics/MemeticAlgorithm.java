package es.urjc.grafo.ABII.Algorithms.Metaheuristics;

import es.urjc.grafo.ABII.Algorithms.Constructive.RandomConstructive;
import es.urjc.grafo.ABII.Algorithms.LocalSearch.SwapLocalSearch;
import es.urjc.grafo.ABII.Algorithms.TimeBudget;
import es.urjc.grafo.ABII.Model.GroupingState;
import es.urjc.grafo.ABII.Model.Instance;

import java.util.Random;

/**
 * Algoritmo memético (algoritmo genético de estado estacionario + búsqueda local).
 * <p>
 * Componentes:
 * <ul>
 *     <li><b>Codificación</b>: vector de asignación (humano → hábitat).</li>
 *     <li><b>Población inicial</b>: {@code populationSize} soluciones aleatorias mejoradas con
 *     búsqueda local.</li>
 *     <li><b>Selección</b>: torneo binario.</li>
 *     <li><b>Cruce por grupos</b> ({@link #groupCrossover}): el hijo hereda hábitats completos
 *     alternando entre los dos padres. Como las etiquetas de los hábitats son arbitrarias
 *     (la solución 0,0,1,1 es la misma que 1,1,0,0), un cruce posición a posición no tiene
 *     sentido; heredar grupos enteros sí conserva la información útil.</li>
 *     <li><b>Mutación</b>: con probabilidad {@code mutationProbability}, varios intercambios
 *     aleatorios entre humanos de hábitats distintos.</li>
 *     <li><b>Mejora</b>: cada hijo se lleva a un óptimo local con {@link SwapLocalSearch}
 *     (esto es lo que convierte el genético en memético).</li>
 *     <li><b>Reemplazo</b>: estado estacionario; el hijo sustituye al peor individuo si es mejor
 *     que él y no está ya en la población (se comparan valores de la función objetivo para
 *     mantener la diversidad).</li>
 * </ul>
 */
public class MemeticAlgorithm {

    private final int populationSize;
    private final double mutationProbability;
    private final Random random;

    public MemeticAlgorithm(int populationSize, double mutationProbability, Random random) {
        this.populationSize = populationSize;
        this.mutationProbability = mutationProbability;
        this.random = random;
    }

    public GroupingState run(Instance instance, TimeBudget budget) {
        SwapLocalSearch localSearch = new SwapLocalSearch(random);
        RandomConstructive constructive = new RandomConstructive(random);

        // Población inicial.
        GroupingState[] population = new GroupingState[populationSize];
        GroupingState best = null;
        int size = 0;
        while (size < populationSize && (size < 2 || !budget.isOver())) {
            GroupingState s = constructive.construct(instance);
            localSearch.improve(s, budget);
            population[size++] = s;
            if (best == null || s.getValue() > best.getValue()) best = s;
        }

        // Evolución.
        int n = instance.getNumberOfElements();
        int mutationSwaps = Math.max(1, n / 20);
        while (!budget.isOver()) {
            GroupingState p1 = tournament(population, size);
            GroupingState p2 = tournament(population, size);
            GroupingState child = groupCrossover(p1, p2, instance);
            if (random.nextDouble() < mutationProbability) {
                mutate(child, mutationSwaps);
            }
            localSearch.improve(child, budget);

            if (child.getValue() > best.getValue()) {
                best = child;
            }
            int worst = 0;
            boolean duplicate = false;
            for (int k = 0; k < size; k++) {
                if (population[k].getValue() < population[worst].getValue()) worst = k;
                if (Math.abs(population[k].getValue() - child.getValue()) < 1e-9) duplicate = true;
            }
            if (!duplicate && child.getValue() > population[worst].getValue()) {
                population[worst] = child;
            }
        }
        return best;
    }

    /** Torneo binario: se eligen dos individuos al azar y gana el de mayor valor. */
    private GroupingState tournament(GroupingState[] population, int size) {
        GroupingState a = population[random.nextInt(size)];
        GroupingState b = population[random.nextInt(size)];
        return a.getValue() >= b.getValue() ? a : b;
    }

    /**
     * Cruce por grupos. Para cada hábitat g del hijo se toma, del padre que corresponda por
     * turno, el hábitat con más humanos todavía sin asignar en el hijo y se copian esos
     * humanos al hábitat g. Los humanos que quedan sueltos se insertan de forma voraz en el
     * hábitat no lleno donde más aportan.
     */
    GroupingState groupCrossover(GroupingState p1, GroupingState p2, Instance instance) {
        int n = instance.getNumberOfElements();
        int numGroups = instance.getNumberOfGroups();
        GroupingState child = new GroupingState(instance);
        boolean[] assigned = new boolean[n];
        int[] count = new int[numGroups];

        for (int g = 0; g < numGroups; g++) {
            GroupingState parent = (g % 2 == 0) ? p1 : p2;
            // Número de humanos aún libres en cada hábitat del padre.
            java.util.Arrays.fill(count, 0);
            for (int i = 0; i < n; i++) {
                if (!assigned[i]) count[parent.getGroup(i)]++;
            }
            int chosen = 0;
            int ties = 0;
            for (int h = 0; h < numGroups; h++) {
                if (count[h] > count[chosen]) {
                    chosen = h;
                    ties = 1;
                } else if (count[h] == count[chosen] && random.nextInt(++ties) == 0) {
                    chosen = h;
                }
            }
            for (int i = 0; i < n; i++) {
                if (!assigned[i] && parent.getGroup(i) == chosen) {
                    child.assign(i, g);
                    assigned[i] = true;
                }
            }
        }

        // Reparación voraz: humanos sin asignar al hábitat no lleno donde más aportan.
        int[] rest = new int[n];
        int numRest = 0;
        for (int i = 0; i < n; i++) {
            if (!assigned[i]) rest[numRest++] = i;
        }
        for (int r = numRest - 1; r > 0; r--) {
            int j = random.nextInt(r + 1);
            int t = rest[r];
            rest[r] = rest[j];
            rest[j] = t;
        }
        for (int r = 0; r < numRest; r++) {
            int i = rest[r];
            int bestG = -1;
            for (int g = 0; g < numGroups; g++) {
                if (child.isGroupFull(g)) continue;
                if (bestG < 0 || child.getContribution(i, g) > child.getContribution(i, bestG)) bestG = g;
            }
            child.assign(i, bestG);
        }
        return child;
    }

    /** Mutación: {@code swaps} intercambios aleatorios entre humanos de hábitats distintos. */
    private void mutate(GroupingState s, int swaps) {
        int n = s.getNumberOfElements();
        for (int t = 0; t < swaps; t++) {
            int i = random.nextInt(n);
            int j = random.nextInt(n);
            while (s.getGroup(i) == s.getGroup(j)) j = random.nextInt(n);
            s.applySwap(i, j);
        }
    }
}
