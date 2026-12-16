package com.santadelicia;

import com.santadelicia.util.Alertas;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage escenario) throws IOException {
        FXMLLoader cargador = new FXMLLoader(App.class.getResource("/com/santadelicia/view/principal.fxml"));
        Parent raiz = cargador.load();
        Scene escena = new Scene(raiz, 1200, 660);
        escena.getStylesheets().add(App.class.getResource(Alertas.HOJA_ESTILOS).toExternalForm());
        escenario.setTitle("Cafetería Santa Delicia - Reservas");
        escenario.setScene(escena);
        escenario.setMinWidth(900);
        escenario.setMinHeight(480);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
