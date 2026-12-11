package es.uclm.esi.iso2.aparcamiento.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Tarifa del enunciado: los primeros 30 minutos son gratis; después, 0,05 € por minuto,
 * con un tope de 20 € por día.
 *
 * <p>Cómo se aplica (decisiones D1–D3 del README):</p>
 * <ul>
 *   <li>Se cobra cada minuto empezado (ver {@link Estancia#minutosFacturables()}).</li>
 *   <li>La estancia se divide en días de 24 horas contados desde la hora de entrada.</li>
 *   <li>Los 30 minutos gratis se descuentan una sola vez, en el primer día.</li>
 *   <li>Ningún día cuesta más de 20 €.</li>
 * </ul>
 */
public final class TarifaEstandar implements Tarifa {

    /** Minutos gratuitos al principio de la estancia. */
    public static final long MINUTOS_GRATIS = 30;
    /** Precio de cada minuto cobrable, en euros. */
    public static final BigDecimal PRECIO_POR_MINUTO = new BigDecimal("0.05");
    /** Máximo que se cobra por cada día de 24 horas, en euros. */
    public static final BigDecimal TOPE_DIARIO = new BigDecimal("20.00");
    /** Minutos que tiene un día. */
    public static final long MINUTOS_POR_DIA = 24 * 60;

    @Override
    public BigDecimal calcularCoste(Estancia estancia) {
        long minutos = estancia.minutosFacturables();
        long diasCompletos = minutos / MINUTOS_POR_DIA;
        long minutosDelUltimoDia = minutos % MINUTOS_POR_DIA;

        // Un día completo siempre llega al tope (con o sin minutos gratis), así que no hace falta recorrerlos uno a uno
        BigDecimal total = TOPE_DIARIO.multiply(BigDecimal.valueOf(diasCompletos));
        if (minutosDelUltimoDia > 0) {
            total = total.add(costeDeUnDia(minutosDelUltimoDia, diasCompletos == 0));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Coste de un día (o de la parte final de la estancia que no llega a un día completo).
     *
     * @param minutosDelDia minutos de ese día, entre 1 y {@link #MINUTOS_POR_DIA}
     * @param esPrimerDia   si es el primer día, se descuentan los minutos gratis
     * @return coste del día, como mucho {@link #TOPE_DIARIO}
     */
    private BigDecimal costeDeUnDia(long minutosDelDia, boolean esPrimerDia) {
        long minutosCobrables = esPrimerDia ? Math.max(0, minutosDelDia - MINUTOS_GRATIS) : minutosDelDia;
        BigDecimal coste = PRECIO_POR_MINUTO.multiply(BigDecimal.valueOf(minutosCobrables));
        return coste.min(TOPE_DIARIO);
    }

    @Override
    public String descripcion() {
        return "Los primeros " + MINUTOS_GRATIS + " minutos son gratis; despues, "
                + PRECIO_POR_MINUTO.toPlainString().replace('.', ',') + " EUR por minuto (minuto o fraccion), "
                + "con un maximo de " + TOPE_DIARIO.toPlainString().replace('.', ',') + " EUR por cada dia de 24 horas.";
    }
}
