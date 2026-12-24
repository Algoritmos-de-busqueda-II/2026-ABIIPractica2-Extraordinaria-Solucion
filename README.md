
# Práctica Obligatoria 1: El Parque de Conservación Humana

> Este enunciado ha sido elaborado a partir del enunciado oficial colgado en el Aula Virtual de la asignatura. En caso de
> duda, prevalecerá el enunciado oficial.

## Información de la Asignatura
**Algoritmos de Búsqueda II** — Curso 2025/2026  
**Grado en Inteligencia Artificial** — Universidad Rey Juan Carlos

## Objetivo
El propósito de esta práctica es desarrollar la capacidad de abordar un problema de optimización aplicando técnicas heurísticas y metaheurísticas.

## Obligatoriedad
La entrega de esta práctica es obligatoria y debe realizarse de forma individual, siguiendo los plazos y directrices publicados en el aula virtual. El trabajo debe ajustarse a las instrucciones de este documento.

## Prerrequisitos
Se recomienda haber completado las prácticas optativas previas para afrontar este reto con mayor soltura.

## Descripción del Problema

Los alienígenas Trampianos, procedentes de una galaxia tan remota que su nombre es impronunciable, han conquistado la Tierra. Como parte de su plan de preservación de especies, han decidido crear una red de parques de conservación humana repartidos por el universo. Estos parques serán una atracción turística para la élite galáctica, donde los visitantes podrán observar a los humanos interactuar en hábitats controlados.

Para garantizar el máximo entretenimiento y valor científico, los Trampianos desean maximizar la diversidad conductual de los humanos en cada parque. Cada humano se caracteriza por una serie de atributos conductuales, como:

- Nivel de adicción al café
- Habilidad para crear memes
- Resistencia a los lunes
- Capacidad de sobrevivir sin el móvil
- (y otros rasgos medibles en xenobiología social)

Solo aquellos humanos que ayuden a los Trampianos a desarrollar un algoritmo capaz de distribuir a los humanos en los parques maximizando la diversidad conductual serán liberados.


![Descripción del problema](imagen.jpeg)


El objetivo consiste en distribuir un conjunto de $M$ humanos en exactamente $G$ grupos disjuntos (hábitats), de modo que cada hábitat contenga el mismo número de individuos $S$, tal que:

$$
S = \frac{M}{G}, \quad S \in \mathbb{Z}
$$

La diversidad de un hábitat se define como la suma de las diversidades entre cada par de humanos que lo integran. La diversidad entre dos humanos $i$ y $j$ se mide mediante una función de distancia $d_{ij}$, que cuantifica cuán diferentes son en términos de sus atributos conductuales.

Para modelar este problema, se definen las variables de decisión binarias $x_{ig}$ tal que:

$$
x_{ig} =
\begin{cases}
1 & \text{si el humano } i \text{ es asignado al hábitat } g, \\
0 & \text{en otro caso}.
\end{cases}
$$

Por lo tanto, el problema puede formularse como maximizar la diversidad, sujeta a las restricciones que aseguran que cada humano es asignado a exactamente un hábitat y que cada hábitat contiene exactamente $S$ humanos:

$$
\begin{aligned}
\max \quad & Z = \sum_{g=1}^{G} \sum_{i=1}^{M} \sum_{j=i+1}^{M} d_{ij} \, x_{ig} \, x_{jg} \\[6pt]
\text{s.a.} \quad & \sum_{g=1}^{G} x_{ig} = 1, \quad \forall i = 1, \ldots, M \\[6pt]
& \sum_{i=1}^{M} x_{ig} = S, \quad \forall g = 1, \ldots, G \\[6pt]
& x_{ig} \in \{0, 1\}, \quad \forall i = 1, \ldots, M, \quad \forall g = 1, \ldots, G
\end{aligned}
$$

Ahora la decisión es tuya: ¿prefieres ser liberado y convertirte en un traidor por ayudar a los Trampianos, o quedarte en la Tierra y arriesgarte a ser parte de un experimento alienígena?

## Instancias

Junto con el enunciado se proporcionarán las instancias que deben utilizarse para la evaluación de la práctica. El formato de las instancias incluye:

