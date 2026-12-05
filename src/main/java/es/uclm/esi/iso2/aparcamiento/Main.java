package es.uclm.esi.iso2.aparcamiento;

import es.uclm.esi.iso2.aparcamiento.dominio.CalculadoraAparcamiento;
import es.uclm.esi.iso2.aparcamiento.dominio.TarifaEstandar;
import es.uclm.esi.iso2.aparcamiento.ui.AplicacionAparcamiento;
import es.uclm.esi.iso2.aparcamiento.ui.Consola;
import es.uclm.esi.iso2.aparcamiento.ui.ConversorFechaHora;

/** Arranque: crea las piezas y las conecta. Es la única clase que conoce todas las implementaciones. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        CalculadoraAparcamiento calculadora = new CalculadoraAparcamiento(new TarifaEstandar());
        Consola consola = new Consola(System.in, System.out);
        new AplicacionAparcamiento(consola, calculadora, new ConversorFechaHora()).ejecutar();
    }
}
