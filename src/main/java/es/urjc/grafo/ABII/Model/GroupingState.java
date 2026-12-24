package es.urjc.grafo.ABII.Model;

import java.util.Arrays;

/**
 * Representación de trabajo de una solución (completa o parcial) del problema del
 * Parque de Conservación Humana (en la literatura, <i>Maximally Diverse Grouping Problem</i>, MDGP).
 * <p>
 * Además de la asignación de cada humano a su hábitat, mantiene una estructura auxiliar que
 * permite evaluar los movimientos en tiempo constante:
 * <pre>
 *     contrib[i][g] = suma de d(i, k) para todos los humanos k asignados al hábitat g (k != i)
 * </pre>
 * Gracias a ella:
 * <ul>
 *     <li>Asignar el humano i al hábitat g aumenta la función objetivo en {@code contrib[i][g]}.</li>
 *     <li>Intercambiar los hábitats de dos humanos i (hábitat a) y j (hábitat b) cambia la función
 *     objetivo en {@code contrib[i][b] - contrib[i][a] + contrib[j][a] - contrib[j][b] - 2 d(i, j)}.</li>
 * </ul>
 * Mantener {@code contrib} actualizado cuesta O(M) por cada asignación o intercambio.
 * <p>
 * Esta clase se ha añadido a la carpeta Model (permitido por el enunciado) sin modificar
 * ninguna de las clases originales.
 */
public class GroupingState {

    /** Valor que indica que un humano todavía no tiene hábitat asignado. */
    public static final int UNASSIGNED = -1;

    private final Instance instance;
    private final double[][] d;
    private final int n;
    private final int numGroups;
    private final int groupCapacity;

    private final int[] assignment;
    private final int[] groupSize;
    private final double[][] contrib;
    private int numAssigned;
    private double value;

    /**
     * Crea una solución vacía (ningún humano asignado).
     *
     * @param instance instancia del problema
     */
    public GroupingState(Instance instance) {
        this.instance = instance;
        this.d = instance.getDistances();
        this.n = instance.getNumberOfElements();
        this.numGroups = instance.getNumberOfGroups();
        this.groupCapacity = instance.getSizeOfGroups();
        this.assignment = new int[n];
        Arrays.fill(assignment, UNASSIGNED);
        this.groupSize = new int[numGroups];
        this.contrib = new double[n][numGroups];
        this.numAssigned = 0;
        this.value = 0;
    }

    /**
     * Crea una solución completa a partir de un vector de asignación.
     *
     * @param instance   instancia del problema
     * @param assignment assignment[i] = hábitat del humano i
     * @return la solución de trabajo correspondiente
     */
    public static GroupingState fromAssignment(Instance instance, int[] assignment) {
        GroupingState s = new GroupingState(instance);
        for (int i = 0; i < assignment.length; i++) {
            s.assign(i, assignment[i]);
        }
        return s;
    }

    /** Constructor de copia. */
    public GroupingState(GroupingState other) {
        this.instance = other.instance;
        this.d = other.d;
        this.n = other.n;
        this.numGroups = other.numGroups;
        this.groupCapacity = other.groupCapacity;
        this.assignment = other.assignment.clone();
        this.groupSize = other.groupSize.clone();
        this.contrib = new double[n][];
        for (int i = 0; i < n; i++) {
            this.contrib[i] = other.contrib[i].clone();
        }
        this.numAssigned = other.numAssigned;
        this.value = other.value;
    }

    /**
     * Copia el contenido de otra solución sobre esta (sin reservar memoria nueva).
     *
     * @param other solución origen (de la misma instancia)
     */
    public void copyFrom(GroupingState other) {
        System.arraycopy(other.assignment, 0, assignment, 0, n);
        System.arraycopy(other.groupSize, 0, groupSize, 0, numGroups);
        for (int i = 0; i < n; i++) {
            System.arraycopy(other.contrib[i], 0, contrib[i], 0, numGroups);
        }
        this.numAssigned = other.numAssigned;
        this.value = other.value;
    }

    /**
     * Asigna el humano i (que no debe estar asignado) al hábitat g (que no debe estar lleno).
     */
    public void assign(int i, int g) {
        if (assignment[i] != UNASSIGNED) {
            throw new IllegalStateException("El humano " + i + " ya está asignado");
        }
        if (groupSize[g] >= groupCapacity) {
            throw new IllegalStateException("El hábitat " + g + " está lleno");
        }
        value += contrib[i][g];
        assignment[i] = g;
        groupSize[g]++;
        numAssigned++;
        for (int k = 0; k < n; k++) {
            contrib[k][g] += d[k][i];
        }
        // d[i][i] = 0, por lo que contrib[i][g] no se ve afectado por sí mismo.
    }

    /**
     * Variación de la función objetivo si se intercambian los hábitats de i y j.
     * Ambos deben estar asignados; si están en el mismo hábitat la variación es 0.
     */
    public double swapDelta(int i, int j) {
        int a = assignment[i];
        int b = assignment[j];
        if (a == b) {
            return 0;
        }
        return contrib[i][b] - contrib[i][a] + contrib[j][a] - contrib[j][b] - 2 * d[i][j];
    }

    /**
     * Intercambia los hábitats de i y j y actualiza la estructura auxiliar en O(M).
     */
    public void applySwap(int i, int j) {
        int a = assignment[i];
        int b = assignment[j];
        if (a == b) {
            return;
        }
        value += swapDelta(i, j);
        assignment[i] = b;
        assignment[j] = a;
        double[] di = d[i];
        double[] dj = d[j];
        for (int k = 0; k < n; k++) {
            double diff = dj[k] - di[k];
            // El hábitat a pierde a i y gana a j; el hábitat b pierde a j y gana a i.
            contrib[k][a] += diff;
            contrib[k][b] -= diff;
        }
    }

    /** Recalcula la función objetivo desde cero (útil para depuración y pruebas). */
    public double recomputeValue() {
        double total = 0;
        for (int i = 0; i < n; i++) {
            if (assignment[i] == UNASSIGNED) continue;
            for (int j = i + 1; j < n; j++) {
                if (assignment[i] == assignment[j]) {
                    total += d[i][j];
                }
            }
        }
        return total;
    }

    /** Convierte esta solución de trabajo en la {@link Solution} definida por la plantilla. */
    public Solution toSolution() {
        Integer[] sol = new Integer[n];
        for (int i = 0; i < n; i++) {
            sol[i] = assignment[i];
        }
        return new Solution(sol);
    }

    public boolean isComplete() {
        return numAssigned == n;
    }

    public boolean isGroupFull(int g) {
        return groupSize[g] >= groupCapacity;
    }

    public int getGroup(int i) {
        return assignment[i];
    }

    /** Devuelve una copia del vector de asignación. */
    public int[] getAssignment() {
        return assignment.clone();
    }

    public double getContribution(int i, int g) {
        return contrib[i][g];
    }

    public int getGroupSize(int g) {
        return groupSize[g];
    }

    public double getValue() {
        return value;
    }

    public Instance getInstance() {
        return instance;
    }

    public int getNumberOfElements() {
        return n;
    }

    public int getNumberOfGroups() {
        return numGroups;
    }

    public int getGroupCapacity() {
        return groupCapacity;
    }
}
