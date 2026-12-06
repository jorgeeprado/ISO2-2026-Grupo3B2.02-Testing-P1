package es.uclm.esi.iso2.aparcamiento.dominio;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Estancia de un vehículo en el aparcamiento: la fecha y hora del ticket de entrada
 * y la del ticket de salida.
 *
 * <p>Es inmutable y se valida al construirla, así que nunca existe una estancia inválida
 * (decisión D5 del README).</p>
 */
public final class Estancia {

    private final LocalDateTime entrada;
    private final LocalDateTime salida;

    /**
     * Crea una estancia.
     *
     * @param entrada fecha y hora del ticket de entrada
     * @param salida  fecha y hora del ticket de salida
     * @throws FechaNulaException                si alguna de las dos es {@code null}
     * @throws SalidaAnteriorAEntradaException si la salida es anterior a la entrada
     */
    public Estancia(LocalDateTime entrada, LocalDateTime salida) throws EstanciaInvalidaException {
        if (entrada == null) {
            throw new FechaNulaException("entrada");
        }
        if (salida == null) {
            throw new FechaNulaException("salida");
        }
        if (salida.isBefore(entrada)) {
            throw new SalidaAnteriorAEntradaException();
        }
        this.entrada = entrada;
        this.salida = salida;
    }

    public LocalDateTime getEntrada() {
        return entrada;
    }

    public LocalDateTime getSalida() {
        return salida;
    }

    /**
     * Minutos que se cobran: cada minuto empezado cuenta como un minuto entero
     * («minuto o fracción», decisión D1). Por ejemplo, 30 minutos y 1 segundo son 31 minutos.
     *
     * @return minutos facturables, 0 o más
     */
    public long minutosFacturables() {
        Duration duracion = Duration.between(entrada, salida);
        long minutosCompletos = duracion.toMinutes();
        boolean hayFraccionDeMinuto = duracion.minusMinutes(minutosCompletos).compareTo(Duration.ZERO) > 0;
        return hayFraccionDeMinuto ? minutosCompletos + 1 : minutosCompletos;
    }
}
