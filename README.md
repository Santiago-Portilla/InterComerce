# InterCommerce App

Aplicación móvil Android nativa desarrollada en Kotlin como MVP de E-commerce para la prueba técnica de Interrapidísimo. El proyecto implementa catálogo de productos, detalle de producto, carrito persistente, consumo de API remota, cache local y una estrategia offline-first para operar de forma resiliente ante fallos de conectividad.

## Tabla de contenido

- [Descripción general](#descripción-general)
- [Funcionalidades implementadas](#funcionalidades-implementadas)
- [Stack técnico](#stack-técnico)
- [Arquitectura](#arquitectura)
- [Estrategia offline-first](#estrategia-offline-first)
- [Persistencia local](#persistencia-local)
- [Manejo de configuración sensible](#manejo-de-configuración-sensible)
- [API utilizada](#api-utilizada)
- [Ejecución del proyecto](#ejecución-del-proyecto)
- [Ejecución de pruebas](#ejecución-de-pruebas)
- [Generación del APK](#generación-del-apk)
- [Preguntas de profundidad técnica](#preguntas-de-profundidad-técnica)
- [Supuestos y limitaciones](#supuestos-y-limitaciones)

## Descripción general

InterCommerce es una aplicación Android nativa de comercio electrónico construida con Jetpack Compose. La app consume productos desde DummyJSON, permite consultar el catálogo, realizar búsquedas, abrir el detalle de un producto y agregar productos a un carrito persistente.

El objetivo principal del desarrollo es demostrar una implementación mantenible, escalable y resiliente usando Clean Architecture, persistencia local con Room, manejo reactivo de estado con StateFlow, inyección de dependencias con Hilt y pruebas unitarias sobre la lógica de negocio.

## Funcionalidades implementadas

### Catálogo móvil

- Visualización de productos en grid con `LazyVerticalGrid`.
- Diseño inspirado en el mockup inicial de InterCommerce.
- Carga progresiva con skeleton/shimmer.
- Scroll infinito mediante lógica personalizada con corrutinas.
- Búsqueda de productos contra el endpoint oficial de DummyJSON.
- Banner visual cuando no hay conexión.
- Fallback automático a productos cacheados localmente.

### Detalle de producto

- Navegación con Navigation Compose usando destinos tipados.
- Imagen principal del producto con Coil.
- Estados de carga, error y contenido.
- Visualización de título, descripción, precio, rating, stock, categoría y descuento.
- Botón de agregar al carrito con feedback háptico.

### Carrito de compras

- Persistencia local obligatoria con Room.
- El carrito sobrevive al cierre completo de la aplicación.
- Incremento y decremento de cantidades.
- Eliminación individual de productos.
- Vaciar carrito completo.
- Cálculo de subtotal, descuentos, IVA del 19 % y total final en la capa Domain.
- Estado reactivo con `StateFlow` y `ViewModel`.

## Stack técnico

- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Arquitectura:** Clean Architecture
- **Patrón de organización:** Package by feature/layer
- **Estado:** ViewModel + StateFlow
- **Navegación:** Navigation Compose con rutas tipadas
- **DI:** Hilt
- **Networking:** Retrofit + OkHttp + Logging Interceptor
- **Imágenes:** Coil
- **Persistencia:** Room Database sobre SQLite
- **Concurrencia:** Kotlin Coroutines
- **Pruebas:** JUnit, MockK, Truth, Turbine y kotlinx-coroutines-test

## Arquitectura

El proyecto está dividido en tres capas principales:

```text
app/src/main/java/com/portosdev/intercomerce/
├── core/
│   └── network/
├── data/
│   ├── local/
│   │   ├── converter/
│   │   ├── dao/
│   │   ├── database/
│   │   └── entity/
│   ├── mapper/
│   ├── remote/
│   │   ├── api/
│   │   └── dto/
│   └── repository/
├── di/
├── domain/
│   ├── model/
│   ├── repository/
│   ├── usecase/
│   │   ├── cart/
│   │   └── product/
│   └── util/
└── presentation/
    ├── navigation/
    ├── screen/
    │   ├── cart/
    │   ├── catalog/
    │   └── detail/
    └── ui/theme/
```

### Capa Data

Contiene las implementaciones concretas de acceso a datos:

- Servicios remotos con Retrofit.
- DTOs provenientes de DummyJSON.
- DAOs de Room.
- Entidades locales.
- Repositorios concretos.
- Mappers entre DTO, Entity y modelos de dominio.

La capa Data es la responsable de decidir si entrega información desde red o desde base local cuando ocurre un error de conectividad.

### Capa Domain

Contiene la lógica pura de negocio:

- Modelos inmutables.
- Interfaces de repositorio.
- Casos de uso.
- Validaciones de negocio.
- Cálculo de totales, impuestos y descuentos.

Esta capa no depende de Android, Retrofit, Room ni Compose. Esto facilita las pruebas unitarias y el reemplazo de implementaciones externas.

### Capa Presentation

Contiene la interfaz declarativa y el manejo de estado operacional:

- Pantallas Compose.
- ViewModels.
- Estados UI.
- Eventos de usuario.
- Navegación.

La UI no consume Retrofit ni Room directamente; se comunica con los casos de uso del Domain.

## Estrategia offline-first

La aplicación implementa una estrategia offline-first básica para el catálogo y el detalle de producto:

1. La app intenta consultar primero la API remota de DummyJSON.
2. Si la respuesta es exitosa, los productos se transforman a entidades locales y se guardan en Room.
3. La UI recibe los datos actualizados desde el repositorio.
4. Si ocurre un fallo de red, timeout, error HTTP o excepción de parseo, el repositorio consulta Room.
5. Si existen datos locales, se muestran inmediatamente al usuario.
6. Si no existen datos locales, se expone el error para que la UI pueda mostrar un estado controlado.

Esta estrategia permite que el catálogo degrade de manera elegante en escenarios de conectividad inestable.

## Persistencia local

Se utiliza Room Database sobre SQLite por las siguientes razones:

- Es una solución oficial y ampliamente adoptada en Android.
- Permite modelar datos estructurados mediante entidades y DAOs.
- Facilita consultas reactivas con `Flow`.
- Soporta migraciones versionadas.
- Es adecuada para persistir catálogo y carrito de compras.
- Evita depender de soluciones simples clave-valor que no son apropiadas para datos transaccionales.

Tablas principales:

```text
products
cart_items
```

El carrito se almacena completamente en SQLite mediante Room, por lo que sobrevive a cierres de aplicación, reinicios del sistema y purgas de memoria del sistema operativo.

## Manejo de configuración sensible

La URL base de la API no está quemada directamente como valor rígido dentro del código fuente de Kotlin. Se inyecta en `BuildConfig.BASE_URL` desde Gradle.

El proyecto permite leer la configuración desde:

1. Propiedades de Gradle.
2. Variables de entorno.
3. `local.properties`.
4. Archivo `.env` local.
5. Valor por defecto seguro para DummyJSON.

Ejemplo de `.env` local:

```env
DUMMY_JSON_BASE_URL=https://dummyjson.com/
```

El archivo `.env` y `local.properties` no deben subirse al repositorio. Para documentar la configuración esperada se puede incluir un archivo `.env.example` o `local.properties.example`.

Ejemplo recomendado:

```env
DUMMY_JSON_BASE_URL=https://dummyjson.com/
```

## API utilizada

La aplicación consume exclusivamente la API pública de DummyJSON:

```text
Listado y paginación:
https://dummyjson.com/products?limit=10&skip=0

Búsqueda:
https://dummyjson.com/products/search?q={query}

Detalle:
https://dummyjson.com/products/{id}
```

## Ejecución del proyecto

### Requisitos previos

- Android Studio actualizado.
- JDK 17.
- Android SDK instalado.
- Conexión a internet para descargar dependencias Gradle y consultar DummyJSON.

### Pasos

1. Clonar el repositorio:

```bash
git clone <URL_DEL_REPOSITORIO>
cd InterComerce
```

2. Crear el archivo `.env` en la raíz del proyecto, tomando como base `.env.example` si existe:

```bash
cp .env.example .env
```

3. Validar que el archivo `.env` tenga:

```env
DUMMY_JSON_BASE_URL=https://dummyjson.com/
```

4. Sincronizar el proyecto desde Android Studio.

5. Compilar el proyecto:

```bash
./gradlew clean
./gradlew assembleDebug
```

En Windows:

```powershell
.\gradlew clean
.\gradlew assembleDebug
```

6. Ejecutar la app desde Android Studio en un emulador o dispositivo físico.

## Ejecución de pruebas

Para correr toda la suite de pruebas unitarias:

```bash
./gradlew test
```

Para correr específicamente las pruebas unitarias del módulo app:

```bash
./gradlew :app:testDebugUnitTest
```

Las pruebas cubren principalmente casos de uso de Domain, incluyendo:

- Cálculo de totales del carrito.
- Validaciones de parámetros.
- Búsqueda de productos.
- Obtención de productos paginados.
- Obtención de detalle por ID.
- Mutaciones básicas del carrito.

## Generación del APK

Para generar el APK debug:

```bash
./gradlew assembleDebug
```

El archivo generado queda en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Ese APK puede instalarse directamente en un dispositivo Android para revisión física.

## Preguntas de profundidad técnica

### 1. ¿Cómo la inversión de dependencia facilitaría cambiar Room por ObjectBox sin modificar la UI?

La inversión de dependencia permite que las capas superiores dependan de abstracciones y no de implementaciones concretas. En este proyecto, la capa Domain define interfaces como `ProductRepository` y `CartRepository`. La capa Presentation consume casos de uso, y estos casos de uso dependen de dichas interfaces.

Room está ubicado únicamente en la capa Data, mediante DAOs, entidades locales y repositorios concretos. Si en el futuro se decide migrar de SQLite/Room a ObjectBox, la UI no tendría que modificarse porque no conoce la existencia de Room. Solo sería necesario crear una nueva implementación en Data que cumpla los contratos definidos en Domain.

La estructura sería:

```text
Presentation -> UseCases -> Repository interfaces -> Repository implementation
```

Mientras la nueva implementación respete los mismos métodos y modelos de dominio, Compose, ViewModels y UseCases permanecen intactos.

### 2. ¿Cómo gestionar la sincronización offline para evitar conflictos si el usuario modifica el carrito sin internet?

Para evitar conflictos de concurrencia o sobrescritura, el carrito debe tratarse como información local prioritaria del usuario. En una arquitectura offline-first, cada operación del carrito puede registrarse como una acción local pendiente de sincronización.

Una estrategia robusta sería:

- Guardar cada cambio local con timestamp, tipo de operación y estado de sincronización.
- Usar identificadores estables por producto.
- Aplicar una política de resolución de conflictos, por ejemplo, local-wins para el carrito del usuario.
- Sincronizar cuando vuelva la conexión mediante WorkManager.
- Enviar operaciones incrementales al backend, no sobrescribir todo el carrito remoto sin validación.
- Usar campos como `updatedAt`, versión o ETag si el backend los soporta.

En este MVP, el carrito se mantiene localmente con Room. Como DummyJSON no ofrece un backend transaccional real para persistir carritos de usuario, no se implementa sincronización remota; sin embargo, la estructura por repositorios y casos de uso permite agregarla posteriormente sin modificar la UI.

### 3. ¿Qué estrategias de cifrado y profiling usaría para SQLite/ObjectBox?

Si la base local almacenara información sensible del negocio o del usuario, se deberían aplicar medidas adicionales:

- Cifrado de base de datos con SQLCipher para SQLite/Room.
- Almacenamiento seguro de claves usando Android Keystore.
- Rotación de claves cuando aplique.
- Evitar registrar información sensible en logs.
- Deshabilitar logs sensibles en builds release.
- Ofuscar el código con R8/ProGuard.
- Evaluar cifrado a nivel de campo para datos especialmente críticos.

Para inspeccionar rendimiento y consultas se usarían herramientas de Android Studio Profiler:

- **Database Inspector:** revisión de tablas, queries y datos almacenados localmente.
- **CPU Profiler:** análisis de operaciones costosas, bloqueos o trabajo excesivo en main thread.
- **Memory Profiler:** detección de fugas o consumo elevado de memoria.
- **Network Inspector:** validación de requests, tiempos de respuesta y payloads.

## Supuestos y limitaciones

- La API usada es DummyJSON, por lo que no existe autenticación ni backend real de usuario.
- El carrito es persistente localmente, pero no se sincroniza con servidor remoto porque DummyJSON no ofrece un flujo transaccional real para carritos personalizados de usuario.
- La paginación se implementa con lógica personalizada basada en `limit` y `skip`.
- La aplicación genera APK debug para entrega técnica.
- La configuración local como `.env` y `local.properties` debe permanecer fuera del repositorio.
- Se usa Retrofit con Gson Converter para consumo de API. La dependencia de Kotlinx Serialization está disponible en el proyecto, pero el converter activo para Retrofit es Gson.
- `android.disallowKotlinSourceSets=false` se mantiene en `gradle.properties` como compatibilidad temporal con AGP 9, Kotlin integrado y fuentes generadas por KSP.

## Comandos útiles

```bash
# Limpiar y compilar
./gradlew clean assembleDebug

# Ejecutar pruebas
./gradlew test

# Ejecutar pruebas unitarias del módulo app
./gradlew :app:testDebugUnitTest

# Ver estado de Git
git status
```

## Convención de commits sugerida

Se recomienda usar Conventional Commits:

```text
feat: implement product catalog
feat: add persistent cart with room
fix: resolve cart back navigation
test: add domain unit tests
docs: add project readme
chore: configure gradle and gitignore
```
