package es.uclm.esi.iso2.aparcamiento.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Casos extra de conjetura de errores del anexo A.3 del PDF (X-01 a X-03). */
@DisplayName("Anexo A.3 · Conjetura de errores (X)")
class ExtraTest {

    private static final CalculadoraAparcamiento CALCULADORA = new CalculadoraAparcamiento(new TarifaEstandar());
    private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 12, 5, 10, 0);

    @Test
    @DisplayName("X-01 · de LocalDateTime.MIN a LocalDateTime.MAX termina en un tiempo razonable")
    void fechasExtremas() {
        BigDecimal coste = assertTimeoutPreemptively(Duration.ofSeconds(10),
                () -> CALCULADORA.calcularCoste(LocalDateTime.MIN, LocalDateTime.MAX));
        assertEquals(0, esperadoPorFormula(LocalDateTime.MIN, LocalDateTime.MAX).compareTo(coste), "importe " + coste);
    }

    @Test
    @DisplayName("X-02 · 30 min y 1 ns cuentan como 31 minutos: 0,05 €")
    void unNanosegundoEsFraccion() throws EstanciaInvalidaException {
        BigDecimal coste = CALCULADORA.calcularCoste(ENTRADA, ENTRADA.plusMinutes(30).plusNanos(1));
        assertEquals(0, new BigDecimal("0.05").compareTo(coste), "importe " + coste);
    }

    @Test
    @DisplayName("X-03 · una salida 1 ns anterior a la entrada es un error")
    void unNanosegundoAntes() {
        assertThrows(SalidaAnteriorAEntradaException.class, () -> CALCULADORA.calcularCoste(ENTRADA, ENTRADA.minusNanos(1)));
    }

    /** Importe esperado calculado con la fórmula directa: 20 € por cada día completo y el precio del resto. */
    private static BigDecimal esperadoPorFormula(LocalDateTime entrada, LocalDateTime salida) {
        Duration duracion = Duration.between(entrada, salida);
        long minutos = duracion.getSeconds() / 60 + (duracion.getSeconds() % 60 != 0 || duracion.getNano() != 0 ? 1 : 0);
        long dias = minutos / 1440;
        long resto = minutos % 1440;
        BigDecimal total = new BigDecimal("20").multiply(BigDecimal.valueOf(dias));
        if (resto > 0) {
            long cobrables = dias == 0 ? Math.max(0, resto - 30) : resto;
            total = total.add(new BigDecimal("0.05").multiply(BigDecimal.valueOf(cobrables)).min(new BigDecimal("20")));
        }
        return total;
    }
}
