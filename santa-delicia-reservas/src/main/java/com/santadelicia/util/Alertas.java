package com.santadelicia.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/** Cuadros de diálogo con el estilo de la aplicación. */
public final class Alertas {

    public static final String HOJA_ESTILOS = "/com/santadelicia/view/estilos.css";

    private Alertas() {
    }

    public static void error(String mensaje) {
        mostrar(Alert.AlertType.ERROR, "Error", mensaje).showAndWait();
    }

    public static void aviso(String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, "Aviso", mensaje).showAndWait();
    }

    public static boolean confirmar(String mensaje) {
        Alert alerta = mostrar(Alert.AlertType.CONFIRMATION, "Confirmar", mensaje);
        alerta.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        return alerta.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    private static Alert mostrar(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.getDialogPane().getStylesheets().add(Alertas.class.getResource(HOJA_ESTILOS).toExternalForm());
        return alerta;
    }
}
