package es.urjc.grafo.ABII.Algorithms.Constructive;

import es.urjc.grafo.ABII.Model.GroupingState;
import es.urjc.grafo.ABII.Model.Instance;

import java.util.Random;

/**
 * Constructivo aleatorio: baraja los humanos y los reparte por turnos entre los hábitats.
 * Es el método que el enunciado usa como referencia (valores mínimos a superar) y sirve
 * también para generar soluciones iniciales diversas.
 */
public class RandomConstructive {

    private final Random random;

    public RandomConstructive(Random random) {
        this.random = random;
    }

    public GroupingState construct(Instance instance) {
        return GroupingState.fromAssignment(instance, randomAssignment(instance, random));
    }

    /** Vector de asignación aleatorio y factible (cada hábitat recibe exactamente S humanos). */
    public static int[] randomAssignment(Instance instance, Random random) {
        int n = instance.getNumberOfElements();
        int numGroups = instance.getNumberOfGroups();
        int[] assignment = new int[n];
        for (int i = 0; i < n; i++) {
            assignment[i] = i % numGroups;
        }
        for (int i = n - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = assignment[i];
            assignment[i] = assignment[j];
            assignment[j] = t;
        }
        return assignment;
    }
}