1. Una primera línea donde se indica el número de humanos ($M$) y el número de hábitats ($G$).  
2. A continuación, varias líneas, cada una con tres valores: $i$, $j$, y $d_{ij}$, que representan la distancia entre los humanos $i$ y $j$. La lista incluye todas las combinaciones posibles de pares de humanos $(i, j)$, donde $i \neq j$ y $i < j$. Esto asegura que no se consideren distancias redundantes ni distancias de un humano consigo mismo.

### Ejemplo de Instancia

```
10 2
0 1 88
0 2 53
0 3 26
0 4 29
0 5 82
0 6 17
```

En este ejemplo, hay 10 humanos ($M=10$) que deben ser distribuidos en 2 hábitats, cada uno con 5 humanos (10/2=5). 
La distancia entre el humano 0 y el humano 1 es 88, entre el humano 0 y el humano 2 es 53, y así sucesivamente.

## Tarea a Realizar

El alumno debe implementar los algoritmos necesarios para encontrar soluciones aproximadas al problema propuesto. 
La propuesta algorítmica estará basada en una metodología metaheurística. En particular, el alumno puede escoger entre las metodologías vistas en clase, siempre y cuando no haya empleado ya esa metodología para otra práctica entregable.
## Evaluación

Los estudiante deben implementar, de manera individual, un algoritmo metaheurístico que supere un baseline obtenido como resultado de ejecutar un algoritmo constructivo aleatorio. El algoritmo debe incluir al menos:

- Una técnica de construcción de soluciones.
- Una técnica de búsqueda local.

### Criterios de Evaluación

1. **Factibilidad:** El algoritmo debe proporcionar soluciones factibles para el problema.
2. **Calidad:** La solución obtenida debe mejorar los resultados propuestos en el baseline de comparación.
3. **Eficiencia:** El tiempo de ejecución promedio no debe superar los 60 segundos por instancia.

Si el algoritmo no cumple con estos criterios, podrá ser evaluado como **NO APTO**. Además, el profesor podrá realizar una defensa de prácticas para verificar la autoría del trabajo.

### Puntuación

- **Algoritmo metaheurístico 1 (Obligatorio):** Máximo 6.5 puntos.  
- **Algoritmo metaheurístico 2 (Opcional):** Máximo 2.5 puntos.  
- **Ranking algorítmico:** Máximo 1 punto.

## Mecanismo de entrega
Se deberá entregar una carpeta comprimida en formato .zip a través de la tarea disponible en el Aula antes de la fecha límite indicada en dicha tarea. 
La carpeta comprimida .zip debe contar con las siguientes carpetas y ficheros: 

-	**Repositorio de GitHub**: se deberá resolver el ejercicio haciendo uso de la plataforma GitHub Classroom. Para ello, el estudiante aceptará la entrega y subirá sus implementaciones al repositorio creado por la actividad. 
-	**Código fuente**: Carpeta src del proyecto con el código del algoritmo desarrollado. El código entregado debe ser el mismo que el que se encuentra depositado en el repositorio de GitHub.
-	**Fichero en formato csv**: escribir un fichero de texto separado por “;” indicando lo siguiente en cada una de las líneas: nombre de la instancia, valor de la función objetivo de la mejor solución encontrada, tiempo necesitado, y mejor solución obtenida. 
Concretamente, el formato será el que se muestra en el siguiente ejemplo:

```
    Nombre;Apellidos;DNI;Metaheurística empleada
    instancia1.txt;145;39;0,0,1,1
    instancia2.txt;1545;21;0,1,2,0,2,1
    instancia3.txt;262;45;0,1,0,2,1,2
```

El formato de la solución, tal y como se indica en el ejemplo anterior, será un listado de $M$ números separados por comas.
En el caso concreto de la solución 0,1,0,2,1,2 ,esto significa que los humanos con índices 0 y 2 han sido asignados al hábitat 0, los humanos con índices 1 y 4 al hábitat 1, y los humanos con índices 3 y 5 al hábitat 2.

- **Archivo Excel**: Tablas comparativas con respecto a los mejores valores conocidos para cada instancia, reportando: valor de la función objetivo y tiempo en segundos. Junto al código, se incluye una plantilla para facilitar la realización de la comparativa. Se debe utilizar obligatoriamente el fichero excel que se encuentra en la raíz del repositorio de GitHub (Comparacion.xlsx).

