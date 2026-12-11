package es.uclm.esi.iso2.aparcamiento.dominio;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Apartado 6 del PDF: each use, 9 casos válidos y 5 inválidos (EU-01 a EU-14). Los casos están en {@code src/test/resources/each-use.csv}. */
@DisplayName("Apartado 6 · Each use (EU)")
class EachUseTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/each-use.csv", numLinesToSkip = 1)
    void calcularCoste(String caso, String entrada, String salida, String esperado, String ticket) {
        CasosCoste.comprobar(caso, entrada, salida, esperado, ticket);
    }
}
