package es.uclm.esi.iso2.aparcamiento.dominio;

import java.math.BigDecimal;

/**
 * Regla de precios del aparcamiento. Cambiar la tarifa es añadir otra implementación,
 * sin tocar la calculadora ni la interfaz de usuario (principio abierto/cerrado).
 */
public interface Tarifa {

    /**
     * @param estancia estancia ya validada
     * @return coste en euros, con dos decimales
     */
    BigDecimal calcularCoste(Estancia estancia);

    /** @return explicación de la tarifa para mostrarla al usuario */
    String descripcion();
}
