import es.urjc.grafo.ABII.Algorithms.Constructive.GreedyRandomizedConstructive;
import es.urjc.grafo.ABII.Algorithms.Constructive.RandomConstructive;
import es.urjc.grafo.ABII.Algorithms.LocalSearch.SwapLocalSearch;
import es.urjc.grafo.ABII.Model.Evaluator;
import es.urjc.grafo.ABII.Model.GroupingState;
import es.urjc.grafo.ABII.Model.Instance;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Random;

/**
 * Pruebas adicionales (no forman parte de la plantilla): comprueban que la evaluación
 * incremental de {@link GroupingState} coincide con la evaluación completa del Evaluator.
 */
public class GroupingStateTest {

    private static final String INSTANCE = "src/main/resources/instances/test/Humanos1.txt";

    @Test
    public void swapDeltaMatchesFullEvaluation() {
        Instance instance = new Instance(INSTANCE);
        Random random = new Random(1);
        GroupingState s = new RandomConstructive(random).construct(instance);
        Assertions.assertEquals(Evaluator.evaluate(s.toSolution(), instance), s.getValue(), 1e-6);
        int n = instance.getNumberOfElements();
        for (int t = 0; t < 2000; t++) {
            int i = random.nextInt(n);
            int j = random.nextInt(n);
            double expected = s.getValue() + s.swapDelta(i, j);
            s.applySwap(i, j);
            Assertions.assertEquals(expected, s.getValue(), 1e-6);
        }
        Assertions.assertEquals(Evaluator.evaluate(s.toSolution(), instance), s.getValue(), 1e-6);
        Assertions.assertTrue(Evaluator.isFeasible(s.toSolution(), instance));
    }

    @Test
    public void constructiveAndLocalSearchAreFeasible() {
        Instance instance = new Instance(INSTANCE);
        Random random = new Random(2);
        GroupingState s = new GreedyRandomizedConstructive(0.3, random).construct(instance);
        Assertions.assertTrue(Evaluator.isFeasible(s.toSolution(), instance));
        Assertions.assertEquals(Evaluator.evaluate(s.toSolution(), instance), s.getValue(), 1e-6);
        double before = s.getValue();
        new SwapLocalSearch(random).improve(s, null);
        Assertions.assertTrue(s.getValue() >= before);
        Assertions.assertTrue(Evaluator.isFeasible(s.toSolution(), instance));
        Assertions.assertEquals(Evaluator.evaluate(s.toSolution(), instance), s.getValue(), 1e-6);
    }
}
