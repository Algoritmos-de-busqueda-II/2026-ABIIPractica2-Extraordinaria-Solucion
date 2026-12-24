package es.urjc.grafo.ABII.Experiments;

import es.urjc.grafo.ABII.Algorithms.Algorithm;
import es.urjc.grafo.ABII.Algorithms.Algorithm1;
import es.urjc.grafo.ABII.Algorithms.Algorithm2;
import es.urjc.grafo.ABII.Model.Evaluator;
import es.urjc.grafo.ABII.Model.Instance;
import es.urjc.grafo.ABII.Model.Solution;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Experimentación: ejecuta los dos algoritmos sobre todas las instancias de una carpeta y
 * genera los ficheros que pide el enunciado.
 * <ul>
 *     <li>{@code <salida>/<Algoritmo>.csv}: fichero separado por ";" con la cabecera
 *     "Nombre;Apellidos;DNI;Metaheurística" y una línea por instancia con
 *     instancia;valor;tiempo(s);solución.</li>
 *     <li>{@code <salida>/resultados.md}: tabla comparativa en Markdown con el valor de
 *     referencia, el valor obtenido, la desviación y el tiempo de cada algoritmo.</li>
 * </ul>
 * Uso: {@code java -cp target/classes es.urjc.grafo.ABII.Experiments.Main [instancias] [salida]}
 */
public class Main {

    /**
     * Valores de referencia del enunciado (los mismos que usan las pruebas de
     * AlgorithmGeneralTest y el fichero Comparacion.xlsx). Hay que igualarlos o superarlos.
     */
    private static final Map<String, Double> REFERENCE = Map.of(
            "Humanos1.txt", 24876.0,
            "Humanos2.txt", 58963.0,
            "Humanos3.txt", 385404.0,
            "Humanos4.txt", 869743.0,
            "Humanos5.txt", 1000.0,
            "Humanos6.txt", 15736.0,
            "Humanos7.txt", 954258.0,
            "Humanos8.txt", 120243.0,
            "Humanos9.txt", 287381.0,
            "Humanos10.txt", 284624.0);

    public static void main(String[] args) throws IOException {
        String instancesDir = args.length > 0 ? args[0] : "src/main/resources/instances/test";
        String outputDir = args.length > 1 ? args[1] : "results";
        new File(outputDir).mkdirs();

        File[] files = new File(instancesDir).listFiles((dir, name) -> name.endsWith(".txt"));
        if (files == null || files.length == 0) {
            System.err.println("No se han encontrado instancias en " + instancesDir);
            return;
        }
        // Orden natural: Humanos1, Humanos2, ..., Humanos10
        Arrays.sort(files, Comparator.comparingInt(Main::numberInName).thenComparing(File::getName));

        Algorithm[] algorithms = {new Algorithm1(), new Algorithm2()};
        List<String[]> table = new ArrayList<>();
        double[][] values = new double[algorithms.length][files.length];
        double[][] times = new double[algorithms.length][files.length];

        for (int a = 0; a < algorithms.length; a++) {
            Algorithm algorithm = algorithms[a];
            File csv = new File(outputDir, algorithm + ".csv");
            try (PrintWriter out = new PrintWriter(csv, StandardCharsets.UTF_8)) {
                out.println("Solución de referencia;Profesorado de Algoritmos de Búsqueda II;-;" + algorithm);
                for (int f = 0; f < files.length; f++) {
                    Instance instance = new Instance(files[f].getPath());
                    long start = System.nanoTime();
                    Solution solution = algorithm.run(instance);
                    double seconds = (System.nanoTime() - start) / 1e9;
                    if (!Evaluator.isFeasible(solution, instance)) {
                        throw new IllegalStateException(algorithm + " ha generado una solución no factible en "
                                + instance.getName());
                    }
                    double value = Evaluator.evaluate(solution, instance);
                    values[a][f] = value;
                    times[a][f] = seconds;
                    out.println(instance.getName() + ";" + format(value) + ";"
                            + String.format(Locale.ROOT, "%.2f", seconds) + ";" + join(solution.solution()));
                    System.out.printf(Locale.ROOT, "%-6s %-14s %12s %8.2f s%n",
                            algorithm, instance.getName(), format(value), seconds);
                }
            }
        }

        try (PrintWriter md = new PrintWriter(new File(outputDir, "resultados.md"), StandardCharsets.UTF_8)) {
            StringBuilder header = new StringBuilder("| Instancia | M | G | Referencia |");
            StringBuilder sep = new StringBuilder("|---|---:|---:|---:|");
            for (Algorithm algorithm : algorithms) {
                header.append(" ").append(algorithm).append(" F.O. | Desv. (%) | Tiempo (s) |");
                sep.append("---:|---:|---:|");
            }
            md.println(header);
            md.println(sep);
            for (int f = 0; f < files.length; f++) {
                Instance instance = new Instance(files[f].getPath());
                double ref = REFERENCE.getOrDefault(instance.getName(), Double.NaN);
                StringBuilder row = new StringBuilder("| " + instance.getName() + " | "
                        + instance.getNumberOfElements() + " | " + instance.getNumberOfGroups() + " | "
                        + format(ref) + " |");
                for (int a = 0; a < algorithms.length; a++) {
                    double dev = 100.0 * (values[a][f] - ref) / ref;
                    row.append(" ").append(format(values[a][f])).append(" | ")
                            .append(String.format(Locale.ROOT, "%+.2f", dev)).append(" | ")
                            .append(String.format(Locale.ROOT, "%.2f", times[a][f])).append(" |");
                }
                md.println(row);
            }
        }
        System.out.println("Resultados escritos en " + new File(outputDir).getAbsolutePath());
    }

    private static int numberInName(File f) {
        String digits = f.getName().replaceAll("\\D+", "");
        return digits.isEmpty() ? Integer.MAX_VALUE : Integer.parseInt(digits);
    }

    private static String format(double v) {
        if (Double.isNaN(v)) return "-";
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.ROOT, "%.2f", v);
    }

    private static String join(Integer[] sol) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sol.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(sol[i]);
        }
        return sb.toString();
    }
}
