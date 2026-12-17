package Controller;

import cl.duoc.dulceencargo.dao.PersistenciaException;
import cl.duoc.dulceencargo.repository.DulceEncargoRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Pedido;

public class MainController {

    private final DulceEncargoRepository repositorio = new DulceEncargoRepository();

    @FXML private TextField txtBuscar;
    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colFecha;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, Integer> colTotal;

    private final ObservableList<Pedido> listaPedidos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCliente().getNombreCompleto() + " (" + data.getValue().getCliente().getRut() + ")"));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getClass().getSimpleName()));
        colFecha.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFechaEntregaFormateada()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colTotal.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().calcularPrecio()).asObject());

        cargarPedidos();
        configurarBusquedaEnTiempoReal();
    }

    private void cargarPedidos() {
        try {
            listaPedidos.setAll(repositorio.listarPedidos());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }


    private void configurarBusquedaEnTiempoReal() {
        FilteredList<Pedido> pedidosFiltrados = new FilteredList<>(listaPedidos, p -> true);

        txtBuscar.textProperty().addListener((observable, valorAnterior, textoNuevo) -> {
            pedidosFiltrados.setPredicate(pedido -> {
                if (textoNuevo == null || textoNuevo.isBlank()) {
                    return true;
                }
                String filtro = textoNuevo.toLowerCase().trim();
                boolean coincideCodigo = pedido.getCodigo().toLowerCase().contains(filtro);
                boolean coincideNombre = pedido.getCliente().getNombreCompleto().toLowerCase().contains(filtro);
                boolean coincideRut = pedido.getCliente().getRut().toLowerCase().contains(filtro);
                boolean coincideEstado = pedido.getEstado().toLowerCase().contains(filtro);

                return coincideCodigo || coincideNombre || coincideRut || coincideEstado;
            });
        });

        SortedList<Pedido> pedidosOrdenados = new SortedList<>(pedidosFiltrados);
        pedidosOrdenados.comparatorProperty().bind(tablaPedidos.comparatorProperty());
        tablaPedidos.setItems(pedidosOrdenados);
    }
    @FXML
    private void abrirFormularioEditar() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un pedido de la tabla primero.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/form-pedido.fxml"));
            Scene scene = new Scene(loader.load());

            FormPedidoController controlador = loader.getController();
            controlador.setPedidoParaEditar(seleccionado);

            Stage modal = new Stage();
            modal.setTitle("Editar Pedido - Dulce Encargo");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaPedidos.getScene().getWindow());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            cargarPedidos();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir formulario", "No se pudo cargar la ventana: " + e.getMessage());
        }
    }

    @FXML
    private void abrirFormularioNuevo() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/form-pedido.fxml"));
            Scene scene = new Scene(loader.load());

            Stage modal = new Stage();
            modal.setTitle("Nuevo Pedido - Dulce Encargo");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaPedidos.getScene().getWindow());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            cargarPedidos();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir formulario", "No se pudo cargar la ventana: " + e.getMessage());
        }
    }

    @FXML
    private void abrirFormularioEditar() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un pedido de la tabla primero.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/form-pedido.fxml"));
            Scene scene = new Scene(loader.load());

            FormPedidoController controlador = loader.getController();
            controlador.setPedidoParaEditar(seleccionado);

            Stage modal = new Stage();
            modal.setTitle("Editar Pedido - Dulce Encargo");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaPedidos.getScene().getWindow());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            cargarPedidos();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir formulario", "No se pudo cargar la ventana: " + e.getMessage());
        }
    }

    @FXML
    private void avanzarEstadoPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un pedido de la tabla primero.");
            return;
        }
        try {
            seleccionado.avanzarEstado();
            repositorio.actualizarPedido(seleccionado);
            tablaPedidos.refresh();
        } catch (IllegalStateException e) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado final", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
            cargarPedidos();
        }
    }

    @FXML
    private void eliminarPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un pedido para eliminar.");
            return;
        }
        try {
            repositorio.eliminarPedido(seleccionado.getCodigo());
            cargarPedidos();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}