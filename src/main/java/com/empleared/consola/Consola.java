package com.empleared.consola;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Utilidades de entrada y salida para el menú de consola.
 *
 * Se usa UTF-8 para que los nombres con tildes se muestren correctamente en
 * la consola y en los archivos de evidencia.
 */
public class Consola {

    private final Scanner scanner;
    private final PrintStream out;

    public Consola(InputStream entrada) {
        this(entrada, System.out);
    }

    public Consola(InputStream entrada, PrintStream salida) {
        this.scanner = new Scanner(entrada, StandardCharsets.UTF_8);
        this.out = salida;
    }

    public void linea() {
        out.println();
    }

    public void linea(String texto) {
        out.println(texto);
    }

    public void texto(String texto) {
        out.print(texto);
        out.flush();
    }

    public void titulo(String texto) {
        linea();
        linea("=== " + texto + " ===");
    }

    public void separador() {
        linea("------------------------------------------------------------------------");
    }

    public void exito(String texto) {
        linea("[OK] " + texto);
    }

    public void error(String texto) {
        linea("[ERROR] " + texto);
    }

    public void aviso(String texto) {
        linea("[AVISO] " + texto);
    }

    /**
     * Lee una línea. Devuelve null si la entrada se terminó (por ejemplo, al
     * ejecutar con un archivo de comandos).
     */
    public String leerLinea(String mensaje) {
        out.print(mensaje);
        out.flush();
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    public String leerObligatorio(String mensaje) {
        while (true) {
            String valor = leerLinea(mensaje);
            if (valor == null) {
                return null;
            }
            if (!valor.isBlank()) {
                return valor;
            }
            error("El valor no puede estar vacío.");
        }
    }

    public int leerEntero(String mensaje) {
        while (true) {
            String valor = leerLinea(mensaje);
            if (valor == null) {
                return -1;
            }
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException ex) {
                error("Ingrese un número entero válido.");
            }
        }
    }

    public int leerEnteroEnRango(String mensaje, int minimo, int maximo) {
        while (true) {
            int valor = leerEntero(mensaje);
            if (valor == -1 && !scanner.hasNextLine()) {
                return -1;
            }
            if (valor >= minimo && valor <= maximo) {
                return valor;
            }
            error("Ingrese un valor entre " + minimo + " y " + maximo + ".");
        }
    }

    public double leerDecimal(String mensaje) {
        while (true) {
            String valor = leerLinea(mensaje);
            if (valor == null) {
                return -1;
            }
            try {
                return Double.parseDouble(valor.replace(',', '.'));
            } catch (NumberFormatException ex) {
                error("Ingrese un número válido (por ejemplo 8500000).");
            }
        }
    }

    public boolean confirmar(String mensaje) {
        String valor = leerLinea(mensaje + " (s/N): ");
        if (valor == null) {
            return false;
        }
        return valor.equalsIgnoreCase("s")
                || valor.equalsIgnoreCase("si")
                || valor.equalsIgnoreCase("sí");
    }

    public void pausa() {
        String valor = leerLinea("Presione Enter para continuar...");
        if (valor == null) {
            out.println();
        }
    }
}
