# Diseño de clases v2 — Explorador de productos y mercado

Arquitectura **MVVM** con **2 repositorios** y **DataSources**:

```
ui.view → ui.viewmodel → data.repository (2 interfaces) ← 2 Impl
                                                         ├→ data.remote.datasource → Retrofit (APIs)
                                                         └→ data.local.datasource  → Room (DAOs)
```

- Los ViewModels solo conocen **`ProductoRepository`** y **`TasaCambioRepository`**.
- Cada repositorio **combina varios DataSources**, remotos (Retrofit) y locales (Room).
- Solo los DataSources tocan las APIs y los DAOs.
- El paquete `domain` contiene los modelos y la lógica pura.

Notación: `-` privado, `+` público. Los tipos están en Kotlin.

---

## 1. `ui.view` (Jetpack Compose)

| Composable | ViewModel que usa | Parámetros |
|---|---|---|
| `CatalogoScreen` | `CatalogoViewModel` | `onProductoClick: (Int) -> Unit`, `onFavoritosClick: (Moneda) -> Unit` |
| `DetalleProductoScreen` | `DetalleProductoViewModel` | `id: Int`, `onVolver: () -> Unit` |
| `FavoritosScreen` | `FavoritosViewModel` | `monedaInicial: Moneda`, `onProductoClick: (Int) -> Unit`, `onVolver: () -> Unit` |

Cada pantalla obtiene su ViewModel con `viewModel(factory = AppViewModelFactory(contenedor))`.

---

## 2. `ui.viewmodel`

### `UiState<T>` «sealed»
```kotlin
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val mensaje: String) : UiState<Nothing>
}
```

### `CatalogoViewModel(productoRepo, tasaRepo, conversor) : ViewModel`
| Miembro | Descripción |
|---|---|
| `- productoRepo: ProductoRepository` | Productos, categorías y favoritos |
| `- tasaRepo: TasaCambioRepository` | |
| `- conversor: ConversorMoneda` | |
| `+ uiState: StateFlow<UiState<List<Producto>>>` | |
| `+ moneda: StateFlow<Moneda>` | |
| `+ cargarProductos()` | Primera página o "Cargar más" |
| `+ buscar(texto: String)` | |
| `+ filtrarPorCategoria(slug: String)` | |
| `+ ordenar(criterio: CriterioOrden)` | |
| `+ cambiarMoneda(moneda: Moneda)` | |
| `+ alternarFavorito(producto: Producto)` | Usa `productoRepo.agregarFavorito` y `productoRepo.quitarFavorito` |

También mantiene sus StateFlow de apoyo (categorías, búsqueda, categoría seleccionada, criterio, `idsFavoritos`, `hayMas`, `cargandoMas`, `tasasDisponibles`, `avisoTasas`).

### `DetalleProductoViewModel(productoRepo, tasaRepo, conversor) : ViewModel`
| Miembro | Descripción |
|---|---|
| `- productoRepo: ProductoRepository` | Producto, publicaciones y favorito |
| `- tasaRepo: TasaCambioRepository` | |
| `- conversor: ConversorMoneda` | |
| `+ uiState: StateFlow<UiState<DetalleProducto>>` | |
| `+ cargarDetalle(id: Int)` | Llama a `productoRepo.obtenerProducto(id)`, `productoRepo.obtenerPublicaciones(id)` y `productoRepo.esFavorito(id)` |
| `+ alternarFavorito()` | |

También mantiene `precioEn(moneda)`, `precioOriginalEn(moneda)` y `errorPublicaciones`.

### `FavoritosViewModel(productoRepo, tasaRepo, conversor) : ViewModel`
| Miembro | Descripción |
|---|---|
| `- productoRepo: ProductoRepository` | Usa `obtenerFavoritos()`, `obtenerPreciosGuardados()` y `quitarFavorito()` |
| `- tasaRepo: TasaCambioRepository` | |
| `- conversor: ConversorMoneda` | |
| `+ uiState: StateFlow<UiState<List<Producto>>>` | |
| `+ moneda: StateFlow<Moneda>` | |
| `+ total: StateFlow<Double>` | |
| `+ cambiarMoneda(moneda: Moneda)` | |
| `+ quitarFavorito(id: Int)` | |

También mantiene `diferenciaEn(producto)`, `tasasDisponibles` y `preciosGuardados`.

### `AppViewModelFactory(contenedor: AppContainer) : ViewModelProvider.Factory`
- `+ create(modelClass): ViewModel`: crea los 3 ViewModels pasándoles `contenedor.productoRepository`, `contenedor.tasaCambioRepository` y `contenedor.conversorMoneda`.

---

## 3. `di`

### `AppContainer(context: Context)`
Es el único lugar donde se crean los DataSources. Los repositorios los reciben por constructor.

