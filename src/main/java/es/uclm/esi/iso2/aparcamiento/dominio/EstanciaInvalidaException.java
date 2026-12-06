package es.uclm.esi.iso2.aparcamiento.dominio;

/**
 * Los datos de una estancia no son válidos. Es una excepción comprobada: quien calcula
 * un coste está obligado a decidir qué hacer si los tickets no son correctos.
 */
public abstract class EstanciaInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    protected EstanciaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
