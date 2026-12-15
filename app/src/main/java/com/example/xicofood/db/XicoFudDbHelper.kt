package com.example.xicofood.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.xicofood.model.DetallePedido
import com.example.xicofood.model.Pedido
import com.example.xicofood.model.Platillo
import com.example.xicofood.model.Restaurante
import com.example.xicofood.model.Usuario

class XicoFudDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "xicofud.db"
        const val DATABASE_VERSION = 3

        // Tabla Usuarios
        const val TABLA_USUARIOS = "usuarios"
        const val COL_USUARIO_ID = "id"
        const val COL_USUARIO_NOMBRE = "nombre"
        const val COL_USUARIO_CORREO = "correo"
        const val COL_USUARIO_PASSWORD = "password"
        const val COL_USUARIO_TELEFONO = "telefono"
        const val COL_USUARIO_DIRECCION = "direccion"
        const val COL_USUARIO_ROL = "rol"

        // Tabla Restaurantes
        const val TABLA_RESTAURANTES = "restaurantes"
        const val COL_REST_ID = "id"
        const val COL_REST_VENDEDOR_ID = "vendedor_id"
        const val COL_REST_NOMBRE = "nombre"
        const val COL_REST_CATEGORIA = "categoria"
        const val COL_REST_DESCRIPCION = "descripcion"
        const val COL_REST_TIEMPO_ENTREGA = "tiempo_entrega"
        const val COL_REST_COSTO_ENVIO = "costo_envio"
        const val COL_REST_VERIFICADO = "verificado"
        const val COL_REST_DIRECCION = "direccion"

        // Tabla Platillos
        const val TABLA_PLATILLOS = "platillos"
        const val COL_PLAT_ID = "id"
        const val COL_PLAT_REST_ID = "restaurante_id"
        const val COL_PLAT_NOMBRE = "nombre"
        const val COL_PLAT_DESCRIPCION = "descripcion"
        const val COL_PLAT_PRECIO = "precio"
        const val COL_PLAT_DISPONIBLE = "disponible"

        // Tabla Pedidos
        const val TABLA_PEDIDOS = "pedidos"
        const val COL_PED_ID = "id"
        const val COL_PED_CLIENTE_ID = "cliente_id"
        const val COL_PED_REST_ID = "restaurante_id"
        const val COL_PED_REPARTIDOR_ID = "repartidor_id"
        const val COL_PED_TOTAL = "total"
        const val COL_PED_ESTADO = "estado"
        const val COL_PED_DIR_ENTREGA = "direccion_entrega"
        const val COL_PED_FECHA = "fecha"
        const val COL_PED_METODO_PAGO = "metodo_pago"
        const val COL_PED_PAGO_CON = "pago_con"

        // Tabla DetallePedido
        const val TABLA_DETALLE_PEDIDO = "detalle_pedidos"
        const val COL_DET_ID = "id"
        const val COL_DET_PEDIDO_ID = "pedido_id"
        const val COL_DET_PLATILLO_ID = "platillo_id"
        const val COL_DET_CANTIDAD = "cantidad"
        const val COL_DET_SUBTOTAL = "subtotal"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsuarios = """
            CREATE TABLE $TABLA_USUARIOS (
                $COL_USUARIO_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USUARIO_NOMBRE TEXT NOT NULL,
                $COL_USUARIO_CORREO TEXT UNIQUE NOT NULL,
                $COL_USUARIO_PASSWORD TEXT NOT NULL,
                $COL_USUARIO_TELEFONO TEXT NOT NULL,
                $COL_USUARIO_DIRECCION TEXT NOT NULL,
                $COL_USUARIO_ROL TEXT NOT NULL
            );
        """.trimIndent()

        val createRestaurantes = """
            CREATE TABLE $TABLA_RESTAURANTES (
                $COL_REST_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_REST_VENDEDOR_ID INTEGER NOT NULL,
                $COL_REST_NOMBRE TEXT NOT NULL,
                $COL_REST_CATEGORIA TEXT NOT NULL,
                $COL_REST_DESCRIPCION TEXT NOT NULL,
                $COL_REST_TIEMPO_ENTREGA TEXT NOT NULL,
                $COL_REST_COSTO_ENVIO REAL NOT NULL,
                $COL_REST_VERIFICADO INTEGER NOT NULL DEFAULT 1,
                $COL_REST_DIRECCION TEXT NOT NULL DEFAULT '',
                FOREIGN KEY ($COL_REST_VENDEDOR_ID) REFERENCES $TABLA_USUARIOS($COL_USUARIO_ID)
            );
        """.trimIndent()

        val createPlatillos = """
            CREATE TABLE $TABLA_PLATILLOS (
                $COL_PLAT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PLAT_REST_ID INTEGER NOT NULL,
                $COL_PLAT_NOMBRE TEXT NOT NULL,
                $COL_PLAT_DESCRIPCION TEXT NOT NULL,
                $COL_PLAT_PRECIO REAL NOT NULL,
                $COL_PLAT_DISPONIBLE INTEGER NOT NULL DEFAULT 1,
                FOREIGN KEY ($COL_PLAT_REST_ID) REFERENCES $TABLA_RESTAURANTES($COL_REST_ID)
            );
        """.trimIndent()

        val createPedidos = """
            CREATE TABLE $TABLA_PEDIDOS (
                $COL_PED_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PED_CLIENTE_ID INTEGER NOT NULL,
                $COL_PED_REST_ID INTEGER NOT NULL,
                $COL_PED_REPARTIDOR_ID INTEGER,
                $COL_PED_TOTAL REAL NOT NULL,
                $COL_PED_ESTADO TEXT NOT NULL,
                $COL_PED_DIR_ENTREGA TEXT NOT NULL,
                $COL_PED_FECHA TEXT NOT NULL,
                $COL_PED_METODO_PAGO TEXT NOT NULL DEFAULT 'EFECTIVO',
                $COL_PED_PAGO_CON REAL
            );
        """.trimIndent()

        val createDetallePedidos = """
            CREATE TABLE $TABLA_DETALLE_PEDIDO (
                $COL_DET_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_DET_PEDIDO_ID INTEGER NOT NULL,
                $COL_DET_PLATILLO_ID INTEGER NOT NULL,
                $COL_DET_CANTIDAD INTEGER NOT NULL,
                $COL_DET_SUBTOTAL REAL NOT NULL,
                FOREIGN KEY ($COL_DET_PEDIDO_ID) REFERENCES $TABLA_PEDIDOS($COL_PED_ID),
                FOREIGN KEY ($COL_DET_PLATILLO_ID) REFERENCES $TABLA_PLATILLOS($COL_PLAT_ID)
            );
        """.trimIndent()

        db.execSQL(createUsuarios)
        db.execSQL(createRestaurantes)
        db.execSQL(createPlatillos)
        db.execSQL(createPedidos)
        db.execSQL(createDetallePedidos)

        agregarArchivado(db)
        insertarDatosSemilla(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            agregarColumna(db, TABLA_RESTAURANTES, COL_REST_DIRECCION, "TEXT NOT NULL DEFAULT ''")
            agregarColumna(db, TABLA_PEDIDOS, COL_PED_METODO_PAGO, "TEXT NOT NULL DEFAULT 'EFECTIVO'")
            agregarColumna(db, TABLA_PEDIDOS, COL_PED_PAGO_CON, "REAL")
        }
        if (oldVersion < 3) agregarArchivado(db)
    }

    private fun agregarColumna(db: SQLiteDatabase, tabla: String, columna: String, tipo: String) {
        val existe = db.rawQuery("PRAGMA table_info($tabla)", null).use {
            val nombre = it.getColumnIndexOrThrow("name")
            generateSequence { if (it.moveToNext()) it.getString(nombre) else null }.any { it == columna }
        }
        if (!existe) db.execSQL("ALTER TABLE $tabla ADD COLUMN $columna $tipo")
    }

    private fun agregarArchivado(db: SQLiteDatabase) {
        agregarColumna(db, TABLA_RESTAURANTES, "archivado", "INTEGER NOT NULL DEFAULT 0")
        agregarColumna(db, TABLA_PLATILLOS, "archivado", "INTEGER NOT NULL DEFAULT 0")
        agregarColumna(db, TABLA_DETALLE_PEDIDO, "nombre_platillo", "TEXT NOT NULL DEFAULT ''")
        db.execSQL("""
            UPDATE $TABLA_DETALLE_PEDIDO
            SET nombre_platillo = COALESCE((SELECT nombre FROM $TABLA_PLATILLOS p
                WHERE p.id = $TABLA_DETALLE_PEDIDO.platillo_id), '')
            WHERE nombre_platillo = ''
        """.trimIndent())
    }

    private fun insertarDatosSemilla(db: SQLiteDatabase) {
        // Usuarios
        val cvCliente = ContentValues().apply {
            put(COL_USUARIO_NOMBRE, "Cliente Prueba")
            put(COL_USUARIO_CORREO, "cliente@xicofud.com")
            put(COL_USUARIO_PASSWORD, "123")
            put(COL_USUARIO_TELEFONO, "2731234567")
            put(COL_USUARIO_DIRECCION, "Av. Hidalgo #10, Xico, Ver.")
            put(COL_USUARIO_ROL, Usuario.ROL_CLIENTE)
        }
        db.insert(TABLA_USUARIOS, null, cvCliente)

        val cvVendedor = ContentValues().apply {
            put(COL_USUARIO_NOMBRE, "Vendedor Prueba")
            put(COL_USUARIO_CORREO, "vendedor@xicofud.com")
            put(COL_USUARIO_PASSWORD, "123")
            put(COL_USUARIO_TELEFONO, "2739876543")
            put(COL_USUARIO_DIRECCION, "Calle Real #5, Xico, Ver.")
            put(COL_USUARIO_ROL, Usuario.ROL_VENDEDOR)
        }
        val vendedorId = db.insert(TABLA_USUARIOS, null, cvVendedor)

        val cvRepartidor = ContentValues().apply {
            put(COL_USUARIO_NOMBRE, "Repartidor Prueba")
            put(COL_USUARIO_CORREO, "repartidor@xicofud.com")
            put(COL_USUARIO_PASSWORD, "123")
            put(COL_USUARIO_TELEFONO, "2735551234")
            put(COL_USUARIO_DIRECCION, "Barrio Centro, Xico, Ver.")
            put(COL_USUARIO_ROL, Usuario.ROL_REPARTIDOR)
        }
        db.insert(TABLA_USUARIOS, null, cvRepartidor)

        // Restaurantes
        val cvRest1 = ContentValues().apply {
            put(COL_REST_VENDEDOR_ID, vendedorId)
            put(COL_REST_NOMBRE, "Cafetería Sierra")
            put(COL_REST_CATEGORIA, "Cafetería & Panadería")
            put(COL_REST_DESCRIPCION, "El mejor café de altura y pan artesanal xicoqueño.")
            put(COL_REST_TIEMPO_ENTREGA, "15-25 min")
            put(COL_REST_COSTO_ENVIO, 15.00)
            put(COL_REST_VERIFICADO, 1)
            put(COL_REST_DIRECCION, "Calle Real #12, Centro, Xico")
        }
        val rest1Id = db.insert(TABLA_RESTAURANTES, null, cvRest1)

        val cvRest2 = ContentValues().apply {
            put(COL_REST_VENDEDOR_ID, vendedorId)
            put(COL_REST_NOMBRE, "Antojitos Xico")
            put(COL_REST_CATEGORIA, "Comida Típica")
            put(COL_REST_DESCRIPCION, "Mole xicoqueño tradicional, tamales y antojos veracruzanos.")
            put(COL_REST_TIEMPO_ENTREGA, "20-35 min")
            put(COL_REST_COSTO_ENVIO, 20.00)
            put(COL_REST_VERIFICADO, 1)
            put(COL_REST_DIRECCION, "Av. Guerrero #45, Xico")
        }
        val rest2Id = db.insert(TABLA_RESTAURANTES, null, cvRest2)

        val cvRest3 = ContentValues().apply {
            put(COL_REST_VENDEDOR_ID, vendedorId)
            put(COL_REST_NOMBRE, "Burgers Centro")
            put(COL_REST_CATEGORIA, "Hamburguesas & Snacks")
            put(COL_REST_DESCRIPCION, "Hamburguesas al carbón, papas a la francesa y malteadas.")
            put(COL_REST_TIEMPO_ENTREGA, "25-40 min")
            put(COL_REST_COSTO_ENVIO, 25.00)
            put(COL_REST_VERIFICADO, 1)
            put(COL_REST_DIRECCION, "Plaza Central #3, Xico")
        }
        val rest3Id = db.insert(TABLA_RESTAURANTES, null, cvRest3)

        // Platillos Cafetería Sierra
        db.insert(TABLA_PLATILLOS, null, ContentValues().apply {
            put(COL_PLAT_REST_ID, rest1Id)
            put(COL_PLAT_NOMBRE, "Café Americano de Altura")
            put(COL_PLAT_DESCRIPCION, "Café de grano recién molido 100% veracruzano")
            put(COL_PLAT_PRECIO, 35.00)
            put(COL_PLAT_DISPONIBLE, 1)
        })
        db.insert(TABLA_PLATILLOS, null, ContentValues().apply {
            put(COL_PLAT_REST_ID, rest1Id)
            put(COL_PLAT_NOMBRE, "Pan de Dulce Xicoqueño")
            put(COL_PLAT_DESCRIPCION, "Pan artesanal tradicional horneado diariamente")
            put(COL_PLAT_PRECIO, 18.00)
            put(COL_PLAT_DISPONIBLE, 1)
        })
        db.insert(TABLA_PLATILLOS, null, ContentValues().apply {
            put(COL_PLAT_REST_ID, rest1Id)
            put(COL_PLAT_NOMBRE, "Capuchino Tradicional")
            put(COL_PLAT_DESCRIPCION, "Espresso con leche al vapor y suave espuma de leche")
            put(COL_PLAT_PRECIO, 45.00)
            put(COL_PLAT_DISPONIBLE, 1)
        })

        // Platillos Antojitos Xico
        db.insert(TABLA_PLATILLOS, null, ContentValues().apply {
            put(COL_PLAT_REST_ID, rest2Id)
            put(COL_PLAT_NOMBRE, "Platillo Mole Xicoqueño con Pollo")
            put(COL_PLAT_DESCRIPCION, "Receta dulce y especiada tradicional servida con arroz y tortillas handmade")
            put(COL_PLAT_PRECIO, 95.00)
            put(COL_PLAT_DISPONIBLE, 1)
        })
        db.insert(TABLA_PLATILLOS, null, ContentValues().apply {
            put(COL_PLAT_REST_ID, rest2Id)
            put(COL_PLAT_NOMBRE, "Picadas Preparadas (3 pzs)")
            put(COL_PLAT_DESCRIPCION, "Salsa verde, roja o mole con queso fresco y cebolla picada")
            put(COL_PLAT_PRECIO, 40.00)
            put(COL_PLAT_DISPONIBLE, 1)
        })
        db.insert(TABLA_PLATILLOS, null, ContentValues().apply {
            put(COL_PLAT_REST_ID, rest2Id)
            put(COL_PLAT_NOMBRE, "Tamales de Chispas")
            put(COL_PLAT_DESCRIPCION, "Deliciosos tamales de mole suave dulce tradicionales de Xico")
            put(COL_PLAT_PRECIO, 30.00)
            put(COL_PLAT_DISPONIBLE, 1)
        })

        // Platillos Burgers Centro
        db.insert(TABLA_PLATILLOS, null, ContentValues().apply {
            put(COL_PLAT_REST_ID, rest3Id)
            put(COL_PLAT_NOMBRE, "Hamburguesa Especial Xico")
            put(COL_PLAT_DESCRIPCION, "180g carne de res, queso asadero, tocino y aderezo especial de mole")
            put(COL_PLAT_PRECIO, 85.00)
            put(COL_PLAT_DISPONIBLE, 1)
        })
        db.insert(TABLA_PLATILLOS, null, ContentValues().apply {
            put(COL_PLAT_REST_ID, rest3Id)
            put(COL_PLAT_NOMBRE, "Papas a la Francesa Sazonadas")
            put(COL_PLAT_DESCRIPCION, "Papas crujientes con sal condimentada de la casa")
            put(COL_PLAT_PRECIO, 45.00)
            put(COL_PLAT_DISPONIBLE, 1)
        })
        db.insert(TABLA_PLATILLOS, null, ContentValues().apply {
            put(COL_PLAT_REST_ID, rest3Id)
            put(COL_PLAT_NOMBRE, "Malteada de Chocolate")
            put(COL_PLAT_DESCRIPCION, "Cremosa malteada preparada con helado artesanal")
            put(COL_PLAT_PRECIO, 50.00)
            put(COL_PLAT_DISPONIBLE, 1)
        })
    }

    // USUARIOS CRUD
    fun insertarUsuario(usuario: Usuario): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_USUARIO_NOMBRE, usuario.nombre)
            put(COL_USUARIO_CORREO, usuario.correo.trim().lowercase())
            put(COL_USUARIO_PASSWORD, usuario.password)
            put(COL_USUARIO_TELEFONO, usuario.telefono)
            put(COL_USUARIO_DIRECCION, usuario.direccion)
            put(COL_USUARIO_ROL, usuario.rol)
        }
        return db.insert(TABLA_USUARIOS, null, cv)
    }

    fun actualizarUsuario(usuario: Usuario): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_USUARIO_NOMBRE, usuario.nombre)
            put(COL_USUARIO_PASSWORD, usuario.password)
            put(COL_USUARIO_TELEFONO, usuario.telefono)
            put(COL_USUARIO_DIRECCION, usuario.direccion)
        }
        return db.update(TABLA_USUARIOS, cv, "$COL_USUARIO_ID = ?", arrayOf(usuario.id.toString())) > 0
    }

    fun eliminarUsuario(id: Long): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val args = arrayOf(id.toString())
            val cancelado = ContentValues().apply { put(COL_PED_ESTADO, Pedido.ESTADO_CANCELADO) }
            db.update(TABLA_PEDIDOS, cancelado,
                "(cliente_id = ? OR restaurante_id IN (SELECT id FROM restaurantes WHERE vendedor_id = ?)) AND estado NOT IN ('ENTREGADO','CANCELADO')",
                arrayOf(id.toString(), id.toString()))
            val libre = ContentValues().apply {
                putNull(COL_PED_REPARTIDOR_ID)
                put(COL_PED_ESTADO, Pedido.ESTADO_LISTO)
            }
            db.update(TABLA_PEDIDOS, libre, "repartidor_id = ? AND estado = 'EN_CAMINO'", args)
            db.update(TABLA_RESTAURANTES, ContentValues().apply { put("archivado", 1) }, "vendedor_id = ?", args)
            val eliminado = db.delete(TABLA_USUARIOS, "$COL_USUARIO_ID = ?", args) == 1
            if (eliminado) db.setTransactionSuccessful()
            return eliminado
        } finally {
            db.endTransaction()
        }
    }

    fun validarLogin(correo: String, pass: String): Usuario? {
        val db = readableDatabase
        val cursor = db.query(
            TABLA_USUARIOS,
            null,
            "$COL_USUARIO_CORREO = ? AND $COL_USUARIO_PASSWORD = ?",
            arrayOf(correo.trim().lowercase(), pass),
            null, null, null
        )
        var usuario: Usuario? = null
        if (cursor.moveToFirst()) {
            usuario = cursorToUsuario(cursor)
        }
        cursor.close()
        return usuario
    }

    fun existeCorreo(correo: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLA_USUARIOS,
            arrayOf(COL_USUARIO_ID),
            "$COL_USUARIO_CORREO = ?",
            arrayOf(correo.trim().lowercase()),
            null, null, null
        )
        val existe = cursor.count > 0
        cursor.close()
        return existe
    }

    fun obtenerUsuarioPorId(id: Long): Usuario? {
        val db = readableDatabase
        val cursor = db.query(
            TABLA_USUARIOS,
            null,
            "$COL_USUARIO_ID = ?",
            arrayOf(id.toString()),
            null, null, null
        )
        var usuario: Usuario? = null
        if (cursor.moveToFirst()) {
            usuario = cursorToUsuario(cursor)
        }
        cursor.close()
        return usuario
    }

    private fun cursorToUsuario(cursor: android.database.Cursor): Usuario {
        return Usuario(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_USUARIO_ID)),
            nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO_NOMBRE)),
            correo = cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO_CORREO)),
            password = cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO_PASSWORD)),
            telefono = cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO_TELEFONO)),
            direccion = cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO_DIRECCION)),
            rol = cursor.getString(cursor.getColumnIndexOrThrow(COL_USUARIO_ROL))
        )
    }

    // RESTAURANTES CRUD
    fun registrarRestaurante(restaurante: Restaurante): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_REST_VENDEDOR_ID, restaurante.vendedorId)
            put(COL_REST_NOMBRE, restaurante.nombre)
            put(COL_REST_CATEGORIA, restaurante.categoria)
            put(COL_REST_DESCRIPCION, restaurante.descripcion)
            put(COL_REST_TIEMPO_ENTREGA, restaurante.tiempoEntrega)
            put(COL_REST_COSTO_ENVIO, restaurante.costoEnvio)
            put(COL_REST_VERIFICADO, if (restaurante.verificado) 1 else 0)
            put(COL_REST_DIRECCION, restaurante.direccion)
        }
        return db.insert(TABLA_RESTAURANTES, null, cv)
    }

    fun actualizarRestaurante(restaurante: Restaurante): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_REST_NOMBRE, restaurante.nombre)
            put(COL_REST_CATEGORIA, restaurante.categoria)
            put(COL_REST_DESCRIPCION, restaurante.descripcion)
            put(COL_REST_TIEMPO_ENTREGA, restaurante.tiempoEntrega)
            put(COL_REST_COSTO_ENVIO, restaurante.costoEnvio)
            put(COL_REST_VERIFICADO, if (restaurante.verificado) 1 else 0)
            put(COL_REST_DIRECCION, restaurante.direccion)
        }
        return db.update(TABLA_RESTAURANTES, cv, "id = ? AND vendedor_id = ? AND archivado = 0",
            arrayOf(restaurante.id.toString(), restaurante.vendedorId.toString())) == 1
    }

    fun obtenerRestaurantes(): List<Restaurante> {
        val lista = mutableListOf<Restaurante>()
        val db = readableDatabase
        val cursor = db.query(TABLA_RESTAURANTES, null, "archivado = 0", null, null, null, "$COL_REST_NOMBRE ASC")
        while (cursor.moveToNext()) {
            lista.add(cursorToRestaurante(cursor))
        }
        cursor.close()
        return lista
    }

    fun obtenerRestaurantePorId(id: Long): Restaurante? {
        val db = readableDatabase
        val cursor = db.query(TABLA_RESTAURANTES, null, "$COL_REST_ID = ?", arrayOf(id.toString()), null, null, null)
        var restaurante: Restaurante? = null
        if (cursor.moveToFirst()) {
            restaurante = cursorToRestaurante(cursor)
        }
        cursor.close()
        return restaurante
    }

    fun obtenerRestaurantePorVendedor(vendedorId: Long): Restaurante? =
        obtenerRestaurantesDelVendedor(vendedorId).firstOrNull()

    fun obtenerRestaurantesDelVendedor(vendedorId: Long): List<Restaurante> =
        readableDatabase.query(TABLA_RESTAURANTES, null, "vendedor_id = ? AND archivado = 0",
            arrayOf(vendedorId.toString()), null, null, "id").use {
            buildList { while (it.moveToNext()) add(cursorToRestaurante(it)) }
        }

    fun eliminarRestaurante(id: Long, vendedorId: Long): Boolean {
        val db = writableDatabase
        return db.update(TABLA_RESTAURANTES, ContentValues().apply { put("archivado", 1) },
            "id = ? AND vendedor_id = ? AND archivado = 0 AND NOT EXISTS " +
                "(SELECT 1 FROM pedidos WHERE restaurante_id = restaurantes.id AND estado NOT IN ('ENTREGADO','CANCELADO'))",
            arrayOf(id.toString(), vendedorId.toString())) == 1
    }

    private fun cursorToRestaurante(cursor: android.database.Cursor): Restaurante {
        val verificadoIdx = cursor.getColumnIndex(COL_REST_VERIFICADO)
        val verificado = if (verificadoIdx != -1) cursor.getInt(verificadoIdx) == 1 else true
        val dirIdx = cursor.getColumnIndex(COL_REST_DIRECCION)
        val dir = if (dirIdx != -1) cursor.getString(dirIdx) else ""

        return Restaurante(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_REST_ID)),
            vendedorId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_REST_VENDEDOR_ID)),
            nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_REST_NOMBRE)),
            categoria = cursor.getString(cursor.getColumnIndexOrThrow(COL_REST_CATEGORIA)),
            descripcion = cursor.getString(cursor.getColumnIndexOrThrow(COL_REST_DESCRIPCION)),
            tiempoEntrega = cursor.getString(cursor.getColumnIndexOrThrow(COL_REST_TIEMPO_ENTREGA)),
            costoEnvio = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_REST_COSTO_ENVIO)),
            verificado = verificado,
            direccion = dir
        )
    }

    // PLATILLOS CRUD
    fun insertarPlatillo(platillo: Platillo): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_PLAT_REST_ID, platillo.restauranteId)
            put(COL_PLAT_NOMBRE, platillo.nombre)
            put(COL_PLAT_DESCRIPCION, platillo.descripcion)
            put(COL_PLAT_PRECIO, platillo.precio)
            put(COL_PLAT_DISPONIBLE, if (platillo.disponible) 1 else 0)
        }
        return db.insert(TABLA_PLATILLOS, null, cv)
    }

    fun actualizarPlatillo(platillo: Platillo): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_PLAT_NOMBRE, platillo.nombre)
            put(COL_PLAT_DESCRIPCION, platillo.descripcion)
            put(COL_PLAT_PRECIO, platillo.precio)
            put(COL_PLAT_DISPONIBLE, if (platillo.disponible) 1 else 0)
        }
        return db.update(TABLA_PLATILLOS, cv, "$COL_PLAT_ID = ?", arrayOf(platillo.id.toString())) > 0
    }

    fun eliminarPlatillo(id: Long): Boolean {
        val db = writableDatabase
        return db.update(TABLA_PLATILLOS, ContentValues().apply {
            put("archivado", 1)
            put(COL_PLAT_DISPONIBLE, 0)
        }, "id = ? AND archivado = 0", arrayOf(id.toString())) == 1
    }

    fun cambiarDisponibilidadPlatillo(id: Long, disponible: Boolean): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_PLAT_DISPONIBLE, if (disponible) 1 else 0)
        }
        return db.update(TABLA_PLATILLOS, cv, "$COL_PLAT_ID = ?", arrayOf(id.toString())) > 0
    }

    fun obtenerPlatillosPorRestaurante(restauranteId: Long): List<Platillo> {
        val lista = mutableListOf<Platillo>()
        val db = readableDatabase
        val cursor = db.query(
            TABLA_PLATILLOS, null, "$COL_PLAT_REST_ID = ? AND archivado = 0", arrayOf(restauranteId.toString()), null, null, "$COL_PLAT_NOMBRE ASC"
        )
        while (cursor.moveToNext()) {
            lista.add(cursorToPlatillo(cursor))
        }
        cursor.close()
        return lista
    }

    fun obtenerPlatilloPorId(id: Long): Platillo? {
        val db = readableDatabase
        val cursor = db.query(TABLA_PLATILLOS, null, "$COL_PLAT_ID = ?", arrayOf(id.toString()), null, null, null)
        var platillo: Platillo? = null
        if (cursor.moveToFirst()) {
            platillo = cursorToPlatillo(cursor)
        }
        cursor.close()
        return platillo
    }

    private fun cursorToPlatillo(cursor: android.database.Cursor): Platillo {
        return Platillo(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_PLAT_ID)),
            restauranteId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_PLAT_REST_ID)),
            nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_PLAT_NOMBRE)),
            descripcion = cursor.getString(cursor.getColumnIndexOrThrow(COL_PLAT_DESCRIPCION)),
            precio = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PLAT_PRECIO)),
            disponible = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PLAT_DISPONIBLE)) == 1
        )
    }

    // PEDIDOS & GANANCIAS
    fun insertarPedido(pedido: Pedido, detalles: List<DetallePedido>): Long {
        val db = writableDatabase
        db.beginTransaction()
        try {
            if (pedido.direccionEntrega.isBlank() || detalles.isEmpty() ||
                obtenerUsuarioPorId(pedido.clienteId)?.rol != Usuario.ROL_CLIENTE) return -1
            val rest = obtenerRestaurantes().firstOrNull { it.id == pedido.restauranteId } ?: return -1
            val menu = obtenerPlatillosPorRestaurante(rest.id).associateBy(Platillo::id)
            if (detalles.any {
                val platillo = menu[it.platilloId]
                platillo == null || !platillo.disponible || it.cantidad !in 1..99 ||
                    kotlin.math.abs(it.subtotal - platillo.precio * it.cantidad) > 0.001
            }) return -1
            val total = detalles.sumOf { it.subtotal } + rest.costoEnvio
            if (!pedido.total.isFinite() || kotlin.math.abs(total - pedido.total) > 0.001 ||
                pedido.pagoCon?.let { !it.isFinite() || it < total } == true) return -1
            val cvPed = ContentValues().apply {
                put(COL_PED_CLIENTE_ID, pedido.clienteId)
                put(COL_PED_REST_ID, pedido.restauranteId)
                if (pedido.repartidorId != null) {
                    put(COL_PED_REPARTIDOR_ID, pedido.repartidorId)
                } else {
                    putNull(COL_PED_REPARTIDOR_ID)
                }
                put(COL_PED_TOTAL, pedido.total)
                put(COL_PED_ESTADO, pedido.estado)
                put(COL_PED_DIR_ENTREGA, pedido.direccionEntrega)
                put(COL_PED_FECHA, pedido.fecha)
                put(COL_PED_METODO_PAGO, pedido.metodoPago)
                if (pedido.pagoCon != null) {
                    put(COL_PED_PAGO_CON, pedido.pagoCon)
                } else {
                    putNull(COL_PED_PAGO_CON)
                }
            }
            val pedidoId = db.insertOrThrow(TABLA_PEDIDOS, null, cvPed)

            if (pedidoId > 0) {
                for (det in detalles) {
                    val cvDet = ContentValues().apply {
                        put(COL_DET_PEDIDO_ID, pedidoId)
                        put(COL_DET_PLATILLO_ID, det.platilloId)
                        put(COL_DET_CANTIDAD, det.cantidad)
                        put(COL_DET_SUBTOTAL, det.subtotal)
                        put("nombre_platillo", menu.getValue(det.platilloId).nombre)
                    }
                    db.insertOrThrow(TABLA_DETALLE_PEDIDO, null, cvDet)
                }
                db.setTransactionSuccessful()
            }
            return pedidoId
        } catch (_: android.database.sqlite.SQLiteException) {
            return -1
        } finally {
            db.endTransaction()
        }
    }

    fun obtenerPedidoActivoCliente(clienteId: Long): Pedido? {
        val db = readableDatabase
        val cursor = db.query(
            TABLA_PEDIDOS,
            null,
            "$COL_PED_CLIENTE_ID = ? AND $COL_PED_ESTADO NOT IN (?, ?)",
            arrayOf(clienteId.toString(), Pedido.ESTADO_ENTREGADO, Pedido.ESTADO_CANCELADO),
            null, null, "$COL_PED_ID DESC", "1"
        )
        var pedido: Pedido? = null
        if (cursor.moveToFirst()) {
            pedido = cursorToPedido(cursor)
        }
        cursor.close()
        return pedido
    }

    fun obtenerPedidosPorVendedor(vendedorId: Long): List<Pedido> {
        val lista = mutableListOf<Pedido>()
        val db = readableDatabase
        val cursor = db.query(
            TABLA_PEDIDOS,
            null,
            "restaurante_id IN (SELECT id FROM restaurantes WHERE vendedor_id = ?) AND estado NOT IN (?, ?)",
            arrayOf(vendedorId.toString(), Pedido.ESTADO_ENTREGADO, Pedido.ESTADO_CANCELADO),
            null, null, "$COL_PED_ID DESC"
        )
        while (cursor.moveToNext()) {
            lista.add(cursorToPedido(cursor))
        }
        cursor.close()
        return lista
    }

    fun obtenerPedidosDisponiblesRepartidor(): List<Pedido> {
        val lista = mutableListOf<Pedido>()
        val db = readableDatabase
        val cursor = db.query(
            TABLA_PEDIDOS,
            null,
            "$COL_PED_REPARTIDOR_ID IS NULL AND $COL_PED_ESTADO IN (?, ?)",
            arrayOf(Pedido.ESTADO_LISTO, Pedido.ESTADO_EN_CAMINO),
            null, null, "$COL_PED_ID ASC"
        )
        while (cursor.moveToNext()) {
            lista.add(cursorToPedido(cursor))
        }
        cursor.close()
        return lista
    }

    fun obtenerPedidoActivoRepartidor(repartidorId: Long): Pedido? {
        val db = readableDatabase
        val cursor = db.query(
            TABLA_PEDIDOS,
            null,
            "$COL_PED_REPARTIDOR_ID = ? AND $COL_PED_ESTADO = ?",
            arrayOf(repartidorId.toString(), Pedido.ESTADO_EN_CAMINO),
            null, null, "$COL_PED_ID DESC", "1"
        )
        var pedido: Pedido? = null
        if (cursor.moveToFirst()) {
            pedido = cursorToPedido(cursor)
        }
        cursor.close()
        return pedido
    }

    fun obtenerGananciasRepartidor(repartidorId: Long): Double {
        val db = readableDatabase
        val cursor = db.rawQuery(
            """
            SELECT SUM(r.$COL_REST_COSTO_ENVIO) 
            FROM $TABLA_PEDIDOS p
            INNER JOIN $TABLA_RESTAURANTES r ON p.$COL_PED_REST_ID = r.$COL_REST_ID
            WHERE p.$COL_PED_REPARTIDOR_ID = ? AND p.$COL_PED_ESTADO = ?
            """.trimIndent(),
            arrayOf(repartidorId.toString(), Pedido.ESTADO_ENTREGADO)
        )
        var ganancias = 0.0
        if (cursor.moveToFirst()) {
            ganancias = cursor.getDouble(0)
        }
        cursor.close()
        return ganancias
    }

    fun obtenerDetallesPorPedido(pedidoId: Long): List<DetallePedido> {
        val lista = mutableListOf<DetallePedido>()
        val db = readableDatabase
        val cursor = db.query(
            TABLA_DETALLE_PEDIDO, null, "$COL_DET_PEDIDO_ID = ?", arrayOf(pedidoId.toString()), null, null, null
        )
        while (cursor.moveToNext()) {
            lista.add(
                DetallePedido(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_DET_ID)),
                    pedidoId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_DET_PEDIDO_ID)),
                    platilloId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_DET_PLATILLO_ID)),
                    cantidad = cursor.getInt(cursor.getColumnIndexOrThrow(COL_DET_CANTIDAD)),
                    subtotal = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DET_SUBTOTAL)),
                    nombrePlatillo = cursor.getString(cursor.getColumnIndexOrThrow("nombre_platillo"))
                )
            )
        }
        cursor.close()
        return lista
    }

    fun pedidosDelCliente(clienteId: Long): List<Pedido> =
        readableDatabase.query(TABLA_PEDIDOS, null, "cliente_id = ?", arrayOf(clienteId.toString()),
            null, null, "id DESC").use { cursor ->
            buildList { while (cursor.moveToNext()) add(cursorToPedido(cursor)) }
        }

    fun editarDireccionPedido(id: Long, clienteId: Long, direccion: String): Boolean =
        direccion.isNotBlank() && writableDatabase.update(TABLA_PEDIDOS,
            ContentValues().apply { put(COL_PED_DIR_ENTREGA, direccion) }, "id = ? AND cliente_id = ? AND estado = 'PENDIENTE'",
            arrayOf(id.toString(), clienteId.toString())) == 1

    fun cancelarPedido(id: Long, clienteId: Long): Boolean =
        writableDatabase.update(TABLA_PEDIDOS,
            ContentValues().apply { put(COL_PED_ESTADO, Pedido.ESTADO_CANCELADO) },
            "id = ? AND cliente_id = ? AND estado = 'PENDIENTE'", arrayOf(id.toString(), clienteId.toString())) == 1

    fun eliminarPedidoCancelado(id: Long, clienteId: Long): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val args = arrayOf(id.toString(), clienteId.toString())
            val filtro = "id = ? AND cliente_id = ? AND estado = 'CANCELADO'"
            db.delete(TABLA_DETALLE_PEDIDO, "pedido_id IN (SELECT id FROM pedidos WHERE $filtro)", args)
            val eliminado = db.delete(TABLA_PEDIDOS, filtro, args) == 1
            if (eliminado) db.setTransactionSuccessful()
            return eliminado
        } finally {
            db.endTransaction()
        }
    }

    fun actualizarEstadoPedido(pedidoId: Long, nuevoEstado: String, usuarioId: Long): Boolean {
        val (anterior, permiso) = when (nuevoEstado) {
            Pedido.ESTADO_PREPARANDO -> Pedido.ESTADO_PENDIENTE to
                "restaurante_id IN (SELECT id FROM restaurantes WHERE vendedor_id = ?)"
            Pedido.ESTADO_LISTO -> Pedido.ESTADO_PREPARANDO to
                "restaurante_id IN (SELECT id FROM restaurantes WHERE vendedor_id = ?)"
            Pedido.ESTADO_ENTREGADO -> Pedido.ESTADO_EN_CAMINO to "repartidor_id = ?"
            else -> return false
        }
        return writableDatabase.update(TABLA_PEDIDOS, ContentValues().apply { put(COL_PED_ESTADO, nuevoEstado) },
            "id = ? AND estado = ? AND $permiso",
            arrayOf(pedidoId.toString(), anterior, usuarioId.toString())) == 1
    }

    fun asignarRepartidorAPedido(pedidoId: Long, repartidorId: Long): Boolean {
        if (obtenerUsuarioPorId(repartidorId)?.rol != Usuario.ROL_REPARTIDOR) return false
        val cv = ContentValues().apply {
            put(COL_PED_REPARTIDOR_ID, repartidorId)
            put(COL_PED_ESTADO, Pedido.ESTADO_EN_CAMINO)
        }
        return writableDatabase.update(TABLA_PEDIDOS, cv,
            "id = ? AND repartidor_id IS NULL AND estado IN ('LISTO','EN_CAMINO') AND NOT EXISTS " +
                "(SELECT 1 FROM pedidos WHERE repartidor_id = ? AND estado = 'EN_CAMINO')",
            arrayOf(pedidoId.toString(), repartidorId.toString())) == 1
    }

    private fun cursorToPedido(cursor: android.database.Cursor): Pedido {
        val repIdIdx = cursor.getColumnIndexOrThrow(COL_PED_REPARTIDOR_ID)
        val repId = if (cursor.isNull(repIdIdx)) null else cursor.getLong(repIdIdx)

        val metodoIdx = cursor.getColumnIndex(COL_PED_METODO_PAGO)
        val metodo = if (metodoIdx != -1) cursor.getString(metodoIdx) else Pedido.METODO_EFECTIVO

        val pagoConIdx = cursor.getColumnIndex(COL_PED_PAGO_CON)
        val pagoCon = if (pagoConIdx != -1 && !cursor.isNull(pagoConIdx)) cursor.getDouble(pagoConIdx) else null

        return Pedido(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_PED_ID)),
            clienteId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_PED_CLIENTE_ID)),
            restauranteId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_PED_REST_ID)),
            repartidorId = repId,
            total = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PED_TOTAL)),
            estado = cursor.getString(cursor.getColumnIndexOrThrow(COL_PED_ESTADO)),
            direccionEntrega = cursor.getString(cursor.getColumnIndexOrThrow(COL_PED_DIR_ENTREGA)),
            fecha = cursor.getString(cursor.getColumnIndexOrThrow(COL_PED_FECHA)),
            metodoPago = metodo,
            pagoCon = pagoCon
        )
    }
}
