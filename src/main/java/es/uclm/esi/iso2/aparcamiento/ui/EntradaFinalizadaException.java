package es.uclm.esi.iso2.aparcamiento.ui;

/** El usuario ha cerrado la entrada (fin de fichero): el programa debe terminar. */
public class EntradaFinalizadaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EntradaFinalizadaException() {
        super("No hay más datos de entrada.");
    }
}
