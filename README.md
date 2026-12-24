# Solución de referencia — Práctica 2 (convocatoria extraordinaria): El Parque de Conservación Humana

| | |
|---|---|
| **Autores** | Sergio Cavero Díaz, José Manuel Colmenar Verdugo, Eduardo García Pardo, Javier Yuste Moure [REVISAR] |
| **Fecha** | 24 de diciembre de 2026 |
| **Asignatura** | Algoritmos de Búsqueda II — Grado en Inteligencia Artificial |
| **Institución** | Universidad Rey Juan Carlos |
| **Depósito** | BURJC Digital (https://burjcdigital.urjc.es) y Software Heritage (SWHID pendiente) — Handle: https://hdl.handle.net/10115/544177 |
| **Licencia** | MIT (ver [LICENSE](LICENSE)) |

> Material docente en abierto de la Universidad Rey Juan Carlos.

## Qué práctica resuelve

Este repositorio contiene la **solución de referencia** de la **Práctica 2 de la convocatoria extraordinaria** de la asignatura
*Algoritmos de Búsqueda II* (curso 2026-27): **«El Parque de Conservación Humana»**. El enunciado pide metaheurísticas de los **bloques III y IV** (algoritmos de enjambre y algoritmos evolutivos); aquí se resuelve con un **algoritmo memético** (evolutivo, algoritmo 1) y una **colonia de hormigas MAX-MIN** (enjambre, algoritmo 2).

El proyecto parte de la plantilla que se entregó al estudiantado
(`Algoritmos-de-busqueda-II/2026-ABIIPractica1Template`, Java 21 + Maven) y respeta todas sus reglas: las
clases originales de `Model` y la carpeta `src/test` de la plantilla no se han modificado (solo
se han añadido clases y pruebas nuevas), y `Algorithm1`/`Algorithm2` implementan la interfaz
`Algorithm`.

## El problema

Hay que repartir $M$ humanos en exactamente $G$ hábitats del mismo tamaño $S = M/G$
maximizando la heterogeneidad total, es decir, la suma de las heterogeneidades $d_{ij}$ entre
cada par de humanos que comparten hábitat:

$$
\max Z = \sum_{g=1}^{G} \sum_{i=1}^{M} \sum_{j=i+1}^{M} d_{ij}\, x_{ig}\, x_{jg}
\quad \text{s.a.} \quad \sum_{g} x_{ig} = 1 \;\forall i, \qquad \sum_{i} x_{ig} = S \;\forall g .
$$

En la literatura se conoce como *Maximally Diverse Grouping Problem* (MDGP). Una solución se
representa con un vector de $M$ enteros: la posición $i$ indica el hábitat del humano $i$
(formato exigido en el fichero CSV de la entrega).

### Ideas comunes a los dos algoritmos

- **Evaluación incremental** (`Model/GroupingState.java`). Se mantiene la matriz
  `contrib[i][g]` = suma de $d_{ik}$ para los humanos $k$ del hábitat $g$. Con ella, añadir el
  humano $i$ al hábitat $g$ aporta `contrib[i][g]` y el intercambio de dos humanos $i$ (hábitat
  $a$) y $j$ (hábitat $b$) cambia la función objetivo en
  `contrib[i][b] - contrib[i][a] + contrib[j][a] - contrib[j][b] - 2 d(i,j)`: cada movimiento se
  evalúa en $O(1)$ y se aplica en $O(M)$, en lugar de recalcular $O(M^2)$.
- **Vecindario de intercambio** (`Algorithms/LocalSearch/SwapLocalSearch.java`). Como todos los
  hábitats deben tener exactamente $S$ humanos, el movimiento que conserva la factibilidad es
  intercambiar los hábitats de dos humanos. La búsqueda local es de **primera mejora**, recorre
  los humanos en orden aleatorio y para cuando una pasada completa no mejora (óptimo local).
- **Límite de tiempo**: 10 ms por humano, entre 1 s y 10 s por instancia
  (`Algorithms/TimeBudget.java`), muy por debajo de los 60 s permitidos.

## Algoritmos

### Algoritmo 1 — Algoritmo memético (`Algorithms/Algorithm1.java`, `Algorithms/Metaheuristics/MemeticAlgorithm.java`)

Algoritmo genético de estado estacionario combinado con búsqueda local:

- **Codificación**: vector de asignación (humano → hábitat).
- **Población inicial**: 10 soluciones aleatorias (`RandomConstructive`) mejoradas con la
  búsqueda local de intercambio.
- **Selección**: torneo binario.
- **Cruce por grupos**: las etiquetas de los hábitats son arbitrarias (0,0,1,1 y 1,1,0,0 son la
  misma solución), así que un cruce posición a posición no tiene sentido. El hijo hereda
  hábitats completos alternando entre los padres: para cada hábitat del hijo se toma, del padre
  que corresponde, el hábitat con más humanos todavía libres. Los humanos que quedan sueltos se
  insertan de forma voraz en el hábitat no lleno donde más aportan (reparación).
- **Mutación**: con probabilidad 0,5, $\max(1, M/20)$ intercambios aleatorios.
- **Mejora**: cada hijo se lleva a un óptimo local con la búsqueda de intercambio (lo que hace
  memético al genético).
- **Reemplazo**: el hijo sustituye al peor individuo si es mejor y su valor no está ya en la
  población (preserva la diversidad).

### Algoritmo 2 — Colonia de hormigas MAX-MIN (`Algorithms/Algorithm2.java`, `Algorithms/Metaheuristics/AntColonyOptimization.java`)

- **Feromona sobre pares**: $\tau_{ij}$ mide lo deseable que es que $i$ y $j$ compartan
  hábitat (independiente de la etiqueta del hábitat). Inicialmente vale 1.
- **Construcción de cada hormiga**: los humanos se recorren en orden aleatorio y cada uno va al
  hábitat no lleno $g$ elegido por ruleta con probabilidad proporcional a
  $\bar\tau(i,g) \cdot \eta(i,g)^{\beta}$, donde $\bar\tau(i,g)$ es la feromona media entre $i$
  y los miembros actuales de $g$ y $\eta(i,g)$ la heterogeneidad media con ellos. Para un hábitat
  vacío se usan las medias de $i$ con todos los humanos.
- **Búsqueda local** de intercambio sobre la mejor hormiga de cada iteración.
- **Actualización MMAS**: evaporación $\tau \leftarrow (1-\rho)\tau$ y depósito $+\rho$ en los
  pares que comparten hábitat en la solución de refuerzo (alternando la mejor de la iteración y
  la mejor global); los valores se mantienen en $[\tau_{min}, 1]$.
- Parámetros: 10 hormigas, $\rho = 0{,}1$, $\beta = 2$, $\tau_{min} = 0{,}01$.

## Cómo compilar y ejecutar

Requisitos: Java 21 o superior y Maven 3.

```bash
# Compilar y ejecutar todas las pruebas (las de la plantilla y las añadidas).
# Las pruebas de Algorithm1Test y Algorithm2Test ejecutan cada algoritmo sobre todas las
# instancias, por lo que tardan aproximadamente 40 s cada una.
mvn package

# Solo compilar, sin pruebas
mvn -DskipTests package

# Experimentación: ejecuta los dos algoritmos sobre todas las instancias y escribe
# results/Memetico.csv, results/ACO.csv (formato de entrega del enunciado) y results/resultados.md
java -cp target/classes es.urjc.grafo.ABII.Experiments.Main src/main/resources/instances/test results
```

Los algoritmos usan una semilla fija (`20252026`), pero se detienen por tiempo, así que los
resultados pueden variar ligeramente entre ejecuciones y máquinas. Los constructores
`Algorithm1(semilla, milisegundos)` y `Algorithm2(semilla, milisegundos)` permiten cambiar la
semilla y el límite de tiempo.

## Estructura del código

```
src/main/java/es/urjc/grafo/ABII/
├── Algorithms/
│   ├── Algorithm.java, Algorithm1.java (memético), Algorithm2.java (ACO)
│   ├── TimeBudget.java                     límite de tiempo
│   ├── Constructive/GreedyRandomizedConstructive.java, RandomConstructive.java
│   ├── LocalSearch/SwapLocalSearch.java
│   └── Metaheuristics/MemeticAlgorithm.java, AntColonyOptimization.java
├── Experiments/Main.java                   experimentación y ficheros de entrega
└── Model/
    ├── Instance.java, Solution.java, Evaluator.java   (plantilla, sin cambios)
    └── GroupingState.java                 solución con evaluación incremental (añadida)
src/test/java/
├── Algorithm1Test.java, Algorithm2Test.java, AlgorithmGeneralTest.java   (plantilla, sin cambios)
└── GroupingStateTest.java   (pruebas añadidas)
results/                 CSV de entrega y tabla de resultados generados con Experiments.Main
```

## Resultados

Una ejecución de cada algoritmo por instancia con la configuración por defecto, en un
Apple M3 Pro con 18 GB de RAM, macOS 15 y Java 24 (GraalVM CE). La columna *Referencia* contiene
los valores que el enunciado exige igualar o superar (maximización) (son los mismos que usan las pruebas de la plantilla y
el fichero `Comparacion.xlsx`). La desviación se calcula como (valor − referencia) / referencia; un valor positivo indica que se supera la referencia.

| Instancia | M | G | Referencia | Memetico F.O. | Desv. (%) | Tiempo (s) | ACO F.O. | Desv. (%) | Tiempo (s) |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Humanos1.txt | 60 | 6 | 24876 | 25228.98 | +1.42 | 1.00 | 25208.29 | +1.34 | 1.00 |
| Humanos2.txt | 120 | 10 | 58963 | 60260.54 | +2.20 | 1.20 | 60191.48 | +2.08 | 1.20 |
| Humanos3.txt | 240 | 12 | 385404 | 391254.97 | +1.52 | 2.40 | 391166.84 | +1.50 | 2.40 |
| Humanos4.txt | 480 | 20 | 869743 | 882903.22 | +1.51 | 4.80 | 882825.73 | +1.50 | 4.80 |
| Humanos5.txt | 12 | 4 | 1000 | 1000 | +0.00 | 1.00 | 1000 | +0.00 | 1.00 |
| Humanos6.txt | 60 | 6 | 15736 | 19123 | +21.52 | 1.00 | 19123 | +21.52 | 1.00 |
| Humanos7.txt | 960 | 24 | 954258 | 1208491 | +26.64 | 9.60 | 1189358 | +24.64 | 9.60 |
| Humanos8.txt | 240 | 12 | 120243 | 153929.59 | +28.02 | 2.40 | 153341.30 | +27.53 | 2.40 |
| Humanos9.txt | 480 | 20 | 287381 | 375221.93 | +30.57 | 4.80 | 368815.80 | +28.34 | 4.80 |
| Humanos10.txt | 480 | 20 | 284624 | 373874.45 | +31.36 | 4.80 | 367143.10 | +28.99 | 4.80 |

Los dos algoritmos superan la referencia en todas las instancias (en `Humanos5.txt`, con solo 12 humanos, la igualan) y emplean, en total, unos 42 s para las 10 instancias, frente a los 600 s permitidos.
Los ficheros `results/*.csv` siguen el formato de entrega del enunciado (cabecera
`Nombre;Apellidos;DNI;Metaheurística` y una línea `instancia;valor;tiempo (s);solución` por
instancia). El fichero `Comparacion.xlsx` de la plantilla se conserva sin rellenar. (`GreedyRandomizedConstructive` se incluye por ser común con la solución de la práctica 1, aunque estos algoritmos no lo usan.)

## Uso de inteligencia artificial

El código, las pruebas añadidas y este README se han desarrollado con ayuda de un asistente de
inteligencia artificial generativa (Claude, de Anthropic), a partir de los enunciados oficiales y
de la plantilla de la práctica. Los autores han revisado el código y los resultados [REVISAR].

## Licencia

Distribuido bajo la licencia MIT. Consulte el fichero [LICENSE](LICENSE).
