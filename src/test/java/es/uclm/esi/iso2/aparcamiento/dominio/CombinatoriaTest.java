package es.uclm.esi.iso2.aparcamiento.dominio;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Apartado 5 del PDF: los 432 casos válidos (A × N × M × S) y los 5 inválidos (CB-001 a CB-437). Los casos están en {@code src/test/resources/combinatoria.csv}. */
@DisplayName("Apartado 5 · Combinatoria (CB)")
class CombinatoriaTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/combinatoria.csv", numLinesToSkip = 1)
    void calcularCoste(String caso, String entrada, String salida, String esperado, String ticket) {
        CasosCoste.comprobar(caso, entrada, salida, esperado, ticket);
    }
}
