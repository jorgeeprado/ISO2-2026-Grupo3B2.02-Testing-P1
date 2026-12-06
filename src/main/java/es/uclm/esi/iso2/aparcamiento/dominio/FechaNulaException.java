package es.uclm.esi.iso2.aparcamiento.dominio;

/** Falta la fecha y hora de entrada o la de salida. */
public final class FechaNulaException extends EstanciaInvalidaException {

    private static final long serialVersionUID = 1L;

    private final String ticket;

    /**
     * @param ticket {@code "entrada"} o {@code "salida"}
     */
    public FechaNulaException(String ticket) {
        super("Falta la fecha y hora de " + ticket + ".");
        this.ticket = ticket;
    }

    /** @return {@code "entrada"} o {@code "salida"}, según el ticket que falta */
    public String getTicket() {
        return ticket;
    }
}
