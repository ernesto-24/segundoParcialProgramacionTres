# Prompt: Implementación de "Explorador de productos y mercado"

Implementa **por completo** una app Android nativa en **Kotlin + Jetpack Compose** llamada **Explorador de productos y mercado**. Junto a este archivo hay dos más que forman parte del encargo y debes seguir al pie de la letra:

- `DISENO_CLASES.md`: diagrama de clases (paquetes, clases, atributos, métodos y relaciones).
- `DISENO_BD.md`: diseño de la base de datos local en Room.

Lee los tres archivos completos antes de escribir código.

---

## 1. Qué hace la app

La app muestra un catálogo de productos con sus precios convertidos a la moneda que elija el usuario (USD, EUR o BOB). Cada producto tiene "opiniones de la comunidad", y el usuario puede guardar favoritos en el dispositivo.

Usa tres APIs públicas (no necesitan API key):

| API | Base URL | Uso |
|---|---|---|
| DummyJSON | `https://dummyjson.com/` | Productos y categorías |
| Frankfurter | `https://api.frankfurter.dev/v2/` | Tasas de cambio USD → EUR y BOB |
| JSONPlaceholder | `https://jsonplaceholder.typicode.com/` | Publicaciones, que se muestran como opiniones |

### Endpoints

**DummyJSON**
- `GET products?limit={limit}&skip={skip}` → `{ products: [...], total, skip, limit }`
- `GET products/{id}` → un producto
- `GET products/search?q={texto}` → mismo formato que el listado
- `GET products/categories` → `[{ slug, name, url }]`
- `GET products/category/{slug}` → mismo formato que el listado

**Frankfurter**
- `GET rates?base=USD&quotes=EUR,BOB` → `[{ "date": "2026-12-03", "base": "USD", "quote": "BOB", "rate": 11.9447 }, { ..., "quote": "EUR", "rate": 0.92 }]`
- La respuesta es una **lista**, no un objeto.

**JSONPlaceholder**
- `GET posts?userId={userId}` → `[{ userId, id, title, body }]`

---

## 2. Lógica de negocio (obligatoria)

### 2.1 Precios
- Todos los precios de DummyJSON vienen en USD.
- **Precio final USD** = `precioUsd × (1 − descuento / 100)`. Esto es `Producto.precioFinalUsd()`.
- **Precio mostrado** = `ConversorMoneda.convertir(precioFinalUsd, monedaSeleccionada, tasas)`.
  - Si la moneda es USD, la tasa es 1.0.
  - Si es EUR o BOB, se usa la tasa guardada para esa moneda.
- Redondea a 2 decimales al mostrar, con este formato: `$ 12.34`, `€ 11.35`, `Bs 147.39`.

### 2.2 Tasas de cambio (`TasaCambioRepositoryImpl`)
1. Toma `hoy = LocalDate.now().toString()` (`yyyy-MM-dd`).
2. Si `tasaCambioDao.obtenerPorFecha(hoy)` devuelve datos, úsalos y **no llames a la API**.
3. Si no hay datos de hoy, llama a Frankfurter y guarda las tasas con `fecha = hoy`. `fecha` es la **fecha local de la consulta**, no el campo `date` de la API.
4. Si la API falla, usa `tasaCambioDao.obtenerTodas()`, que devuelve las últimas tasas guardadas.
5. Si tampoco hay nada guardado, devuelve `Result.failure`. En ese caso el ViewModel fija la moneda en USD, desactiva EUR/BOB y muestra el aviso "Tasas no disponibles, se muestran precios en USD".

### 2.3 Catálogo (`ProductoRepositoryImpl` + `CatalogoViewModel`)
- **Paginación:** el modo "Todas" (sin búsqueda ni categoría) carga los productos de 30 en 30 con `limit/skip`. Al final de la lista hay un botón "Cargar más" que desaparece cuando ya se cargaron `total` productos.
- **Búsqueda:** llama a `products/search`. Elegir una categoría limpia la búsqueda y escribir una búsqueda limpia la categoría, porque DummyJSON no permite combinarlas.
- **Categorías:** se muestran como chips horizontales; el primero es "Todas". Elegir una carga `products/category/{slug}`.
- **Orden:** se aplica en memoria sobre la lista ya cargada con `CriterioOrden` (`PRECIO_ASC`, `PRECIO_DESC`, `RATING_DESC`). Por defecto no hay orden y se respeta el de la API.
- **Caché:** cada respuesta exitosa de productos se guarda en Room con `upsertTodos`. Antes de guardarla, verifica que su categoría exista en `categorias` (ver `DISENO_BD.md`).
- **Sin internet:** si la API falla, devuelve lo que haya en Room (`obtenerTodos`, `buscar` o `obtenerPorCategoria`, según el modo). Si Room también está vacío, devuelve `Result.failure`.

