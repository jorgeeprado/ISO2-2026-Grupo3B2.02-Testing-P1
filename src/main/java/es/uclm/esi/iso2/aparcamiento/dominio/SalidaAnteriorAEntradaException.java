package es.uclm.esi.iso2.aparcamiento.dominio;

/** La fecha y hora de salida es anterior a la de entrada. */
public final class SalidaAnteriorAEntradaException extends EstanciaInvalidaException {

    private static final long serialVersionUID = 1L;

    public SalidaAnteriorAEntradaException() {
        super("La salida no puede ser anterior a la entrada.");
    }
}
