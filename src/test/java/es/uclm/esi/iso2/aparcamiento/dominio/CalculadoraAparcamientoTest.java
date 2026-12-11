package es.uclm.esi.iso2.aparcamiento.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** X-04 del anexo A.3 y la prueba de la calculadora con una tarifa simulada que sugiere el apartado 10.3 del PDF. */
@DisplayName("Anexo A.3 · Calculadora (X-04) y tarifa simulada")
class CalculadoraAparcamientoTest {

    @Test
    @DisplayName("X-04 · una calculadora sin tarifa lanza NullPointerException")
    void sinTarifa() {
        NullPointerException error = assertThrows(NullPointerException.class, () -> new CalculadoraAparcamiento(null));
        assertEquals("La tarifa es obligatoria", error.getMessage());
    }

    @Test
    @DisplayName("La calculadora valida la estancia y delega el precio en la tarifa")
    void delegaEnLaTarifa() throws EstanciaInvalidaException {
        BigDecimal precioFijo = new BigDecimal("7.77");
        Estancia[] recibida = new Estancia[1];
        Tarifa simulada = new Tarifa() {
            @Override
            public BigDecimal calcularCoste(Estancia estancia) {
                recibida[0] = estancia;
                return precioFijo;
            }

            @Override
            public String descripcion() {
                return "tarifa simulada";
            }
        };
        CalculadoraAparcamiento calculadora = new CalculadoraAparcamiento(simulada);
        LocalDateTime entrada = LocalDateTime.of(2026, 12, 5, 10, 0);
        LocalDateTime salida = entrada.plusMinutes(45);

        assertSame(precioFijo, calculadora.calcularCoste(entrada, salida));
        assertEquals(entrada, recibida[0].getEntrada());
        assertEquals(salida, recibida[0].getSalida());
        assertEquals("tarifa simulada", calculadora.descripcionTarifa());
        assertThrows(FechaNulaException.class, () -> calculadora.calcularCoste(null, salida));
    }

    @Test
    @DisplayName("La tarifa estándar explica cuánto cuesta")
    void descripcionDeLaTarifaEstandar() {
        String descripcion = new CalculadoraAparcamiento(new TarifaEstandar()).descripcionTarifa();
        assertTrue(descripcion.contains("30 minutos") && descripcion.contains("0,05") && descripcion.contains("20,00"), descripcion);
    }
}
