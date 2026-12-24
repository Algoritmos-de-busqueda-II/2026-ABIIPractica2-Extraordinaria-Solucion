import es.urjc.grafo.ABII.Algorithms.Algorithm;
import es.urjc.grafo.ABII.Model.Evaluator;
import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;
import org.junit.jupiter.api.Assertions;

import java.io.File;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class AlgorithmGeneralTest {

    private static Map<String, Double> expectedQuality = new HashMap<>();

    private static void fillMap(){
        expectedQuality.put("Humanos1.txt", 24876.0);
        expectedQuality.put("Humanos2.txt", 58963.0);
        expectedQuality.put("Humanos3.txt", 385404.0);
        expectedQuality.put("Humanos4.txt", 869743.0);
        expectedQuality.put("Humanos5.txt", 1000.0);
        expectedQuality.put("Humanos6.txt", 15736.0);
        expectedQuality.put("Humanos7.txt", 954258.0);
        expectedQuality.put("Humanos8.txt", 120243.0);
        expectedQuality.put("Humanos9.txt", 287381.0);
        expectedQuality.put("Humanos10.txt", 284624.0);
    }

    public static void generalTest(String instancePath, Algorithm algorithm, long maxTimePerInstance) {
        try {
            fillMap();
            File folder = new File(instancePath);
            long numberOfInstances = 0;
            Instant instant = Instant.now();
            for (File fileEntry : folder.listFiles()) {
                numberOfInstances++;
                Instance instance = new Instance(instancePath + File.separator + fileEntry.getName());
                Solution solution = algorithm.run(instance);
                Assertions.assertTrue(Evaluator.isFeasible(solution, instance), "La solución no es factible");
                double score = Evaluator.evaluate(solution, instance);
                System.out.println("Para la instancia " + fileEntry.getName() +
                        ", la calidad de la solución generada por el algoritmo "
                        + algorithm.toString() + " es " + score);
                Assertions.assertTrue(
                        score >= expectedQuality.getOrDefault(fileEntry.getName(), 0.0),
                        "La calidad  de la solución es menor que la esperada para la instancia "
                                + fileEntry.getName() + ". Obtenida: " + score
                                + ", esperada: " + expectedQuality.getOrDefault(fileEntry.getName(), 0.0));
            }
            Duration elapsedTime = Duration.between(instant, Instant.now());
            Assertions.assertTrue(elapsedTime.getSeconds() <= (maxTimePerInstance * numberOfInstances),
                    "El algoritmo ha tardado más de un minuto de media");
        }
        catch (UnsupportedOperationException e) {
            Assertions.fail(algorithm.toString() + " no está implementado");
        }
        catch (Exception e) {
            Assertions.fail("Error en la ejecución del algoritmo");
        }
    }
}
