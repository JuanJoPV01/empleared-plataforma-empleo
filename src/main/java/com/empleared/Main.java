package com.empleared;

import com.empleared.consola.Consola;
import com.empleared.consola.MenuConsola;
import com.empleared.reporte.GeneradorReporte;
import com.empleared.servicio.DatosDemo;
import com.empleared.servicio.SistemaEmpleo;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * Punto de entrada de EmpleaRed.
 *
 * Uso:
 *   java -cp out com.empleared.Main
 *   java -cp out com.empleared.Main --sin-pausas
 *   java -cp out com.empleared.Main --exportar
 */
public class Main {

    public static void main(String[] args) {
        PrintStream salida = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream errores = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        System.setOut(salida);
        System.setErr(errores);

        boolean pausas = true;
        boolean exportar = false;
        for (String argumento : args) {
            switch (argumento) {
                case "--sin-pausas" -> pausas = false;
                case "--exportar" -> exportar = true;
                case "--ayuda", "-h", "--help" -> {
                    mostrarAyuda(salida);
                    return;
                }
                default -> {
                    errores.println("Argumento no reconocido: " + argumento);
                    mostrarAyuda(errores);
                    return;
                }
            }
        }

        SistemaEmpleo sistema = DatosDemo.crearSistemaCompleto();

        if (exportar) {
            GeneradorReporte generador = new GeneradorReporte(sistema);
            generador.exportar(Path.of("docs"));
            salida.println("Diagramas y datos del informe exportados en docs/.");
            return;
        }

        MenuConsola menu = new MenuConsola(sistema, new Consola(System.in), pausas);
        menu.ejecutar();
    }

    private static void mostrarAyuda(PrintStream salida) {
        salida.println("EmpleaRed - Plataforma de Empleo");
        salida.println("Uso: java -cp out com.empleared.Main [opciones]");
        salida.println("  --sin-pausas   ejecuta el menú sin pausas (útil para pruebas)");
        salida.println("  --exportar     genera los diagramas SVG y datos del informe");
        salida.println("  --ayuda        muestra esta ayuda");
    }
}
