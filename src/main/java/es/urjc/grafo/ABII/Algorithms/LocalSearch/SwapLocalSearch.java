package es.urjc.grafo.ABII.Algorithms.LocalSearch;

import es.urjc.grafo.ABII.Algorithms.TimeBudget;
import es.urjc.grafo.ABII.Model.GroupingState;

import java.util.Random;

/**
 * Búsqueda local de primera mejora sobre el vecindario de intercambio (<i>swap</i>).
 * <p>
 * Como todos los hábitats deben tener exactamente S humanos, el movimiento natural que
 * conserva la factibilidad es intercambiar los hábitats de dos humanos i y j que están en
 * hábitats distintos. El vecindario tiene O(M^2) vecinos y cada uno se evalúa en O(1)
 * gracias a {@link GroupingState#swapDelta(int, int)}.
 * <p>
 * Estrategia: se recorren los humanos en orden aleatorio y, para cada uno, todos los demás;
 * en cuanto se encuentra un intercambio que mejora se aplica (primera mejora) y se continúa
 * el recorrido. La búsqueda termina cuando una pasada completa no encuentra ninguna mejora
 * (óptimo local) o se agota el tiempo.
 */
public class SwapLocalSearch {

    /** Tolerancia para considerar que un movimiento mejora (evita ciclos por redondeo). */
    private static final double EPS = 1e-9;

    private final Random random;

    public SwapLocalSearch(Random random) {
        this.random = random;
    }

    /**
     * Mejora la solución {@code s} (que se modifica) hasta alcanzar un óptimo local.
     *
     * @param s      solución completa
     * @param budget límite de tiempo (puede ser {@code null})
     */
    public void improve(GroupingState s, TimeBudget budget) {
        int n = s.getNumberOfElements();
        int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = i;

        boolean improved = true;
        while (improved) {
            improved = false;
            shuffle(order);
            for (int a = 0; a < n; a++) {
                int i = order[a];
                for (int j = 0; j < n; j++) {
                    if (s.getGroup(i) != s.getGroup(j) && s.swapDelta(i, j) > EPS) {
                        s.applySwap(i, j);
                        improved = true;
                    }
                }
                if (budget != null && (a & 31) == 0 && budget.isOver()) {
                    return;
                }
            }
        }
    }

    private void shuffle(int[] p) {
        for (int i = p.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = p[i];
            p[i] = p[j];
            p[j] = t;
        }
    }
}
