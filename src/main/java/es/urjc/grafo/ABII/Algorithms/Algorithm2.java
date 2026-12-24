package es.urjc.grafo.ABII.Algorithms;

import es.urjc.grafo.ABII.Algorithms.Metaheuristics.AntColonyOptimization;
import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;

import java.util.Random;

/**
 * Algoritmo metaheurístico 2 (opcional, bloque de algoritmos de enjambre):
 * colonia de hormigas MAX-MIN (MMAS) con búsqueda local sobre la mejor hormiga.
 * Ver {@link AntColonyOptimization} para la descripción completa.
 */
public class Algorithm2 implements Algorithm {

    private static final int NUM_ANTS = 10;
    private static final double RHO = 0.1;
    private static final double BETA = 2.0;
    private static final double TAU_MIN = 0.01;

    private final long seed;
    private final long timeLimitMillis;

    /** Configuración por defecto: semilla fija y límite de tiempo según el tamaño. */
    public Algorithm2() {
        this(20252026L, -1);
    }

    /**
     * @param seed            semilla del generador aleatorio
     * @param timeLimitMillis límite de tiempo por instancia en ms (negativo = valor por defecto)
     */
    public Algorithm2(long seed, long timeLimitMillis) {
        this.seed = seed;
        this.timeLimitMillis = timeLimitMillis;
    }

    public Solution run(Instance instance) {
        long millis = timeLimitMillis > 0 ? timeLimitMillis
                : TimeBudget.defaultMillis(instance.getNumberOfElements());
        AntColonyOptimization aco = new AntColonyOptimization(NUM_ANTS, RHO, BETA, TAU_MIN, new Random(seed));
        return aco.run(instance, TimeBudget.ofMillis(millis)).toSolution();
    }

    public String toString() {
        return "ACO";
    }
}
