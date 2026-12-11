package es.uclm.esi.iso2.aparcamiento;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * No sale del PDF: {@code Main} solo conecta las piezas y no tiene lógica, pero JaCoCo cuenta la clase.
 * Se ejecuta de principio a fin con un teclado y una pantalla en memoria. Se explica en el informe de pruebas.
 */
@DisplayName("Arranque · Main")
class MainTest {

    @Test
    @DisplayName("Main calcula una estancia y termina cuando el usuario contesta n")
    void arranca() {
        InputStream teclado = System.in;
        PrintStream pantalla = System.out;
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream("05/12/2026 10:00\n05/12/2026 11:00\nn\n".getBytes()));
            System.setOut(new PrintStream(salida, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setIn(teclado);
            System.setOut(pantalla);
        }
        String texto = salida.toString(StandardCharsets.UTF_8);
        assertTrue(texto.contains("Coste de la estancia: 1,50 EUR") && texto.contains("Hasta pronto!"), texto);
    }
}
