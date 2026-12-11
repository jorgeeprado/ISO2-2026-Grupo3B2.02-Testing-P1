package es.uclm.esi.iso2.aparcamiento.dominio;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Apartado 9 del PDF: MC/DC de la validación de la estancia (MC-01 a MC-04). Los casos están en {@code src/test/resources/mcdc.csv}. */
@DisplayName("Apartado 9 · MC/DC (MC)")
class McdcTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/mcdc.csv", numLinesToSkip = 1)
    void calcularCoste(String caso, String entrada, String salida, String esperado, String ticket) {
        CasosCoste.comprobar(caso, entrada, salida, esperado, ticket);
    }
}