```kotlin
private val db = AppDatabase.getInstance(context)

private val productoRemoto = ProductoRemoteDataSource(RetrofitClient.dummyJsonApi)
private val publicacionRemoto = PublicacionRemoteDataSource(RetrofitClient.jsonPlaceholderApi)
private val tasaRemoto = TasaCambioRemoteDataSource(RetrofitClient.frankfurterApi)

private val productoLocal = ProductoLocalDataSource(db.productoDao(), db.categoriaDao())
private val publicacionLocal = PublicacionLocalDataSource(db.publicacionDao())
private val favoritoLocal = FavoritoLocalDataSource(db.favoritoDao())
private val tasaLocal = TasaCambioLocalDataSource(db.tasaCambioDao())

val productoRepository: ProductoRepository =
    ProductoRepositoryImpl(productoRemoto, publicacionRemoto, productoLocal, publicacionLocal, favoritoLocal)
val tasaCambioRepository: TasaCambioRepository = TasaCambioRepositoryImpl(tasaRemoto, tasaLocal)
val conversorMoneda = ConversorMoneda()
```

`ExploradorApp : Application` crea el `AppContainer` en `onCreate()`.

---

## 4. `domain` (sin cambios)

```kotlin
data class Producto(
    val id: Int, val titulo: String, val descripcion: String, val categoria: String,
    val precioUsd: Double, val descuento: Double, val rating: Double, val stock: Int, val imagenUrl: String
) { fun precioFinalUsd(): Double = precioUsd * (1 - descuento / 100) }

data class Categoria(val slug: String, val nombre: String)
data class Publicacion(val id: Int, val userId: Int, val titulo: String, val contenido: String)
data class TasaCambio(val moneda: Moneda, val tasa: Double, val fecha: String)
data class DetalleProducto(val producto: Producto, val publicaciones: List<Publicacion>, val esFavorito: Boolean)

enum class Moneda(val simbolo: String) { USD("$"), EUR("€"), BOB("Bs") }
enum class CriterioOrden { PRECIO_ASC, PRECIO_DESC, RATING_DESC }
```

`ConversorMoneda.convertir(montoUsd: Double, destino: Moneda, tasas: List<TasaCambio>): Double` no cambia.

---

## 5. `data.repository` (solo 2 repositorios)

### `ProductoRepository` «interface»
Agrupa todo lo que tiene que ver con productos: catálogo, categorías, opiniones y favoritos.
```kotlin
interface ProductoRepository {
    suspend fun obtenerProductos(limit: Int, skip: Int): Result<Pagina>
    suspend fun obtenerProducto(id: Int): Result<Producto>
    suspend fun buscar(texto: String): Result<List<Producto>>
    suspend fun obtenerCategorias(): Result<List<Categoria>>
    suspend fun obtenerPorCategoria(slug: String): Result<List<Producto>>

    suspend fun obtenerPublicaciones(productoId: Int): Result<List<Publicacion>>

    fun obtenerFavoritos(): Flow<List<Producto>>
    fun obtenerPreciosGuardados(): Flow<Map<Int, Double>>
    fun esFavorito(id: Int): Flow<Boolean>
    suspend fun agregarFavorito(producto: Producto)
    suspend fun quitarFavorito(id: Int)
}
data class Pagina(val productos: List<Producto>, val total: Int)
```

### `TasaCambioRepository` «interface»
```kotlin
interface TasaCambioRepository {
    suspend fun obtenerTasas(): Result<List<TasaCambio>>
}
```

### `ProductoRepositoryImpl` : `ProductoRepository`
| Atributo | |
|---|---|
| `- productoRemoto: ProductoRemoteDataSource` | DummyJSON |
| `- publicacionRemoto: PublicacionRemoteDataSource` | JSONPlaceholder |
| `- productoLocal: ProductoLocalDataSource` | Room: productos + categorías |
| `- publicacionLocal: PublicacionLocalDataSource` | Room: publicaciones |
| `- favoritoLocal: FavoritoLocalDataSource` | Room: favoritos |

Comportamiento:
- **Productos, búsqueda y categorías:** intenta primero `productoRemoto`. Si responde, guarda en `productoLocal` y devuelve el modelo. Si falla (`IOException` o `HttpException`), lee de `productoLocal`. Si Room también está vacío, devuelve `Result.failure`.
- **`obtenerPublicaciones(productoId)`:** aplica la regla `userId = (productoId % 10) + 1` **aquí**, no en el ViewModel. Luego usa `publicacionRemoto`, guarda en `publicacionLocal` y, si la API falla, lee de `publicacionLocal`.
- **`agregarFavorito(producto)`:**
  1. `productoLocal.guardarProductos(listOf(producto.toEntity()))`.
  2. `favoritoLocal.agregar(FavoritoEntity(producto.id, producto.precioFinalUsd(), System.currentTimeMillis()))`.
- **`quitarFavorito(id)`:** `favoritoLocal.quitar(id)`.
- **`obtenerFavoritos()`:** toma `favoritoLocal.obtenerTodos()` y busca cada producto con `productoLocal.obtenerPorId()` para mapearlo a `Producto`.
- **`obtenerPreciosGuardados()`:** toma `favoritoLocal.obtenerTodos()` y arma `associate { it.productoId to it.precioUsdGuardado }`.
- **`esFavorito(id)`:** `favoritoLocal.existe(id)`.

