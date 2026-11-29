package com.fca.calidad.unitarias;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CalculadoraTest {

    private Calculadora calculadora;

    @BeforeEach
    public void setUp() {
        calculadora = new Calculadora();
    }

    @AfterEach
    public void despues() {
        System.out.println("termino el test");
    }

    // ================= SUMA =================

    @Test
    public void testSumaPositivos() {
        double operador1 = 5.0;
        double operador2 = 3.0;
        double resultadoEsperado = 8.0;

        double resultadoReal = calculadora.suma(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    @Test
    public void testSumaNegativos() {
        double operador1 = -4.0;
        double operador2 = -6.0;
        double resultadoEsperado = -10.0;

        double resultadoReal = calculadora.suma(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    @Test
    public void testSumaConCero() {
        double operador1 = 7.5;
        double operador2 = 0.0;
        double resultadoEsperado = 7.5;

        double resultadoReal = calculadora.suma(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    // ================= RESTA =================

    @Test
    public void testRestaPositivos() {
        double operador1 = 10.0;
        double operador2 = 4.0;
        double resultadoEsperado = 6.0;

        double resultadoReal = calculadora.resta(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    @Test
    public void testRestaResultadoNegativo() {
        double operador1 = 4.0;
        double operador2 = 10.0;
        double resultadoEsperado = -6.0;

        double resultadoReal = calculadora.resta(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    @Test
    public void testRestaNegativos() {
        double operador1 = -5.0;
        double operador2 = -3.0;
        double resultadoEsperado = -2.0;

        double resultadoReal = calculadora.resta(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    @Test
    public void testRestaConCero() {
        double operador1 = 8.5;
        double operador2 = 0.0;
        double resultadoEsperado = 8.5;

        double resultadoReal = calculadora.resta(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    // ================= MULTIPLICA =================

    @Test
    public void testMultiplicaPositivos() {
        double operador1 = 4.0;
        double operador2 = 2.5;
        double resultadoEsperado = 10.0;

        double resultadoReal = calculadora.multiplica(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    @Test
    public void testMultiplicaPositivoPorNegativo() {
        double operador1 = 6.0;
        double operador2 = -2.0;
        double resultadoEsperado = -12.0;

        double resultadoReal = calculadora.multiplica(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    @Test
    public void testMultiplicaDosNegativos() {
        double operador1 = -3.0;
        double operador2 = -3.0;
        double resultadoEsperado = 9.0;

        double resultadoReal = calculadora.multiplica(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    @Test
    public void testMultiplicaPorCero() {
        double operador1 = 15.0;
        double operador2 = 0.0;
        double resultadoEsperado = 0.0;

        double resultadoReal = calculadora.multiplica(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    // ================= DIVIDE =================

    @Test
    public void testDivideExacta() {
        double operador1 = 10.0;
        double operador2 = 2.0;
        double resultadoEsperado = 5.0;

        double resultadoReal = calculadora.divide(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    @Test
    public void testDivideConDecimales() {
        double operador1 = 10.0;
        double operador2 = 3.0;
        double resultadoEsperado = 3.333;

        double resultadoReal = calculadora.divide(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    @Test
    public void testDivideSignosOpuestos() {
        double operador1 = -15.0;
        double operador2 = 3.0;
        double resultadoEsperado = -5.0;

        double resultadoReal = calculadora.divide(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    @Test
    public void testDivideDosNegativos() {
        double operador1 = -20.0;
        double operador2 = -4.0;
        double resultadoEsperado = 5.0;

        double resultadoReal = calculadora.divide(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }

    @Test
    public void testDivideCeroEntreNumero() {
        double operador1 = 0.0;
        double operador2 = 5.0;
        double resultadoEsperado = 0.0;

        double resultadoReal = calculadora.divide(operador1, operador2);

        assertThat(resultadoReal).isCloseTo(resultadoEsperado, within(0.001));
    }
}
