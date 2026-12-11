package es.uclm.esi.iso2.aparcamiento.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Anexo A.1 del PDF: conversión de texto a fecha (CV-01 a CV-16). Los casos están en {@code src/test/resources/conversor.csv}. */
@DisplayName("Anexo A.1 · Conversor de fecha y hora (CV)")
class ConversorFechaHoraTest {

    private final ConversorFechaHora conversor = new ConversorFechaHora();

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/conversor.csv", numLinesToSkip = 1)
    void convertir(String caso, String texto, String esperado) throws FormatoFechaInvalidoException {
        if (esperado.equals("FormatoFechaInvalidoException")) {
            assertThrows(FormatoFechaInvalidoException.class, () -> conversor.convertir(texto), caso);
        } else {
            assertEquals(LocalDateTime.parse(esperado), conversor.convertir(texto), caso);
        }
    }
}