### `TasaCambioRepositoryImpl` : `TasaCambioRepository`
| Atributo | |
|---|---|
| `- remoto: TasaCambioRemoteDataSource` | Frankfurter |
| `- local: TasaCambioLocalDataSource` | Room |

Comportamiento (igual que antes):
1. Si `local.obtenerPorFecha(hoy)` devuelve datos, los usa.
2. Si no, usa `remoto.obtenerTasas()` y guarda con `local.guardar(...)`, con `fecha = hoy`.
3. Si la API falla, usa `local.obtenerTodas()`.
4. Si tampoco hay nada guardado, devuelve `Result.failure`.

### `Mappers` «object» (sin cambios)
```
CategoryDto.toEntity(): CategoriaEntity          CategoriaEntity.toDomain(): Categoria
ProductDto.toEntity(): ProductoEntity            ProductoEntity.toDomain(): Producto
Producto.toEntity(): ProductoEntity
RateDto.toEntity(fechaConsulta: String): TasaCambioEntity   TasaCambioEntity.toDomain(): TasaCambio
PostDto.toEntity(): PublicacionEntity            PublicacionEntity.toDomain(): Publicacion
```
Solo los repositorios usan `Mappers`. Los DataSources trabajan con DTOs y Entities, nunca con modelos de `domain`.

---

## 6. `data.remote.datasource` (nuevo)

Cada uno recibe **una** API. No atrapa excepciones (eso lo hace el repositorio) y no mapea.

| Clase | Atributo | Métodos (`suspend`) |
|---|---|---|
| `ProductoRemoteDataSource` | `- api: DummyJsonApi` | `obtenerProductos(limit, skip): ProductsResponseDto`, `obtenerProducto(id): ProductDto`, `buscar(texto): ProductsResponseDto`, `obtenerCategorias(): List<CategoryDto>`, `obtenerPorCategoria(slug): ProductsResponseDto` |
| `PublicacionRemoteDataSource` | `- api: JsonPlaceholderApi` | `obtenerPorUsuario(userId): List<PostDto>` |
| `TasaCambioRemoteDataSource` | `- api: FrankfurterApi` | `obtenerTasas(): List<RateDto>`, que llama a `api.getRates("USD", "EUR,BOB")` |

## 7. `data.local.datasource` (nuevo)

Cada uno recibe sus DAOs.

| Clase | Atributos | Métodos |
|---|---|---|
| `ProductoLocalDataSource` | `- productoDao: ProductoDao`, `- categoriaDao: CategoriaDao` | `guardarCategorias(lista)`, `obtenerCategorias()`, `guardarProductos(lista)`, `obtenerTodos()`, `buscar(texto)`, `obtenerPorCategoria(slug)`, `obtenerPorId(id): ProductoEntity?` |
| `PublicacionLocalDataSource` | `- dao: PublicacionDao` | `guardar(lista)`, `obtenerPorUsuario(userId)` |
| `FavoritoLocalDataSource` | `- dao: FavoritoDao` | `agregar(fav)`, `quitar(productoId)`, `obtenerTodos(): Flow<List<FavoritoEntity>>`, `existe(productoId): Flow<Boolean>` |
| `TasaCambioLocalDataSource` | `- dao: TasaCambioDao` | `guardar(lista)`, `obtenerPorFecha(fecha)`, `obtenerTodas()` |

**Regla de `ProductoLocalDataSource.guardarProductos(lista)`:** antes del `upsertTodos`, busca los slugs de categoría de la lista que **no existan** en `categorias` e inserta solo esos como `CategoriaEntity(slug, nombre = slug)`. Las categorías que ya existen no se tocan, para no pisar su nombre real.

---

## 8. `data.remote` (Retrofit) y `data.local` (Room) — sin cambios

- `RetrofitClient` «object» con `dummyJsonApi`, `frankfurterApi` y `jsonPlaceholderApi`.
- APIs: `DummyJsonApi`, `FrankfurterApi`, `JsonPlaceholderApi`.
- DTOs: `ProductsResponseDto` ◆— `ProductDto`, `CategoryDto`, `RateDto`, `PostDto`.
- `AppDatabase` (singleton) con `CategoriaDao`, `ProductoDao`, `FavoritoDao`, `TasaCambioDao` y `PublicacionDao`.
- Entities y esquema: ver `DISENO_BD.md`, que no cambia.

---

## 9. Relaciones principales

- Cada Screen **usa** su ViewModel.
- Cada ViewModel **usa** solo `ProductoRepository`, `TasaCambioRepository` y `ConversorMoneda`.
- `ProductoRepositoryImpl` **implementa** `ProductoRepository` y **usa** 2 DataSources remotos, 3 locales y `Mappers`.
- `TasaCambioRepositoryImpl` **implementa** `TasaCambioRepository` y **usa** 1 DataSource remoto, 1 local y `Mappers`.
- Cada `...RemoteDataSource` **usa** una API de `RetrofitClient`.
- Cada `...LocalDataSource` **usa** sus DAOs de `AppDatabase`.
- `AppContainer` **crea** los DataSources y los 2 repositorios.
