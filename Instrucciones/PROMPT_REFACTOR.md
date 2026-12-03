# Prompt: Refactor a 2 repositorios + DataSources

La app **Explorador de productos y mercado** ya está implementada según `PROMPT.md` (v1). Ahora hay que hacer un **cambio de arquitectura**:

> **Solo deben existir 2 repositorios conectados a los ViewModels: `ProductoRepository` y `TasaCambioRepository`.**
> Cada uno debe **agrupar varios DataSources**, remotos (Retrofit) y locales (Room).

Reemplacé `DISENO_CLASES.md` por su **versión 2**. Léela completa antes de empezar: es la fuente de verdad. Si algo de `PROMPT.md` contradice este archivo o `DISENO_CLASES.md` v2, mandan estos dos. `DISENO_BD.md` no cambia.

---

## 1. Qué cambia

### 1.1 Crear la capa de DataSources
```
data/remote/datasource/
  ProductoRemoteDataSource.kt      (usa DummyJsonApi)
  PublicacionRemoteDataSource.kt   (usa JsonPlaceholderApi)
  TasaCambioRemoteDataSource.kt    (usa FrankfurterApi)
data/local/datasource/
  ProductoLocalDataSource.kt       (usa ProductoDao + CategoriaDao)
  PublicacionLocalDataSource.kt    (usa PublicacionDao)
  FavoritoLocalDataSource.kt       (usa FavoritoDao)
  TasaCambioLocalDataSource.kt     (usa TasaCambioDao)
```
- Los métodos y atributos son exactamente los de las secciones 6 y 7 de `DISENO_CLASES.md` v2.
- Los DataSources **no** atrapan excepciones, **no** usan `Mappers` y **no** conocen los modelos de `domain`. Solo devuelven DTOs o Entities.
- La regla de "insertar solo las categorías que falten" pasa a `ProductoLocalDataSource.guardarProductos()`.

### 1.2 Fusionar repositorios
- `ProductoRepository` absorbe:
  - lo que hacía `PublicacionRepository`, ahora como `obtenerPublicaciones(productoId)`;
  - lo que hacía `FavoritoRepository`, ahora como `obtenerFavoritos`, `obtenerPreciosGuardados`, `esFavorito`, `agregarFavorito` y `quitarFavorito`.
- La regla `userId = (productoId % 10) + 1` se mueve del ViewModel a `ProductoRepositoryImpl.obtenerPublicaciones()`.
- `ProductoRepositoryImpl` recibe **solo DataSources** por constructor: 2 remotos y 3 locales.
- `TasaCambioRepositoryImpl` recibe **solo** `TasaCambioRemoteDataSource` y `TasaCambioLocalDataSource`. Su lógica de caché diaria no cambia.
- Ningún `RepositoryImpl` debe importar APIs, DAOs ni `RetrofitClient`/`AppDatabase`. Toda la lógica de "API primero → guardar en Room → si falla, leer de Room" sigue en los repositorios, pero ahora a través de los DataSources.

### 1.3 Eliminar
- `PublicacionRepository.kt` y `PublicacionRepositoryImpl.kt`
- `FavoritoRepository.kt` y `FavoritoRepositoryImpl.kt`

### 1.4 Ajustar el resto
- **ViewModels:** los 3 reciben solo `(productoRepo: ProductoRepository, tasaRepo: TasaCambioRepository, conversor: ConversorMoneda)`. Cambia las llamadas a los nuevos nombres de método.
- **`AppContainer`:** crea los 7 DataSources (privados) y expone solo `productoRepository`, `tasaCambioRepository` y `conversorMoneda`. Usa el código de la sección 3 de `DISENO_CLASES.md` v2.
- **`AppViewModelFactory`:** se adapta a los nuevos constructores.

---

## 2. Qué NO cambia

- El comportamiento visible de la app, la UI y la navegación.
- El esquema de Room, las Entities, los DAOs, `AppDatabase` (singleton), `RetrofitClient`, las APIs, los DTOs, `Mappers`, `domain` y `ConversorMoneda`.
- Las decisiones que ya tomaste en v1: `obtenerPreciosGuardados`, `Producto.toEntity()`, el debounce de 400 ms en la búsqueda, la paginación sin internet, el manejo de tasas incompletas, los métodos y StateFlow de apoyo en los ViewModels, `MensajeVacio`, los íconos como vector drawables y la configuración de KSP/AGP.

---

## 3. Reglas de trabajo

1. **No escribas comentarios en el código.**
2. **No hagas commits.** Yo te daré el nombre del commit.
3. Respeta exactamente los nombres de `DISENO_CLASES.md` v2.
4. Ejecuta `./gradlew assembleDebug` y corrige todo hasta que compile sin errores.
5. Entrega un resumen corto con:
   - Los archivos creados, modificados y eliminados.
   - Cualquier decisión que no estuviera definida.

## 4. Criterios de aceptación

- [ ] En `data/repository/` solo quedan `ProductoRepository`, `ProductoRepositoryImpl`, `TasaCambioRepository`, `TasaCambioRepositoryImpl`, `Pagina` y `Mappers`.
- [ ] Ningún archivo referencia `PublicacionRepository` ni `FavoritoRepository`.
- [ ] Los ViewModels solo importan `ProductoRepository`, `TasaCambioRepository`, `ConversorMoneda` y clases de `domain` o `ui`.
- [ ] Los `RepositoryImpl` solo importan DataSources, `Mappers`, `domain`, DTOs y Entities. No importan APIs ni DAOs.
- [ ] Solo los `...RemoteDataSource` usan las APIs y solo los `...LocalDataSource` usan los DAOs.
- [ ] La regla `userId = (productoId % 10) + 1` solo está en `ProductoRepositoryImpl`.
- [ ] La app se comporta igual que antes: catálogo, búsqueda, categorías, orden, monedas, detalle con opiniones, favoritos con total y diferencia de precio, y modo sin internet.
- [ ] `./gradlew assembleDebug` compila.
