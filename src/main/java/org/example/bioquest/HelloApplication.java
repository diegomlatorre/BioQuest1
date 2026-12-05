package org.example.bioquest;

import javafx.stage.Stage;

import java.io.IOException;

/**
 * Alias de compatibilidad que redirige a {@link BioQuestApp}.
 */
public class HelloApplication extends BioQuestApp {
    @Override
    public void start(Stage stage) throws IOException {
        super.start(stage);
    }
}
