package es.urjc.grafo.ABII.Algorithms.Constructive;

import es.urjc.grafo.ABII.Model.GroupingState;
import es.urjc.grafo.ABII.Model.Instance;

import java.util.Random;

/**
 * Constructivo voraz aleatorizado (fase de construcción de GRASP).
 * <p>
 * Funcionamiento:
 * <ol>
 *     <li>Se elige al azar un humano "semilla" distinto para cada hábitat.</li>
 *     <li>Mientras queden humanos sin asignar, se evalúan todos los pares candidatos
 *     (humano libre i, hábitat no lleno g) con la función voraz
 *     {@code gain(i, g) = suma de d(i, k) para k en g}, es decir, cuánto aumenta la función
 *     objetivo al añadir i a g.</li>
 *     <li>Se construye la lista restringida de candidatos (RCL) con los pares cuya ganancia
 *     es al menos {@code gMax - alpha (gMax - gMin)} y se elige uno al azar.</li>
 * </ol>
 * Con {@code alpha = 0} el método es totalmente voraz y con {@code alpha = 1} totalmente
 * aleatorio. Si {@code alpha} es negativo, se elige un valor aleatorio en [0, 1] en cada
 * construcción (GRASP reactivo simplificado).
 * <p>
 * Coste: O(M^2 G) por construcción, ya que en cada paso se recorren todos los candidatos y
 * la actualización de la estructura auxiliar cuesta O(M).
 * <p>
 * Nota: como la ganancia de añadir un humano a un hábitat crece con el número de humanos que
 * ya contiene, el voraz tiende a llenar primero unos hábitats; esto no es un problema porque
 * la búsqueda local posterior redistribuye los humanos.
 */
public class GreedyRandomizedConstructive {

    private final double alpha;
    private final Random random;

    public GreedyRandomizedConstructive(double alpha, Random random) {
        this.alpha = alpha;
        this.random = random;
    }

    public GroupingState construct(Instance instance) {
        GroupingState s = new GroupingState(instance);
        int n = instance.getNumberOfElements();
        int numGroups = instance.getNumberOfGroups();
        double a = alpha < 0 ? random.nextDouble() : alpha;

        // 1. Semillas: un humano aleatorio distinto por hábitat.
        int[] perm = randomPermutation(n);
        for (int g = 0; g < numGroups; g++) {
            s.assign(perm[g], g);
        }

        // Lista de humanos libres (se mantiene compacta intercambiando con el último).
        int[] free = new int[n - numGroups];
        System.arraycopy(perm, numGroups, free, 0, free.length);
        int numFree = free.length;

        while (numFree > 0) {
            // 2. Ganancia máxima y mínima entre todos los candidatos.
            double gMax = Double.NEGATIVE_INFINITY;
            double gMin = Double.POSITIVE_INFINITY;
            for (int f = 0; f < numFree; f++) {
                int i = free[f];
                for (int g = 0; g < numGroups; g++) {
                    if (s.isGroupFull(g)) continue;
                    double gain = s.getContribution(i, g);
                    if (gain > gMax) gMax = gain;
                    if (gain < gMin) gMin = gain;
                }
            }
            double threshold = gMax - a * (gMax - gMin);

            // 3. Elección uniforme en la RCL mediante muestreo por "reservorio"
            //    (evita almacenar la lista explícitamente).
            int chosenF = -1;
            int chosenG = -1;
            int seen = 0;
            for (int f = 0; f < numFree; f++) {
                int i = free[f];
                for (int g = 0; g < numGroups; g++) {
                    if (s.isGroupFull(g)) continue;
                    if (s.getContribution(i, g) >= threshold) {
                        seen++;
                        if (random.nextInt(seen) == 0) {
                            chosenF = f;
                            chosenG = g;
                        }
                    }
                }
            }
            s.assign(free[chosenF], chosenG);
            free[chosenF] = free[numFree - 1];
            numFree--;
        }
        return s;
    }

    private int[] randomPermutation(int n) {
        int[] p = new int[n];
        for (int i = 0; i < n; i++) p[i] = i;
        for (int i = n - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = p[i];
            p[i] = p[j];
            p[j] = t;
        }
        return p;
    }
}
