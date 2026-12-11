package es.uclm.esi.iso2.aparcamiento.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Compara una fila de las tablas del PDF de la Pareja 2 con lo que hace la calculadora.
 *
 * <p>La columna «esperado» lleva un importe (por ejemplo {@code 41.55}) o el nombre de una excepción del
 * paquete {@code dominio}. En {@link FechaNulaException} se comprueba también qué ticket falta.
 * Los importes se comparan con {@code compareTo}, porque {@code equals} distingue 20,0 de 20,00.
 *
 * <p>No acaba en «Test», así que Surefire no la ejecuta: solo la usan las clases de test.
 */
final class CasosCoste {

    private static final CalculadoraAparcamiento CALCULADORA = new CalculadoraAparcamiento(new TarifaEstandar());

    private CasosCoste() {
    }

    static void comprobar(String caso, String entrada, String salida, String esperado, String ticket) {
        LocalDateTime tEntrada = entrada == null ? null : LocalDateTime.parse(entrada);
        LocalDateTime tSalida = salida == null ? null : LocalDateTime.parse(salida);

        if (esperado.endsWith("Exception")) {
            EstanciaInvalidaException error = assertThrows(claseDeExcepcion(esperado),
                    () -> CALCULADORA.calcularCoste(tEntrada, tSalida), caso);
            if (error instanceof FechaNulaException) {
                assertEquals(ticket, ((FechaNulaException) error).getTicket(), caso + ": ticket que falta");
            }
        } else {
            BigDecimal coste = assertDoesNotThrowCoste(caso, tEntrada, tSalida);
            assertEquals(0, new BigDecimal(esperado).compareTo(coste), caso + ": esperado " + esperado + ", obtenido " + coste);
            assertEquals(2, coste.scale(), caso + ": el importe lleva dos decimales");
        }
    }

    private static BigDecimal assertDoesNotThrowCoste(String caso, LocalDateTime entrada, LocalDateTime salida) {
        try {
            return CALCULADORA.calcularCoste(entrada, salida);
        } catch (EstanciaInvalidaException e) {
            throw new AssertionError(caso + ": no se esperaba excepción y salió " + e, e);
        }
    }

    @SuppressWarnings("unchecked")
    private static Class<? extends EstanciaInvalidaException> claseDeExcepcion(String nombre) {
        try {
            return (Class<? extends EstanciaInvalidaException>) Class.forName(CasosCoste.class.getPackageName() + "." + nombre);
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Excepción desconocida en el CSV: " + nombre, e);
        }
    }
}
