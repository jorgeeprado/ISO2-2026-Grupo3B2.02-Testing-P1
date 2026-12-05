package es.uclm.esi.iso2.aparcamiento.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Punto de entrada de la lógica de negocio. No sabe nada de la consola: la interfaz de usuario
 * la recibe ya construida (inversión de dependencias).
 */
public final class CalculadoraAparcamiento {

    private final Tarifa tarifa;

    /**
     * @param tarifa regla de precios que se aplica
     */
    public CalculadoraAparcamiento(Tarifa tarifa) {
        this.tarifa = Objects.requireNonNull(tarifa, "La tarifa es obligatoria");
    }

    /**
     * Método del enunciado: recibe la fecha y hora de los tickets de entrada y de salida
     * y devuelve el coste total de la estancia.
     *
     * @param entrada fecha y hora del ticket de entrada
     * @param salida  fecha y hora del ticket de salida
     * @return coste en euros, con dos decimales
     * @throws FechaNulaException                si alguna fecha es {@code null}
     * @throws SalidaAnteriorAEntradaException si la salida es anterior a la entrada
     */
    public BigDecimal calcularCoste(LocalDateTime entrada, LocalDateTime salida) throws EstanciaInvalidaException {
        return tarifa.calcularCoste(new Estancia(entrada, salida));
    }

    /** @return explicación de la tarifa que se aplica */
    public String descripcionTarifa() {
        return tarifa.descripcion();
    }
}
