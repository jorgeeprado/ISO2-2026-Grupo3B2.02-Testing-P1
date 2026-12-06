package es.uclm.esi.iso2.aparcamiento.ui;

/** El texto que ha escrito el usuario no es una fecha y hora válida. */
public class FormatoFechaInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param texto  lo que escribió el usuario
     * @param patron formato que se esperaba
     */
    public FormatoFechaInvalidoException(String texto, String patron) {
        super("\"" + texto + "\" no es una fecha y hora valida. Usa el formato " + patron
                + ", por ejemplo 05/12/2026 09:30.");
    }
}
