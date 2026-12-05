package org.example.bioquest;

import javafx.application.Application;

/**
 * Punto de entrada sin herencia directa de Application para compatibilidad con IDEs y JARs.
 */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(BioQuestApp.class, args);
    }
}
