package com.santadelicia.controller;

import com.santadelicia.dao.ClienteDAO;
import com.santadelicia.dao.ClienteDAOJdbc;
import com.santadelicia.dao.ReservaDAO;
import com.santadelicia.dao.ReservaDAOJdbc;
import com.santadelicia.exception.PersistenciaException;
import com.santadelicia.model.Abonable;
import com.santadelicia.model.Reserva;
import com.santadelicia.util.Alertas;
import com.santadelicia.util.Formato;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public class PrincipalController {

    private static final String VISTA_FORMULARIO = "/com/santadelicia/view/formulario.fxml";

    @FXML private TextField txtBusqueda;
    @FXML private TableView<Reserva> tabla;
    @FXML private TableColumn<Reserva, String> colCodigo;
    @FXML private TableColumn<Reserva, String> colTipo;
    @FXML private TableColumn<Reserva, String> colDetalle;
    @FXML private TableColumn<Reserva, String> colFecha;
    @FXML private TableColumn<Reserva, String> colCliente;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private TableColumn<Reserva, Number> colPrecio;
    @FXML private TableColumn<Reserva, String> colAbono;
    @FXML private Label lblResumen;

    private final ReservaDAO reservaDAO = new ReservaDAOJdbc();
    private final ClienteDAO clienteDAO = new ClienteDAOJdbc();

    private final ObservableList<Reserva> reservas = FXCollections.observableArrayList();
    private final FilteredList<Reserva> filtradas = new FilteredList<>(reservas, r -> true);

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarEstilosPorEstado();

        SortedList<Reserva> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenadas);

        // RF3: la búsqueda se aplica mientras el usuario escribe
        txtBusqueda.textProperty().addListener((obs, anterior, texto) -> {
            filtradas.setPredicate(r -> coincide(r, texto));
            actualizarResumen();
        });

        recargar();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getTipo().toString()));
        colDetalle.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getDetalle()));
        colFecha.setCellValueFactory(d -> new ReadOnlyStringWrapper(Formato.fecha(d.getValue().getFecha())));
        colCliente.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getEstado().toString()));

        colPrecio.setCellValueFactory(d -> new ReadOnlyDoubleWrapper(d.getValue().calcularPrecio()));
        colPrecio.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacio) {
                super.updateItem(valor, vacio);
                if (vacio || valor == null) {
                    setText(null);
                    return;
                }
                Reserva reserva = getTableRow() == null ? null : getTableRow().getItem();
                String descuento = (reserva != null && reserva.tieneDescuento()) ? "  (-10 %)" : "";
                setText(Formato.pesos(valor.doubleValue()) + descuento);
            }
        });

        colAbono.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue() instanceof Abonable a ? Formato.pesos(a.calcularAbono()) : "—"));
    }

    private void configurarEstilosPorEstado() {
        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Reserva reserva, boolean vacio) {
                super.updateItem(reserva, vacio);
                getStyleClass().removeAll("fila-pendiente", "fila-confirmada", "fila-realizada");
                if (!vacio && reserva != null) {
                    getStyleClass().add("fila-" + reserva.getEstado().name().toLowerCase(Locale.ROOT));
                }
            }
        });
    }

    private boolean coincide(Reserva reserva, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String q = texto.trim().toLowerCase(Locale.ROOT);
        return reserva.getCodigo().toLowerCase(Locale.ROOT).contains(q)
                || reserva.getCliente().getRut().toLowerCase(Locale.ROOT).contains(q)
                || reserva.getCliente().getNombre().toLowerCase(Locale.ROOT).contains(q)
                || reserva.getCliente().getTelefono().contains(q);
    }

    @FXML
    private void nuevaReserva() {
        if (abrirFormulario(null)) {
            recargar();
        }
    }

    @FXML
    private void editarReserva() {
        Reserva seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.aviso("Seleccione una reserva de la tabla para editarla.");
            return;
        }
        if (abrirFormulario(seleccionada)) {
            recargar();
        }
    }

    @FXML
    private void eliminarReserva() {
        Reserva seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.aviso("Seleccione una reserva de la tabla para eliminarla.");
            return;
        }
        if (!Alertas.confirmar("¿Desea eliminar la reserva " + seleccionada.getCodigo() + " de "
                + seleccionada.getCliente().getNombre() + "?\nEsta acción no se puede deshacer.")) {
            return;
        }
        try {
            reservaDAO.eliminar(seleccionada.getCodigo());
            recargar();
        } catch (PersistenciaException e) {
            Alertas.error(e.getMessage());
        }
    }

    private boolean abrirFormulario(Reserva reserva) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(VISTA_FORMULARIO));
            Parent raiz = cargador.load();
            FormularioController controlador = cargador.getController();
            controlador.configurar(reservaDAO, clienteDAO, reserva);

            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(getClass().getResource(Alertas.HOJA_ESTILOS).toExternalForm());
            Stage ventana = new Stage();
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(reserva == null ? "Nueva reserva" : "Editar reserva " + reserva.getCodigo());
            ventana.setScene(escena);
            ventana.showAndWait();
            return controlador.isGuardado();
        } catch (IOException e) {
            Alertas.error("No se pudo abrir el formulario: " + e.getMessage());
            return false;
        }
    }

    private void recargar() {
        try {
            reservas.setAll(reservaDAO.listar());
        } catch (PersistenciaException e) {
            reservas.clear();
            Alertas.error(e.getMessage());
        }
        actualizarResumen();
    }

    private void actualizarResumen() {
        lblResumen.setText("Mostrando " + filtradas.size() + " de " + reservas.size() + " reservas");
    }
}