### 2.4 Detalle (`DetalleProductoViewModel`)
- Recibe el `id` desde la navegación y llama a `cargarDetalle(id)`.
- Arma un `DetalleProducto` con el producto, sus publicaciones y si es favorito.
- Muestra el precio final en **las 3 monedas** a la vez. Si tiene descuento, muestra también el precio original tachado y el ahorro.
- **Opiniones de la comunidad:** pide las publicaciones con `userId = (producto.id % 10) + 1`. El repositorio las guarda en Room y, si la API falla, las lee de Room.
- Si fallan las publicaciones, el producto se muestra igual y la sección dice "No se pudieron cargar las opiniones".

### 2.5 Favoritos (`FavoritoRepositoryImpl` + `FavoritosViewModel`)
- `agregar(producto)`: primero hace upsert del producto (y su categoría) en Room y luego inserta el favorito con `precioUsdGuardado = producto.precioFinalUsd()` y `fechaAgregado = System.currentTimeMillis()`.
- `quitar(id)`: borra el favorito, pero no el producto.
- `obtenerFavoritos()`: es un `Flow`, así que la lista se actualiza sola al agregar o quitar.
- En el catálogo y en el detalle, el corazón se puede marcar y desmarcar.
- La pantalla de favoritos tiene su propio selector de moneda, que arranca con la moneda que venía del catálogo (argumento de navegación). Muestra el **total** de los favoritos en esa moneda y, si el precio cambió desde que se guardó, la diferencia con el precio guardado.
- Si no hay favoritos, muestra "Aún no tienes favoritos".

---

## 3. Arquitectura y reglas técnicas

- **MVVM estricto**:
  - La vista (Composable) solo habla con su ViewModel.
  - El ViewModel solo usa **interfaces** de repositorio y `ConversorMoneda`.
  - Las implementaciones de los repositorios son las únicas que tocan Retrofit y Room.
- **SOLID**:
  - Un repositorio por tema.
  - Los ViewModels dependen de interfaces, no de `...Impl`.
  - Toda conversión DTO ↔ Entity ↔ modelo está en `Mappers`.
  - Toda conversión de moneda está en `ConversorMoneda`.
- **Inyección manual (sin Hilt ni Koin)**:
  - `ExploradorApp : Application` crea un `AppContainer`.
  - `AppViewModelFactory` recibe el `AppContainer` y crea los ViewModels.
- **Retrofit**: `RetrofitClient` es un `object` con las 3 APIs, cada una con su base URL y `GsonConverterFactory`. Comparten un solo `OkHttpClient` con `HttpLoggingInterceptor` (nivel BODY solo en debug).
- **Room con singleton**: `AppDatabase.getInstance(context)` usa `@Volatile` + `synchronized` en el `companion object`. Usa `version = 1`, `exportSchema = false` y `fallbackToDestructiveMigration()`.
- **Asincronía**:
  - Corrutinas en `viewModelScope`.
  - Los métodos de Retrofit y de los DAO son `suspend`, salvo los que devuelven `Flow`.
  - Los ViewModels exponen `StateFlow`.
  - Las vistas usan `collectAsStateWithLifecycle()`.
- **Estado**: usa `UiState<T>` (`Loading`, `Success`, `Error`) tal como está en `DISENO_CLASES.md`. Puedes agregar `StateFlow` privados o de apoyo a la UI (texto de búsqueda, categoría seleccionada, categorías, criterio, ids de favoritos, `hayMas`), pero **no agregues clases fuera del diseño**. Las únicas excepciones son las de la sección 5.
- **Errores**: atrapa excepciones de red (`IOException`, `HttpException`) en los repositorios y devuélvelas como `Result.failure`. Nunca dejes que la app se cierre por falta de internet.

### Dependencias
Primero revisa `libs.versions.toml` y `build.gradle.kts`. Elige versiones compatibles con el AGP y el Kotlin del proyecto (sobre todo el plugin **KSP**, que debe coincidir con la versión de Kotlin). Solo puedes agregar:
- Retrofit + converter-gson, OkHttp logging-interceptor
- Room (runtime, ktx, compiler con KSP)
- Navigation Compose
- lifecycle-viewmodel-compose y lifecycle-runtime-compose
- Coil (`coil-compose`) para las imágenes
- Coroutines (si no vienen ya)

Agrega `<uses-permission android:name="android.permission.INTERNET" />` y registra `android:name=".ExploradorApp"` en el manifest.

---

## 4. Interfaz (simple, pero cuidada)

Usa Material 3 con el tema del proyecto. Todos los textos en español. No hacen falta animaciones ni pantallas extra.

**Navegación** (`AppNavigation` con `NavHost`):
- `catalogo` (inicio)
- `detalle/{id}`
- `favoritos/{moneda}`

