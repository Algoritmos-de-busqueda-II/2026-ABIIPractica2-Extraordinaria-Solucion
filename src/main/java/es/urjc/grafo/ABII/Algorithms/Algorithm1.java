package es.urjc.grafo.ABII.Algorithms;

import es.urjc.grafo.ABII.Algorithms.Metaheuristics.MemeticAlgorithm;
import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;

import java.util.Random;

/**
 * Algoritmo metaheurístico 1 (obligatorio, bloque de algoritmos evolutivos):
 * algoritmo memético (genético de estado estacionario con cruce por grupos y búsqueda local).
 * Ver {@link MemeticAlgorithm} para la descripción completa.
 */
public class Algorithm1 implements Algorithm {

    private static final int POPULATION_SIZE = 10;
    private static final double MUTATION_PROBABILITY = 0.5;

    private final long seed;
    private final long timeLimitMillis;

    /** Configuración por defecto: semilla fija y límite de tiempo según el tamaño. */
    public Algorithm1() {
        this(20252026L, -1);
    }

    /**
     * @param seed            semilla del generador aleatorio
     * @param timeLimitMillis límite de tiempo por instancia en ms (negativo = valor por defecto)
     */
    public Algorithm1(long seed, long timeLimitMillis) {
        this.seed = seed;
        this.timeLimitMillis = timeLimitMillis;
    }

    public Solution run(Instance instance) {
        long millis = timeLimitMillis > 0 ? timeLimitMillis
                : TimeBudget.defaultMillis(instance.getNumberOfElements());
        MemeticAlgorithm ma = new MemeticAlgorithm(POPULATION_SIZE, MUTATION_PROBABILITY, new Random(seed));
        return ma.run(instance, TimeBudget.ofMillis(millis)).toSolution();
    }

    public String toString() {
        return "Memetico";
    }
}
