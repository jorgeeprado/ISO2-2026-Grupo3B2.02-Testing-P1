package es.uclm.esi.iso2.aparcamiento.ui;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;

import es.uclm.esi.iso2.aparcamiento.dominio.CalculadoraAparcamiento;
import es.uclm.esi.iso2.aparcamiento.dominio.EstanciaInvalidaException;

/**
 * Diálogo con el usuario: pide los tickets, muestra el coste y pregunta si quiere calcular otro.
 * Solo coordina; el cálculo lo hace {@link CalculadoraAparcamiento}.
 */
public class AplicacionAparcamiento {

    private static final Locale ESPANOL = Locale.forLanguageTag("es-ES");

    private final Consola consola;
    private final CalculadoraAparcamiento calculadora;
    private final ConversorFechaHora conversor;

    public AplicacionAparcamiento(Consola consola, CalculadoraAparcamiento calculadora, ConversorFechaHora conversor) {
        this.consola = Objects.requireNonNull(consola, "consola");
        this.calculadora = Objects.requireNonNull(calculadora, "calculadora");
        this.conversor = Objects.requireNonNull(conversor, "conversor");
    }

    /**
     * Ejecuta el programa hasta que el usuario no quiere calcular más o se acaba la entrada.
     * Los mensajes van sin tildes para que se lean bien en cualquier consola de Windows (decisión D9).
     */
    public void ejecutar() {
        consola.escribir("=== Aparcamiento - Calculo del coste de una estancia ===");
        consola.escribir(calculadora.descripcionTarifa());
        try {
            do {
                calcularUnaEstancia();
            } while (quiereCalcularOtra());
        } catch (EntradaFinalizadaException e) {
            consola.escribir("");
        }
        consola.escribir("Hasta pronto!");
    }

    private void calcularUnaEstancia() {
        LocalDateTime entrada = pedirFechaHora("Ticket de ENTRADA");
        LocalDateTime salida = pedirFechaHora("Ticket de SALIDA ");
        try {
            BigDecimal coste = calculadora.calcularCoste(entrada, salida);
            consola.escribir("Coste de la estancia: " + enEuros(coste));
        } catch (EstanciaInvalidaException e) {
            consola.escribir("No se puede calcular el coste: " + e.getMessage());
        }
    }

    /** Pide una fecha y hora hasta que el usuario escribe una válida. */
    private LocalDateTime pedirFechaHora(String etiqueta) {
        while (true) {
            String texto = consola.leerLinea(etiqueta + " (" + ConversorFechaHora.PATRON + "): ");
            try {
                return conversor.convertir(texto);
            } catch (FormatoFechaInvalidoException e) {
                consola.escribir(e.getMessage());
            }
        }
    }

    private boolean quiereCalcularOtra() {
        String respuesta = consola.leerLinea("Calcular otra estancia? (s/n): ");
        return respuesta.equalsIgnoreCase("s") || respuesta.equalsIgnoreCase("si") || respuesta.equalsIgnoreCase("sí");
    }

    /**
     * @param importe importe con dos decimales
     * @return el importe con coma decimal, por ejemplo {@code 12,50 EUR}
     */
    static String enEuros(BigDecimal importe) {
        return String.format(ESPANOL, "%.2f EUR", importe);
    }
}
