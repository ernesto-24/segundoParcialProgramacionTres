# Diseño de base de datos — Explorador de productos y mercado

Base de datos local en **Room (SQLite)**, llamada `explorador.db`. Es **singleton**.

Para qué sirve:
- Guardar los **favoritos** del usuario.
- Guardar una **copia local** de productos, categorías, tasas de cambio y publicaciones, para que la app funcione sin internet y no repita llamadas.

---

## 1. Diagrama entidad-relación

```
categorias 1 ───< 0..* productos 1 ─── 0..1 favoritos

tasas_cambio      (independiente)
publicaciones     (independiente; se relaciona con productos solo por regla de negocio)
```

- Una **categoría** agrupa muchos productos y cada producto pertenece a una sola categoría.
- Un **producto** puede estar en favoritos como máximo una vez (relación 1 a 0..1).
- **publicaciones** no tiene FK hacia productos. Las de un producto se buscan con la regla `user_id = (producto.id % 10) + 1`.

---

## 2. Tablas

### 2.1 `categorias`
| Columna | Tipo SQLite | Restricciones | Origen |
|---|---|---|---|
| `slug` | TEXT | **PK**, NOT NULL | `CategoryDto.slug` |
| `nombre` | TEXT | NOT NULL | `CategoryDto.name` |

### 2.2 `productos`
| Columna | Tipo SQLite | Restricciones | Origen |
|---|---|---|---|
| `id` | INTEGER | **PK** (sin autoincrement, es el id de DummyJSON) | `ProductDto.id` |
| `titulo` | TEXT | NOT NULL | `title` |
| `descripcion` | TEXT | NOT NULL | `description` |
| `categoria_slug` | TEXT | NOT NULL, **FK → `categorias.slug`**, índice | `category` |
| `precio_usd` | REAL | NOT NULL | `price` |
| `descuento` | REAL | NOT NULL | `discountPercentage` |
| `rating` | REAL | NOT NULL | `rating` |
| `stock` | INTEGER | NOT NULL | `stock` |
| `imagen_url` | TEXT | NOT NULL | `thumbnail` |
| `actualizado_en` | INTEGER | NOT NULL (timestamp en ms) | `System.currentTimeMillis()` |

FK: `ON DELETE RESTRICT`, `ON UPDATE CASCADE`.

### 2.3 `favoritos`
| Columna | Tipo SQLite | Restricciones | Descripción |
|---|---|---|---|
| `producto_id` | INTEGER | **PK** y **FK → `productos.id`** | Como también es PK, un producto solo puede estar una vez |
| `precio_usd_guardado` | REAL | NOT NULL | `precioFinalUsd()` al momento de guardarlo |
| `fecha_agregado` | INTEGER | NOT NULL (timestamp en ms) | |

FK: `ON DELETE CASCADE`. Si se borra el producto, se borra su favorito.

### 2.4 `tasas_cambio`
| Columna | Tipo SQLite | Restricciones | Descripción |
|---|---|---|---|
| `moneda` | TEXT | **PK** | `"EUR"` o `"BOB"` (el `quote` de la API) |
| `base` | TEXT | NOT NULL | Siempre `"USD"` |
| `tasa` | REAL | NOT NULL | Cuántas unidades de `moneda` vale 1 USD |
| `fecha` | TEXT | NOT NULL | Fecha **local de la consulta** (`yyyy-MM-dd`), no el `date` de la API |

Solo hay una fila por moneda: cada consulta nueva reemplaza a la anterior.

### 2.5 `publicaciones`
| Columna | Tipo SQLite | Restricciones | Origen |
|---|---|---|---|
| `id` | INTEGER | **PK** | `PostDto.id` |
| `user_id` | INTEGER | NOT NULL, índice | `userId` |
| `titulo` | TEXT | NOT NULL | `title` |
| `contenido` | TEXT | NOT NULL | `body` |

---

## 3. Mapeo a Room

En Kotlin las propiedades van en camelCase y en la tabla en snake_case, usando `@ColumnInfo(name = "...")`.

