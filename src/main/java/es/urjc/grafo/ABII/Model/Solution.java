package es.urjc.grafo.ABII.Model;

/**
 * Representa una solución al problema, donde cada índice del array corresponde a un elemento
 * y el valor en ese índice es el grupo asignado a ese elemento.
 * 
 * Por ejemplo, si el número de elementos es 4 y el número de grupos es 2, una solución posible podría ser:
 * [0, 1, 0, 1]
 * Esto indica que el elemento 0 está en el grupo 0, el elemento 1 está en el grupo 1, el elemento 2 está en el grupo 0 y el elemento
 * 3 está en el grupo 1.
 * 
 * Por lo tanto, importante:
 * - Si hay 4 elementos, el array debe tener una longitud de 4, del 0 al 3.
 * - Si hay 2 grupos, los valores en el array deben ser 0 o 1.
 */
public record Solution(Integer[] solution) {
}
