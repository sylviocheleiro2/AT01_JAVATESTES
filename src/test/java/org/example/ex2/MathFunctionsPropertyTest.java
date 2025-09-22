package org.example.ex2;

import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;

import static org.junit.jupiter.api.Assertions.*;

public class MathFunctionsPropertyTest {

    /**
     * Teste 1: MultiplyByTwo sempre retorna um número par
     * Propriedade: Para qualquer número inteiro, multiplicar por 2 sempre resulta em um número par
     */
    @Property
    void multiplyByTwoAlwaysReturnsEvenNumber(@ForAll int number) {
        // Executa a função
        int result = MathFunctions.multiplyByTwo(number);

        // Verifica a propriedade: resultado deve ser par
        assertTrue(result % 2 == 0, "O resultado deve ser sempre par");
    }

    /**
     * Teste 2: GenerateMultiplicationTable - todos elementos são múltiplos do número original
     * Propriedade: Cada elemento da tabela deve ser múltiplo do número base
     */
    @Property
    void multiplicationTableElementsAreMultiples(
            @ForAll @IntRange(min = 1, max = 100) int number,
            @ForAll @IntRange(min = 1, max = 10) int limit) {

        // Executa a função
        int[] table = MathFunctions.generateMultiplicationTable(number, limit);

        // Verifica a propriedade: todos elementos devem ser múltiplos do número
        for (int i = 0; i < table.length; i++) {
            assertTrue(table[i] % number == 0,
                    "Elemento " + table[i] + " deve ser múltiplo de " + number);
        }
    }

    /**
     * Teste 3: IsPrime - números primos não têm divisores além de 1 e eles mesmos
     * Propriedade: Se um número é primo, ele só é divisível por 1 e por ele mesmo
     */
    @Property
    void primeNumbersHaveNoDivisorsExceptOneAndItself(
            @ForAll @IntRange(min = 2, max = 1000) int number) {

        // Só testa se o número for realmente primo
        Assume.that(MathFunctions.isPrime(number));

        // Verifica a propriedade: não deve ter divisores além de 1 e ele mesmo
        for (int i = 2; i < number; i++) {
            assertFalse(number % i == 0,
                    "Número primo " + number + " não deve ser divisível por " + i);
        }
    }

    /**
     * Teste 4: CalculateAverage - resultado sempre está entre min e max do array
     * Propriedade: A média sempre está entre o menor e maior valor do array
     */
    @Property
    void averageIsBetweenMinAndMax(@ForAll("nonEmptyIntArrays") int[] numbers) {
        // Executa a função
        double average = MathFunctions.calculateAverage(numbers);

        // Encontra min e max do array
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;

        for (int num : numbers) {
            if (num < min) min = num;
            if (num > max) max = num;
        }

        // Verifica a propriedade: média deve estar entre min e max
        assertTrue(average >= min, "Média deve ser >= que o menor valor");
        assertTrue(average <= max, "Média deve ser <= que o maior valor");
    }

    /**
     * Gerador personalizado para arrays não vazios
     */
    @Provide
    Arbitrary<int[]> nonEmptyIntArrays() {
        return Arbitraries.integers()
                .between(-1000, 1000)
                .array(int[].class)
                .ofMinSize(1)  // Garante que o array não está vazio
                .ofMaxSize(20); // Limita o tamanho para facilitar os testes
    }

    /**
     * Teste adicional: CalculateAverage com array vazio deve lançar exceção
     */
    @Property
    void calculateAverageWithEmptyArrayThrowsException() {
        int[] emptyArray = new int[0];

        assertThrows(IllegalArgumentException.class, () -> {
            MathFunctions.calculateAverage(emptyArray);
        });
    }

    /**
     * Teste adicional: CalculateAverage com array null deve lançar exceção
     */
    @Property
    void calculateAverageWithNullArrayThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            MathFunctions.calculateAverage(null);
        });
    }
}