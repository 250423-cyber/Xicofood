# XicoFood

Proyecto Android Studio. El módulo app usa almacenamiento SQLite local. Los pedidos de demostración se prueban cambiando de rol en la misma instalación. El perfil de cliente permite crear un pedido, consultar su historial, editar o cancelar un pedido pendiente y eliminar pedidos cancelados. El vendedor gestiona negocios y platillos, y avanza un pedido de Pendiente a Preparando y Listo. Un repartidor puede aceptar un pedido listo y completarlo.

La migración a la versión 3 conserva registros existentes. Retirar un platillo lo oculta del menú, y el pedido conserva su nombre y subtotal. Retirar un negocio conserva el historial y requiere terminar sus pedidos abiertos. El pago con tarjeta es una simulación sin captura de datos bancarios.

## Fotografías de referencia

Son fotografías de referencia del tipo de platillo. Están incluidas en la app y se redimensionaron para su visualización. Las versiones incluidas conservan las licencias de sus fuentes.

- [CupofCoffee.jpg](https://commons.wikimedia.org/wiki/File:CupofCoffee.jpg), Tijuana Brass, Dominio público.
- [Concha medio cafe.jpg](https://commons.wikimedia.org/wiki/File:Concha_medio_cafe.jpg), Koffermejia, CC0 1.0.
- [Classic Cappuccino.jpg](https://commons.wikimedia.org/wiki/File:Classic_Cappuccino.jpg), Jazzbobrown, Dominio público.
- [Mi mero Mole.jpg](https://commons.wikimedia.org/wiki/File:Mi_mero_Mole.jpg), Esparta Palma, [CC BY 2.0](https://creativecommons.org/licenses/by/2.0/).
- [Picadas o sopes.jpg](https://commons.wikimedia.org/wiki/File:Picadas_o_sopes.jpg), Koffermejia, [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).
- [Tamales veracruzanos.jpg](https://commons.wikimedia.org/wiki/File:Tamales_veracruzanos.jpg), Leonel Polo, [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).
- [Hamburger (black bg).jpg](https://commons.wikimedia.org/wiki/File:Hamburger_%28black_bg%29.jpg), Len Rizzi / Off-shell, Dominio público / CC0 1.0.
- [French Fries.JPG](https://commons.wikimedia.org/wiki/File:French_Fries.JPG), StockSnap, CC0 1.0.
- [Chocolate milk shakes.jpg](https://commons.wikimedia.org/wiki/File:Chocolate_milk_shakes.jpg), Swethasakthivel, CC0 1.0.


## Cómo probar

Abre esta carpeta en Android Studio con el SDK de compilación 37. Las cuentas sembradas para la demostración son cliente@xicofud.com, vendedor@xicofud.com y repartidor@xicofud.com. Las tres usan la contraseña de demostración 123.

- Cliente: **Catálogo → Restaurante → Agregar → Carrito / Rastreo → Confirmar pedido**.
- Vendedor: **Mi menú** para editar platillos y **Perfil → Gestionar negocios** para registrar, editar o retirar un negocio. En **Pedidos entrantes**, acepta el pedido y márcalo como listo.
- Repartidor: acepta un pedido en **Entregas disponibles**, abre **Entrega activa** y márcalo como entregado.
- Cliente: consulta el estado final en **Carrito / Rastreo → Historial de pedidos**.

Las pruebas de integración se ejecutan con `gradlew connectedDebugAndroidTest` en un emulador o dispositivo de prueba.