**CatalogoScreen**
- `TopAppBar` con el título "Explorador de productos" y un ícono de corazón que lleva a favoritos.
- Debajo:
  - Selector de moneda (`SingleChoiceSegmentedButtonRow`: USD | EUR | BOB).
  - Campo de búsqueda con ícono.
  - `LazyRow` con los chips de categorías.
  - Menú desplegable "Ordenar por".
- `LazyColumn` de `ProductoCard`. Cada tarjeta lleva:
  - Imagen (Coil, 72 dp, esquinas redondeadas).
  - Título.
  - Categoría.
  - ⭐ rating.
  - Precio final en la moneda elegida.
  - Badge "-X%" si tiene descuento.
  - Botón de corazón.
- Tocar una tarjeta abre el detalle. Al final de la lista va el botón "Cargar más".

**DetalleProductoScreen**
- `TopAppBar` con flecha de volver y el corazón.
- Imagen grande, título, categoría, rating, stock y descripción.
- Tarjeta de precios con USD, EUR y BOB. Si hay descuento, el precio original tachado y "Ahorras …".
- Sección "Opiniones de la comunidad": tarjetas con el título en negrita y el contenido.

**FavoritosScreen**
- `TopAppBar` con flecha de volver y el selector de moneda.
- Lista de favoritos (misma tarjeta, con botón para quitar).
- Barra inferior fija con "Total: …".

**Estados comunes**
- `Loading`: `CircularProgressIndicator` centrado.
- `Error`: mensaje y botón "Reintentar".
- Lista vacía: mensaje centrado.

---

## 5. Estructura de paquetes

Usa el paquete base que ya tiene el proyecto (`<base>`):

```
<base>/
├── ExploradorApp.kt
├── MainActivity.kt
├── di/AppContainer.kt
├── domain/
│   ├── model/  (Producto, Categoria, DetalleProducto, Publicacion, TasaCambio, Moneda, CriterioOrden)
│   └── ConversorMoneda.kt
├── data/
│   ├── remote/
│   │   ├── RetrofitClient.kt
│   │   ├── api/  (DummyJsonApi, FrankfurterApi, JsonPlaceholderApi)
│   │   └── dto/  (ProductsResponseDto, ProductDto, CategoryDto, RateDto, PostDto)
│   ├── local/
│   │   ├── AppDatabase.kt
│   │   ├── dao/     (CategoriaDao, ProductoDao, FavoritoDao, TasaCambioDao, PublicacionDao)
│   │   └── entity/  (CategoriaEntity, ProductoEntity, FavoritoEntity, TasaCambioEntity, PublicacionEntity)
│   └── repository/  (4 interfaces, 4 implementaciones, Mappers.kt)
└── ui/
    ├── navigation/AppNavigation.kt
    ├── viewmodel/  (CatalogoViewModel, DetalleProductoViewModel, FavoritosViewModel, UiState, AppViewModelFactory)
    ├── screens/    (CatalogoScreen, DetalleProductoScreen, FavoritosScreen)
    ├── components/ (ProductoCard, SelectorMoneda, PantallaCargando, PantallaError, FormatoPrecio)
    └── theme/      (el que ya existe)
```

Las únicas clases o archivos que puedes agregar fuera del diagrama son: `ExploradorApp`, `MainActivity`, `AppNavigation`, los Composables de `ui/components` y el tema.

---

## 6. Reglas de trabajo

1. **No escribas comentarios en el código.**
2. **No hagas commits.** Yo te indicaré el nombre del commit cuando corresponda.
3. Respeta exactamente los nombres de clases, métodos, tablas y columnas de `DISENO_CLASES.md` y `DISENO_BD.md`.
4. Al terminar, ejecuta `./gradlew assembleDebug` y corrige todos los errores hasta que compile.
5. Entrega un resumen corto con:
   - Los archivos creados o modificados.
   - Las dependencias agregadas, con sus versiones.
   - Cualquier decisión que no estuviera definida en estos documentos.

## 7. Criterios de aceptación

- [ ] El catálogo carga, pagina, busca, filtra por categoría y ordena.
- [ ] Cambiar la moneda actualiza al instante todos los precios visibles.
- [ ] Las tasas se piden a la API como máximo una vez por día.
- [ ] El detalle muestra los precios en las 3 monedas y las opiniones de la comunidad.
- [ ] Los favoritos se guardan en Room, siguen ahí al reiniciar la app y muestran el total en la moneda elegida.
- [ ] Sin internet, la app muestra los datos guardados en Room o un error con "Reintentar", sin cerrarse.
- [ ] `AppDatabase` es singleton y `RetrofitClient` es un `object`.
- [ ] Ningún ViewModel importa clases de `data.remote`, `data.local` ni ninguna `...Impl`.
- [ ] El proyecto compila con `./gradlew assembleDebug`.
