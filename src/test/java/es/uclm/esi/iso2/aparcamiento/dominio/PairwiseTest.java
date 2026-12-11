package es.uclm.esi.iso2.aparcamiento.dominio;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Apartado 7 del PDF: pairwise, 36 casos válidos y 5 inválidos (PW-01 a PW-41). Los casos están en {@code src/test/resources/pairwise.csv}. */
@DisplayName("Apartado 7 · Pairwise (PW)")
class PairwiseTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/pairwise.csv", numLinesToSkip = 1)
    void calcularCoste(String caso, String entrada, String salida, String esperado, String ticket) {
        CasosCoste.comprobar(caso, entrada, salida, esperado, ticket);
    }
}
