package es.uclm.esi.iso2.aparcamiento.ui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Convierte entre el texto que escribe el usuario y {@link LocalDateTime}.
 *
 * <p>El formato es estricto (decisión D7): rechaza fechas imposibles como 31/02/2026 o 24:00.</p>
 */
public class ConversorFechaHora {

    /** Formato que se pide al usuario. */
    public static final String PATRON = "dd/MM/aaaa HH:mm";

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    /**
     * @param texto fecha y hora con el formato {@link #PATRON}
     * @return la fecha y hora
     * @throws FormatoFechaInvalidoException si el texto no tiene ese formato o la fecha no existe
     */
    public LocalDateTime convertir(String texto) throws FormatoFechaInvalidoException {
        if (texto == null) {
            throw new FormatoFechaInvalidoException("", PATRON);
        }
        try {
            return LocalDateTime.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException e) {
            throw new FormatoFechaInvalidoException(texto, PATRON);
        }
    }
}
