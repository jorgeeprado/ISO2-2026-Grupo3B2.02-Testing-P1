package es.uclm.esi.iso2.aparcamiento.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import es.uclm.esi.iso2.aparcamiento.dominio.CalculadoraAparcamiento;
import es.uclm.esi.iso2.aparcamiento.dominio.TarifaEstandar;

/**
 * Anexo A.2 del PDF: diálogo por consola con entrada preparada y salida en memoria (UI-01 a UI-08).
 *
 * <p>La entrada se prepara con {@code Charset.defaultCharset()}, que es el que usa {@code Scanner(InputStream)};
 * si no, la «í» de UI-08 no llegaría bien en Windows (apartado 10.3 del PDF).
 */
@DisplayName("Anexo A.2 · Diálogo por consola (UI)")
class AplicacionAparcamientoTest {

    private static final String ENTRADA = "Ticket de ENTRADA";
    private static final String COSTE = "Coste de la estancia: ";
    private static final String FIN = "Hasta pronto!";
    private static final String DIA_1H = "05/12/2026 10:00\n05/12/2026 11:00\n";

    /** Ejecuta el programa con las líneas de teclado indicadas y devuelve lo que sale por pantalla. */
    private static String ejecutar(String teclado) {
        ByteArrayOutputStream pantalla = new ByteArrayOutputStream();
        Consola consola = new Consola(new ByteArrayInputStream(teclado.getBytes(Charset.defaultCharset())),
                new PrintStream(pantalla, true, StandardCharsets.UTF_8));
        new AplicacionAparcamiento(consola, new CalculadoraAparcamiento(new TarifaEstandar()), new ConversorFechaHora()).ejecutar();
        return pantalla.toString(StandardCharsets.UTF_8);
    }

    private static int veces(String texto, String trozo) {
        return texto.split(java.util.regex.Pattern.quote(trozo), -1).length - 1;
    }

    static Stream<Arguments> dialogos() {
        return Stream.of(
                Arguments.of("UI-01", "05/12/2026 10:00\n06/12/2026 11:00\nn", List.of(COSTE + "23,00 EUR", FIN), 1, 1),
                Arguments.of("UI-02", "hola\n05/12/2026 10:00\n05/12/2026 11:00\nn",
                        List.of("\"hola\" no es una fecha y hora valida", COSTE + "1,50 EUR", FIN), 2, 1),
                Arguments.of("UI-03", "05/12/2026 10:00\n05/12/2026 09:00\nn",
                        List.of("No se puede calcular el coste: La salida no puede ser anterior a la entrada.", FIN), 1, 0),
                Arguments.of("UI-04", "", List.of(ENTRADA, FIN), 1, 0),
                Arguments.of("UI-05", DIA_1H + "n", List.of(COSTE + "1,50 EUR", FIN), 1, 1),
                Arguments.of("UI-06", DIA_1H + "s", List.of(COSTE + "1,50 EUR", FIN), 2, 1),
                Arguments.of("UI-07", DIA_1H + "si", List.of(COSTE + "1,50 EUR", FIN), 2, 1),
                Arguments.of("UI-08", DIA_1H + "sí", List.of(COSTE + "1,50 EUR", FIN), 2, 1));
    }

    /** @param pideEntrada cuántas veces se pide el ticket de ENTRADA; @param costes cuántos importes se muestran */
    @ParameterizedTest(name = "{0}")
    @MethodSource("dialogos")
    void dialogo(String caso, String teclado, List<String> debeMostrar, int pideEntrada, int costes) {
        String pantalla = ejecutar(teclado);

        for (String texto : debeMostrar) {
            assertTrue(pantalla.contains(texto), caso + ": falta «" + texto + "» en\n" + pantalla);
        }
        assertEquals(pideEntrada, veces(pantalla, ENTRADA), caso + ": veces que pide la ENTRADA");
        assertEquals(costes, veces(pantalla, COSTE), caso + ": veces que muestra el coste");
        assertTrue(pantalla.trim().endsWith(FIN), caso + ": termina con «" + FIN + "»");
    }

    @Test
    @DisplayName("La pantalla explica la tarifa y el formato de fecha antes de pedir los datos")
    void cabecera() {
        String pantalla = ejecutar("");
        assertTrue(pantalla.contains("Calculo del coste de una estancia"), pantalla);
        assertTrue(pantalla.contains(ConversorFechaHora.PATRON), pantalla);
        assertFalse(pantalla.contains(COSTE), pantalla);
    }
}