```kotlin
@Entity(tableName = "categorias")
data class CategoriaEntity(
    @PrimaryKey @ColumnInfo(name = "slug") val slug: String,
    @ColumnInfo(name = "nombre") val nombre: String
)

@Entity(
    tableName = "productos",
    foreignKeys = [ForeignKey(
        entity = CategoriaEntity::class,
        parentColumns = ["slug"], childColumns = ["categoria_slug"],
        onDelete = ForeignKey.RESTRICT, onUpdate = ForeignKey.CASCADE
    )],
    indices = [Index("categoria_slug")]
)
data class ProductoEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: Int,
    @ColumnInfo(name = "titulo") val titulo: String,
    @ColumnInfo(name = "descripcion") val descripcion: String,
    @ColumnInfo(name = "categoria_slug") val categoriaSlug: String,
    @ColumnInfo(name = "precio_usd") val precioUsd: Double,
    @ColumnInfo(name = "descuento") val descuento: Double,
    @ColumnInfo(name = "rating") val rating: Double,
    @ColumnInfo(name = "stock") val stock: Int,
    @ColumnInfo(name = "imagen_url") val imagenUrl: String,
    @ColumnInfo(name = "actualizado_en") val actualizadoEn: Long
)

@Entity(
    tableName = "favoritos",
    foreignKeys = [ForeignKey(
        entity = ProductoEntity::class,
        parentColumns = ["id"], childColumns = ["producto_id"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class FavoritoEntity(
    @PrimaryKey @ColumnInfo(name = "producto_id") val productoId: Int,
    @ColumnInfo(name = "precio_usd_guardado") val precioUsdGuardado: Double,
    @ColumnInfo(name = "fecha_agregado") val fechaAgregado: Long
)

@Entity(tableName = "tasas_cambio")
data class TasaCambioEntity(
    @PrimaryKey @ColumnInfo(name = "moneda") val moneda: String,
    @ColumnInfo(name = "base") val base: String,
    @ColumnInfo(name = "tasa") val tasa: Double,
    @ColumnInfo(name = "fecha") val fecha: String
)

@Entity(tableName = "publicaciones", indices = [Index("user_id")])
data class PublicacionEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: Int,
    @ColumnInfo(name = "user_id") val userId: Int,
    @ColumnInfo(name = "titulo") val titulo: String,
    @ColumnInfo(name = "contenido") val contenido: String
)
```

---

## 4. DAOs y consultas

```kotlin
@Dao interface CategoriaDao {
    @Upsert suspend fun upsertTodas(lista: List<CategoriaEntity>)
    @Query("SELECT * FROM categorias ORDER BY nombre") suspend fun obtenerTodas(): List<CategoriaEntity>
}

@Dao interface ProductoDao {
    @Upsert suspend fun upsertTodos(lista: List<ProductoEntity>)
    @Query("SELECT * FROM productos ORDER BY id") suspend fun obtenerTodos(): List<ProductoEntity>
    @Query("SELECT * FROM productos WHERE titulo LIKE '%' || :texto || '%' OR descripcion LIKE '%' || :texto || '%'")
    suspend fun buscar(texto: String): List<ProductoEntity>
    @Query("SELECT * FROM productos WHERE categoria_slug = :slug") suspend fun obtenerPorCategoria(slug: String): List<ProductoEntity>
    @Query("SELECT * FROM productos WHERE id = :id") suspend fun obtenerPorId(id: Int): ProductoEntity?
}

@Dao interface FavoritoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertar(fav: FavoritoEntity)
    @Query("DELETE FROM favoritos WHERE producto_id = :productoId") suspend fun eliminar(productoId: Int)
    @Query("SELECT * FROM favoritos ORDER BY fecha_agregado DESC") fun obtenerTodos(): Flow<List<FavoritoEntity>>
    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE producto_id = :productoId)") fun existe(productoId: Int): Flow<Boolean>
}

@Dao interface TasaCambioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertarTodas(lista: List<TasaCambioEntity>)
    @Query("SELECT * FROM tasas_cambio WHERE fecha = :fecha") suspend fun obtenerPorFecha(fecha: String): List<TasaCambioEntity>
    @Query("SELECT * FROM tasas_cambio") suspend fun obtenerTodas(): List<TasaCambioEntity>
}

@Dao interface PublicacionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertarTodas(lista: List<PublicacionEntity>)
    @Query("SELECT * FROM publicaciones WHERE user_id = :userId ORDER BY id") suspend fun obtenerPorUsuario(userId: Int): List<PublicacionEntity>
}
```

---

## 5. Reglas importantes

1. **Usa `@Upsert` en `productos` y `categorias`, nunca `REPLACE`.** `REPLACE` borra la fila y la vuelve a insertar, lo que dispara el `ON DELETE CASCADE` y **borra los favoritos**. Con `RESTRICT` en categorías, además, fallaría.
2. **La categoría se guarda antes que el producto.** Antes de `upsertTodos(productos)`, haz `upsertTodas` con las categorías de esos productos. Si una categoría no está en caché, guárdala como `CategoriaEntity(slug, nombre = slug)`. Lo mismo vale en `FavoritoRepositoryImpl.agregar()`.
3. **Quitar un favorito no borra el producto.** Solo se borra la fila de `favoritos`.
4. **Caché de tasas:** si `obtenerPorFecha(hoy)` devuelve datos, no se llama a la API. Si la API falla, se usa `obtenerTodas()`.

---

## 6. Singleton

```kotlin
@Database(
    entities = [CategoriaEntity::class, ProductoEntity::class, FavoritoEntity::class,
                TasaCambioEntity::class, PublicacionEntity::class],
    version = 1, exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoriaDao(): CategoriaDao
    abstract fun productoDao(): ProductoDao
    abstract fun favoritoDao(): FavoritoDao
    abstract fun tasaCambioDao(): TasaCambioDao
    abstract fun publicacionDao(): PublicacionDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "explorador.db")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
```
Solo `AppContainer` llama a `AppDatabase.getInstance(context)`.
