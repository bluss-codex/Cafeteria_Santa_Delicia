package com.santadelicia.controller;

import com.santadelicia.dao.ClienteDAO;
import com.santadelicia.dao.ReservaDAO;
import com.santadelicia.exception.PersistenciaException;
import com.santadelicia.exception.ValidacionException;
import com.santadelicia.model.Cliente;
import com.santadelicia.model.Estado;
import com.santadelicia.model.EventoPrivado;
import com.santadelicia.model.Reserva;
import com.santadelicia.model.ReservaMesa;
import com.santadelicia.model.TallerPintura;
import com.santadelicia.model.TipoReserva;
import com.santadelicia.util.Validador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private Label lblError;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<TipoReserva> cmbTipo;
    @FXML private TextField txtDescripcion;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtPersonas;
    @FXML private ComboBox<Estado> cmbEstado;
    @FXML private TextField txtMesa;
    @FXML private ComboBox<ReservaMesa.Zona> cmbZona;
    @FXML private TextField txtHoras;
    @FXML private ComboBox<EventoPrivado.TipoEvento> cmbTipoEvento;
    @FXML private ComboBox<TallerPintura.Nivel> cmbNivel;
    @FXML private TextField txtSesiones;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    private ReservaDAO reservaDAO;
    private ClienteDAO clienteDAO;
    private Reserva reservaOriginal;
    private boolean guardado;

    private List<Node> camposMesa;
    private List<Node> camposEvento;
    private List<Node> camposTaller;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoReserva.values()));
        cmbEstado.setItems(FXCollections.observableArrayList(Estado.values()));
        cmbZona.setItems(FXCollections.observableArrayList(ReservaMesa.Zona.values()));
        cmbTipoEvento.setItems(FXCollections.observableArrayList(EventoPrivado.TipoEvento.values()));
        cmbNivel.setItems(FXCollections.observableArrayList(TallerPintura.Nivel.values()));

        dpFecha.setConverter(new StringConverter<>() {
            private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            @Override
            public String toString(LocalDate fecha) {
                return fecha == null ? "" : formato.format(fecha);
            }

            @Override
            public LocalDate fromString(String texto) {
                try {
                    return texto == null || texto.isBlank() ? null : LocalDate.parse(texto.trim(), formato);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
        dpFecha.setPromptText("dd/mm/aaaa");

        camposMesa = List.of(txtMesa, cmbZona);
        camposEvento = List.of(txtHoras, cmbTipoEvento);
        camposTaller = List.of(cmbNivel, txtSesiones);

        cmbTipo.valueProperty().addListener((obs, anterior, tipo) -> habilitarCamposPropios(tipo));
        habilitarCamposPropios(null);

        chkClienteNuevo.selectedProperty().addListener((obs, anterior, nuevo) -> modoClienteNuevo(nuevo));
        modoClienteNuevo(false);
    }
    public void configurar(ReservaDAO reservaDAO, ClienteDAO clienteDAO, Reserva reserva) {
        this.reservaDAO = reservaDAO;
        this.clienteDAO = clienteDAO;
        this.reservaOriginal = reserva;

        try {
            cmbCliente.setItems(FXCollections.observableArrayList(clienteDAO.listar()));
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }

        if (reserva == null) {
            lblTitulo.setText("Nueva reserva");
            cmbEstado.setValue(Estado.PENDIENTE);
            cmbEstado.setDisable(true);
        } else {
            lblTitulo.setText("Editar reserva " + reserva.getCodigo());
            cargarDatos(reserva);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void cargarDatos(Reserva r) {
        txtCodigo.setText(r.getCodigo());
        txtCodigo.setDisable(true);
        cmbTipo.setValue(r.getTipo());
        cmbTipo.setDisable(true);
        txtDescripcion.setText(r.getDescripcion());
        dpFecha.setValue(r.getFecha());
        txtPersonas.setText(String.valueOf(r.getPersonas()));
        cmbEstado.setValue(r.getEstado());
        cmbCliente.getItems().stream().filter(c -> c.equals(r.getCliente())).findFirst().ifPresent(cmbCliente::setValue);
        chkClienteNuevo.setDisable(true);

        if (r instanceof ReservaMesa m) {
            txtMesa.setText(String.valueOf(m.getNumeroMesa()));
            cmbZona.setValue(m.getZona());
        } else if (r instanceof EventoPrivado e) {
            txtHoras.setText(String.valueOf(e.getDuracionHoras()));
            cmbTipoEvento.setValue(e.getTipoEvento());
        } else if (r instanceof TallerPintura t) {
            cmbNivel.setValue(t.getNivel());
            txtSesiones.setText(String.valueOf(t.getSesiones()));
        }
    }

    private void habilitarCamposPropios(TipoReserva tipo) {
        camposMesa.forEach(n -> n.setDisable(tipo != TipoReserva.MESA));
        camposEvento.forEach(n -> n.setDisable(tipo != TipoReserva.EVENTO));
        camposTaller.forEach(n -> n.setDisable(tipo != TipoReserva.TALLER));
    }

    private void modoClienteNuevo(boolean nuevo) {
        cmbCliente.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombre.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
    }

    @FXML
    private void guardar() {
        lblError.setText("");
        try {
            Reserva reserva = construirReserva();
            boolean clienteNuevo = chkClienteNuevo.isSelected();

            if (reservaOriginal == null) {
                Validador.fechaDeCreacion(reserva.getFecha());
                if (reservaDAO.existe(reserva.getCodigo())) {
                    throw new ValidacionException("El código " + reserva.getCodigo()
                            + " ya está registrado; ingrese un código distinto.");
                }
                if (clienteNuevo) {
                    if (clienteDAO.buscarPorRut(reserva.getCliente().getRut()).isPresent()) {
                        throw new ValidacionException("Ya existe un cliente con el RUT " + reserva.getCliente().getRut()
                                + "; selecciónelo de la lista de clientes registrados.");
                    }
                    clienteDAO.insertar(reserva.getCliente());
                }
                reservaDAO.insertar(reserva);
            } else {
                reservaDAO.actualizar(reserva);
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException e) {
            lblError.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        lblTitulo.getScene().getWindow().hide();
    }

    private Reserva construirReserva() throws ValidacionException {
        TipoReserva tipo = Validador.seleccion(cmbTipo.getValue(), "el tipo de reserva");
        String codigo = reservaOriginal == null ? txtCodigo.getText() : reservaOriginal.getCodigo();
        String descripcion = txtDescripcion.getText();
        LocalDate fecha = dpFecha.getValue();
        int personas = Validador.entero(txtPersonas.getText(), "Cantidad de personas",
                Reserva.PERSONAS_MIN, Reserva.PERSONAS_MAX);
        Estado estado = Validador.seleccion(cmbEstado.getValue(), "un estado");
        Cliente cliente = leerCliente();

        return switch (tipo) {
            case MESA -> new ReservaMesa(codigo, descripcion, fecha, personas, estado, cliente,
                    Validador.entero(txtMesa.getText(), "Número de mesa", ReservaMesa.MESA_MIN, ReservaMesa.MESA_MAX),
                    Validador.seleccion(cmbZona.getValue(), "una zona"));
            case EVENTO -> new EventoPrivado(codigo, descripcion, fecha, personas, estado, cliente,
                    Validador.entero(txtHoras.getText(), "Duración en horas", EventoPrivado.HORAS_MIN, EventoPrivado.HORAS_MAX),
                    Validador.seleccion(cmbTipoEvento.getValue(), "un tipo de evento"));
            case TALLER -> new TallerPintura(codigo, descripcion, fecha, personas, estado, cliente,
                    Validador.seleccion(cmbNivel.getValue(), "un nivel"),
                    Validador.entero(txtSesiones.getText(), "Cantidad de sesiones",
                            TallerPintura.SESIONES_MIN, TallerPintura.SESIONES_MAX));
        };
    }

    private Cliente leerCliente() throws ValidacionException {
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        }
        return Validador.seleccion(cmbCliente.getValue(), "un cliente de la lista o marque \"Registrar un cliente nuevo\"");
    }
}
