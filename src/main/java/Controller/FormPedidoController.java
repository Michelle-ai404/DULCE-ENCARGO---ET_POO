package Controller;

import cl.duoc.dulceencargo.dao.PersistenciaException;
import cl.duoc.dulceencargo.repository.DulceEncargoRepository;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import model.*;

import java.time.format.DateTimeFormatter;

public class FormPedidoController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCodigo;
    @FXML private DatePicker dpFechaEntrega;
    @FXML private ComboBox<String> cmbTipoProducto;

    @FXML private GridPane panelTorta;
    @FXML private TextField txtPorciones;
    @FXML private ComboBox<String> cmbSaborTorta;

    @FXML private GridPane panelCupcakes;
    @FXML private TextField txtCajas;
    @FXML private ComboBox<String> cmbCobertura;

    @FXML private GridPane panelGalletas;
    @FXML private TextField txtUnidades;
    @FXML private ComboBox<String> cmbTematica;

    @FXML private GridPane panelDedicatoria;
    @FXML private TextField txtDedicatoria;

    private ObservableList<Pedido> listaPedidos;
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DulceEncargoRepository repositorio = new DulceEncargoRepository();

    public void setListaPedidos(ObservableList<Pedido> listaPedidos) {
        this.listaPedidos = listaPedidos;
    }

    @FXML
    public void initialize() {
        cmbTipoProducto.getItems().addAll("Torta", "Cupcakes", "Galletas");
        cmbTipoProducto.setValue("Torta");

        cmbSaborTorta.getItems().addAll("Chocolate", "Vainilla", "Frambuesa", "Lúcuma");
        cmbSaborTorta.setValue("Chocolate");

        cmbCobertura.getItems().addAll("Crema", "Fondant", "Chocolate");
        cmbCobertura.setValue("Crema");

        cmbTematica.getItems().addAll("Cumpleaños", "Navidad", "Corporativa");
        cmbTematica.setValue("Cumpleaños");

        cmbTipoProducto.valueProperty().addListener((obs, anterior, nuevoTipo) -> actualizarCamposVisibles(nuevoTipo));

        // El código lo genera el sistema (PED-0001, PED-0002...) y no se puede editar.
        txtCodigo.setEditable(false);
        try {
            txtCodigo.setText(repositorio.siguienteCodigo());
        } catch (PersistenciaException e) {
            mostrarErrorBD(e.getMessage());
        }
    }

    private void actualizarCamposVisibles(String tipo) {
        boolean esTorta = "Torta".equals(tipo);
        boolean esCupcakes = "Cupcakes".equals(tipo);
        boolean esGalletas = "Galletas".equals(tipo);

        panelTorta.setVisible(esTorta);
        panelTorta.setManaged(esTorta);

        panelCupcakes.setVisible(esCupcakes);
        panelCupcakes.setManaged(esCupcakes);

        panelGalletas.setVisible(esGalletas);
        panelGalletas.setManaged(esGalletas);

        boolean tieneDedicatoria = esTorta || esGalletas;
        panelDedicatoria.setVisible(tieneDedicatoria);
        panelDedicatoria.setManaged(tieneDedicatoria);
    }

    @FXML
    private void guardarPedido() {
        try {
            if (dpFechaEntrega.getValue() == null) {
                throw new IllegalArgumentException("Debes seleccionar una fecha de entrega.");
            }

            Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            String codigo = txtCodigo.getText();
            String fechaStr = dpFechaEntrega.getValue().format(formatoFecha);
            String tipo = cmbTipoProducto.getValue();

            Pedido nuevoPedido;
            switch (tipo) {
                case "Torta" -> {
                    int porciones = leerEntero(txtPorciones.getText(), "Las porciones deben ser un número entero.");
                    nuevoPedido = new Torta(codigo, fechaStr, cliente, porciones, cmbSaborTorta.getValue(), txtDedicatoria.getText());
                }
                case "Cupcakes" -> {
                    int docenas = leerEntero(txtCajas.getText(), "Las docenas deben ser un número entero.");
                    nuevoPedido = new Cupcakes(codigo, fechaStr, cliente, docenas, cmbCobertura.getValue());
                }
                case "Galletas" -> {
                    int unidades = leerEntero(txtUnidades.getText(), "La cantidad de galletas debe ser un número entero.");
                    nuevoPedido = new Galletas(codigo, fechaStr, cliente, unidades, cmbTematica.getValue(), txtDedicatoria.getText());
                }
                default -> throw new IllegalArgumentException("Tipo de producto no válido.");
            }

            if (listaPedidos != null) {
                boolean codigoExiste = listaPedidos.stream()
                        .anyMatch(p -> p.getCodigo().equalsIgnoreCase(nuevoPedido.getCodigo()));
                if (codigoExiste) {
                    throw new IllegalArgumentException("Ya existe un pedido con el código " + nuevoPedido.getCodigo() + ".");
                }
            }


            repositorio.guardarPedido(nuevoPedido);
            if (listaPedidos != null) {
                listaPedidos.add(nuevoPedido);
            }
            cerrarVentana();

        } catch (IllegalArgumentException e) {
            mostrarError("Datos inválidos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarErrorBD(e.getMessage());
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    @FXML
    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText("Revisa los datos ingresados");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarErrorBD(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error de base de datos");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}