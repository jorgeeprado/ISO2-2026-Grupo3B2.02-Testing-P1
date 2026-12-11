package es.uclm.esi.iso2.aparcamiento.dominio;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Apartado 8 del PDF: cobertura de decisiones del dominio (DC-01 a DC-10). Los casos están en {@code src/test/resources/decisiones.csv}. */
@DisplayName("Apartado 8 · Cobertura de decisiones (DC)")
class DecisionesTest {

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/decisiones.csv", numLinesToSkip = 1)
    void calcularCoste(String caso, String entrada, String salida, String esperado, String ticket) {
        CasosCoste.comprobar(caso, entrada, salida, esperado, ticket);
    }
}
