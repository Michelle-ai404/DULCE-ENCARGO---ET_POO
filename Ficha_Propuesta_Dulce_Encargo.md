# Ficha de Propuesta: Dulce Encargo

**Negocio:** Dulce Encargo, una pastelería artesanal que prepara tortas, cupcakes y galletas decoradas por encargo. Hoy anota los pedidos en un cuaderno y por mensajes, lo que provoca pedidos duplicados, fechas de entrega olvidadas y errores en el precio. Necesita una aplicación de escritorio para registrar cada pedido, conocer su etapa de preparación y calcular su precio según el tipo de producto.

## C1 - Elemento principal y tipos
Pedido, con código, fecha de entrega, estado y cliente.
- **Torta:** porciones (8 a 60) y sabor (Chocolate, Vainilla, Frambuesa o Lúcuma).
- **Cupcakes:** docenas (1 a 20) y glaseado (Crema, Fondant o Chocolate).
- **Galletas decoradas:** cantidad (12 a 200) y temática (Cumpleaños, Navidad o Corporativa).

## C2 - Valor calculado (precio del pedido)
- **Torta:** $1.500 por porción, más $5.000 si el sabor es Lúcuma.
- **Cupcakes:** $9.000 por docena, más $2.000 por docena si el glaseado es Fondant.
- **Galletas:** $900 por unidad, y $750 por unidad si son 100 o más.

## C3 - Comportamiento común
Interfaz `Personalizable`, que comparten `Torta` y `Galletas decoradas`.
- **Obligatoriedad y restricción:** La dedicatoria es opcional y admite un máximo de 40 caracteres.
- **Métodos definidos en la interfaz:**
  - `establecerDedicatoria(String dedicatoria)`: Asigna el texto de la dedicatoria validando el límite de caracteres.
  - `obtenerDedicatoria()`: Retorna el texto de la dedicatoria ingresada (o vacío/nulo si no posee).
  - `describirPersonalizacion()`: Retorna un texto descriptivo con el detalle de la dedicatoria aplicada al pedido.

## C4 - Entidad relacionada
Cliente, con RUT, nombre completo y teléfono de 9 dígitos. Un cliente puede tener varios pedidos.

## C5 - Identificador
`PED-` seguido de 4 dígitos, único y no editable. Ejemplos válidos: `PED-0001` y `PED-0123`.

## C6 - Estados en orden
Recibido, En preparación, Listo, Entregado.

## C7 - Fecha de entrega
- **Formato:** dd/mm/aaaa.
- **Rango válido:** Debe ser igual o posterior a la fecha actual del sistema y no puede superar un máximo de 60 días corridos contados desde la fecha de registro del pedido.

## Límites para las variantes (Reglas de negocio)
- **R2 (Límite por cliente):** Cada cliente puede registrar un máximo de 3 pedidos simultáneos.
- **R3 (Capacidad máxima de pedidos no entregados):** Se establece un tope de pedidos activos (en estado *Recibido*, *En preparación* o *Listo*) según cada tipo de producto: máximo 4 Tortas, 4 Cupcakes y 6 Galletas decoradas sin entregar.