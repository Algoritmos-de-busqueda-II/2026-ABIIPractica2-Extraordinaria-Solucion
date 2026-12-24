package es.urjc.grafo.ABII.Model;

public class Evaluator {

    /**
     * Evalúa una solución dada una instancia.
     * La evaluación se basa en la suma de las distancias entre todos los pares de elementos que están en el mismo grupo.
     * 
     * @param solution La solución a evaluar.
     * @param instance La instancia que contiene las distancias y la información del problema.
     * @return El valor de la función objetivo para la solución dada.
     */
    public static double evaluate(Solution solution, Instance instance) {
        double totalDistance = 0;
        Integer[] assignment = solution.solution();
        int n = instance.getNumberOfElements();
        // Suma de distancias solo si i y j están en el mismo grupo
        for (int i = 0; i < n - 1; i++) {
            for (int j = i + 1; j < n; j++) {
                if (assignment[i] != null && assignment[j] != null && assignment[i].equals(assignment[j])) {
                    totalDistance += instance.getDistance(i, j);
                }
            }
        }
        return totalDistance;
    }

    /**
     * Verifica si todos los elementos están asignados a un grupo válido.
     * 
     * @param solution La solución a verificar.
     * @param instance La instancia que contiene la información del problema.
     * @return true si todos los elementos están asignados a un grupo válido, false en caso contrario.
     */
    public static boolean allElementsAssigned(Solution solution, Instance instance) {
        Integer[] assignment = solution.solution();
        int n = instance.getNumberOfElements();
        int g = instance.getNumberOfGroups();
        for (int i = 0; i < n; i++) {
            if (assignment[i] == null || assignment[i] < 0 || assignment[i] >= g) {
                return false;
            }
        }
        return true;
    }

    /**
     * Verifica si todos los grupos tienen el tamaño correcto, es decir, si tienen el número adecuado de elementos asignados.
     * 
     * @param solution La solución a verificar.
     * @param instance La instancia que contiene la información del problema.
     * @return true si todos los grupos tienen el tamaño correcto, false en caso contrario.
     */
    public static boolean allGroupsComplete(Solution solution, Instance instance) {
        Integer[] assignment = solution.solution();
        int n = instance.getNumberOfElements();
        int g = instance.getNumberOfGroups();
        int s = instance.getSizeOfGroups();
        int[] groupCounts = new int[g];
        for (int i = 0; i < n; i++) {
            if (assignment[i] != null && assignment[i] >= 0 && assignment[i] < g) {
                groupCounts[assignment[i]]++;
            }
        }
        for (int count : groupCounts) {
            if (count != s) {
                return false;
            }
        }
        return true;
    }

    /**
     * Verifica si una solución es factible, es decir, si todos los elementos están asignados a un grupo válido
     * y si todos los grupos tienen al menos un elemento asignado.
     * 
     * @param solution La solución a verificar.
     * @param instance La instancia que contiene la información del problema.
     * @return true si la solución es factible, false en caso contrario.
     */
    public static boolean isFeasible(Solution solution, Instance instance) {
        return allElementsAssigned(solution, instance) && allGroupsComplete(solution, instance);
    }

}
