# Dulce Encargo — Gestión de pedidos

Examen transversal de Desarrollo Orientado a Objetos.

Dulce Encargo es una pastelería artesanal que prepara tortas, cupcakes y galletas decoradas por encargo para cumpleaños y eventos. Antes anotaba los pedidos en un cuaderno y por mensajes, lo que provocaba pedidos duplicados, fechas de entrega olvidadas y errores en el precio. Esta aplicación de escritorio permite registrar cada pedido, seguir su etapa de preparación y calcular su precio según el tipo de producto.

## Integrantes

| Integrante | Cuenta de GitHub |
| --- | --- |
| Elisa Barrios | [@ElisaBarrios](https://github.com/ElisaBarrios) |
| Michelle Olivares | [@Michelle-ai404](https://github.com/Michelle-ai404) |

## Tecnologías

- Java 21
- JavaFX 21 (FXML y CSS)
- Maven
- MySQL, con el conector JDBC `mysql-connector-j` 9.7.0
- Git y GitHub para el trabajo colaborativo

## Funcionalidades

- Registrar pedidos de tres tipos: torta, cupcakes y galletas decoradas.
- Listar los pedidos en una tabla con código, cliente, tipo, fecha de entrega, estado y total.
- Buscar pedidos en tiempo real por código, nombre del cliente, RUT o estado.
- Editar un pedido existente.
- Avanzar el estado de un pedido: Recibido, En preparación, Listo y Entregado.
- Eliminar pedidos.
- Registrar al cliente automáticamente la primera vez que hace un pedido.
- Calcular el precio de cada pedido.
- Todos los datos se guardan en una base de datos relacional.

## Reglas del caso

### Productos y precios

| Producto | Datos propios | Precio |
| --- | --- | --- |
| Torta | Porciones (8 a 60) y sabor (Chocolate, Vainilla, Frambuesa o Lúcuma) | $1.500 por porción, más $5.000 si el sabor es Lúcuma |
| Cupcakes | Docenas (1 a 20) y glaseado (Crema, Fondant o Chocolate) | $9.000 por docena, más $2.000 por docena si el glaseado es Fondant |
| Galletas decoradas | Cantidad (12 a 200) y temática (Cumpleaños, Navidad o Corporativa) | $900 por unidad, y $750 por unidad desde 100 unidades |

- **Dedicatoria:** opcional, de máximo 40 caracteres. La comparten las tortas y las galletas mediante la interfaz `Personalizable`.
- **Código del pedido:** `PED-` seguido de 4 dígitos (por ejemplo, `PED-0001`). Es único, lo genera el sistema y no se puede editar.
- **Fecha de entrega:** formato dd/mm/aaaa, no anterior a hoy y como máximo 60 días corridos después.
- **Cliente:** RUT, nombre completo y teléfono de 9 dígitos. Un cliente puede tener varios pedidos.

## Reglas de negocio del caso

- **R2:** cada cliente puede tener como máximo 3 pedidos sin entregar.
- **R3:** como máximo 4 tortas, 4 cupcakes y 6 galletas decoradas sin entregar.


## Arquitectura

La aplicación sigue el patrón **MVC** en la interfaz y el patrón **DAO / Repository** en el acceso a datos. Las capas se comunican en un solo sentido:

```
Vista (FXML)  →  Controller  →  Repository  →  DAO  →  Base de datos
                     ↓
                   Model
```

- El **controlador** solo habla con el **Repository**; no conoce la conexión ni el SQL.
- El **Repository** centraliza las operaciones y valida las reglas de negocio (R2 y R3).
- El **DAO** define el contrato (interfaz) y su implementación concreta ejecuta las consultas con sentencias parametrizadas.

### Modelo orientado a objetos

- `Pedido`: clase abstracta con el código, la fecha de entrega, el estado y el cliente. Define `calcularPrecio()`.
- `Torta`, `Cupcakes` y `Galletas`: heredan de `Pedido` y calculan su precio de forma distinta.
- `Personalizable`: interfaz implementada por `Torta` y `Galletas`.
- `Cliente`: datos y validaciones del cliente.

### Estructura del proyecto

```
├── pom.xml
├── scripts/
│   └── dulce_encargo.sql              Script de la base de datos (MySQL)
├── docs/
│   └── MER_Dulce_Encargo.png          Modelo entidad-relación
└── src/main/
    ├── java/
    │   ├── Launcher.java, MainApp.java
    │   ├── Controller/                MainController, FormPedidoController
    │   ├── model/                     Pedido, Torta, Cupcakes, Galletas, Cliente, Personalizable
    │   └── cl/duoc/dulceencargo/
    │       ├── conexion/              ConexionBD
    │       ├── dao/                   PedidoDAO, ClienteDAO y sus implementaciones
    │       └── repository/            DulceEncargoRepository, ReglaNegocioException
    └── resources/view/                main-view.fxml, form-pedido.fxml, pastel-theme.css
```

## Base de datos

![Modelo entidad-relación](docs/MER_Dulce_Encargo.png)

Hay una tabla `pedido` con los datos comunes y una tabla por tipo de producto (`torta`, `cupcake` y `galleta`). La clave primaria de cada una de esas tres es también clave foránea hacia `pedido`. Además existen las tablas `cliente` y `estado` (catálogo con los cuatro estados y su orden).

## Cómo ejecutar el proyecto

### Requisitos

- JDK 21
- Maven (o IntelliJ IDEA, que lo incluye)
- MySQL en ejecución en `localhost:3306`

### Pasos

1. **Clonar el repositorio:**
   ```
   git clone https://github.com/Michelle-ai404/DULCE-ENCARGO---ET_POO.git
   ```
2. **Crear la base de datos.** Ejecutar el script completo `scripts/dulce_encargo.sql` en MySQL (por ejemplo, desde la pestaña SQL de phpMyAdmin o desde MySQL Workbench). El script crea la base `dulce_encargo`, las tablas y los cuatro estados. Si la base ya existe, la elimina y la vuelve a crear.
3. **Configurar la conexión.** En `src/main/java/cl/duoc/dulceencargo/conexion/ConexionBD.java`, revisar el usuario y la clave de MySQL (por defecto `root` y clave vacía).
4. **Ejecutar la aplicación.** Desde la terminal:
   ```
   mvn javafx:run
   ```
   O desde IntelliJ: abrir el panel Maven y ejecutar `javafx:run` en *Plugins → javafx*.

## Trabajo colaborativo

- El trabajo se organizó en ramas por tarea: `model` (clases del modelo), `bd-dao` (base de datos, DAO y Repository) y `docs-mer` (documentación), que se fusionaron a `main`.
- Cada integrante hizo sus commits desde su propia cuenta de GitHub.
- El historial de commits refleja la participación de ambas.