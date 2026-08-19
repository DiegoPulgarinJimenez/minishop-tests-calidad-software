# MiniShop

Aplicación de ejemplo en Java que combina dos módulos sencillos e independientes:

- **`auth`**: validador de contraseñas (reglas de seguridad básicas, resultado booleano).
- **`cart`**: carrito de compras con validación de stock y códigos de descuento.

- **`web`**: interfaz web sencilla (una sola página HTML) que consume ambos
  módulos vía una pequeña API REST, para mostrar la app funcionando en el
  navegador durante la exposición.

Pensada para exponer de forma didáctica: pruebas unitarias con JUnit 5 usando el
patrón **AAA (Arrange, Act, Assert)**, y pruebas de **performance** separadas.

## Requisitos

- **Solo necesitas JDK 17 o superior instalado.** No necesitas instalar
  Gradle: el proyecto ya incluye el *Gradle Wrapper* (`gradlew`, `gradlew.bat`
  y la carpeta `gradle/wrapper/`), que descarga automáticamente la versión
  correcta de Gradle (8.10) la primera vez que lo uses.

  Para verificar que tienes Java instalado:
  ```powershell
  java -version
  ```
  Si no lo tienes, descárgalo de https://adoptium.net (elige la versión 17 o 21, "JDK").

## Comandos principales

**Windows (PowerShell o CMD), parado en la raíz del proyecto:**
```powershell
# Levantar la interfaz web (recomendado para la exposición)
.\gradlew.bat runWeb
# Luego abre http://localhost:8080 en el navegador

# Ejecutar la demo por consola del validador y el carrito
.\gradlew.bat run

# Compilar
.\gradlew.bat build

# Correr SOLO los tests unitarios (excluye performance)
.\gradlew.bat test

# Correr SOLO los tests de performance
.\gradlew.bat performanceTest
```

**Linux / Mac:**
```bash
# La primera vez, dale permisos de ejecución al script
chmod +x gradlew

./gradlew runWeb   # abre http://localhost:8080
./gradlew run
./gradlew build
./gradlew test
./gradlew performanceTest
```

### ¿Qué hace `./gradlew run`?

Ejecuta la clase `Main`, que imprime en consola una demo de los dos módulos:
valida varias contraseñas de ejemplo (mostrando cuáles son válidas y cuáles
no, y por qué), y arma un carrito de compras aplicando un descuento,
mostrando subtotal, descuento, total, y el manejo de stock insuficiente.
Es la forma más rápida de mostrar la app "funcionando" en una exposición,
sin depender de leer los tests.

## Módulo web (`runWeb`)

Un servidor HTTP embebido (usa `com.sun.net.httpserver`, incluido en el JDK;
**no agrega ninguna dependencia nueva** al proyecto) que expone una pequeña
API REST y sirve una página HTML de una sola pieza.

```
src/main/java/com/minishop/web/WebApp.java   → servidor + API REST
src/main/resources/static/index.html         → interfaz (HTML+CSS+JS en un solo archivo)
```

**Endpoints:**

| Método | Ruta                     | Qué hace                                  |
|--------|--------------------------|--------------------------------------------|
| GET    | `/`                      | Sirve la página                            |
| GET    | `/api/products`          | Lista los productos y su stock             |
| POST   | `/api/validate-password` | Valida una contraseña (`password=...`)     |
| GET    | `/api/cart`              | Estado actual del carrito                  |
| POST   | `/api/cart/add`          | Agrega producto (`productId`, `quantity`)  |
| POST   | `/api/cart/remove`       | Quita producto (`productId`, `quantity`)   |
| POST   | `/api/cart/discount`     | Aplica un código (`code`)                  |
| POST   | `/api/cart/checkout`     | Finaliza la compra                         |
| POST   | `/api/reset`             | Reinicia productos y carrito al estado inicial (útil para repetir la demo) |

La lógica de negocio real vive en `PasswordValidator` y `ShoppingCart`
(las mismas clases que ya tienen sus tests unitarios); el servidor solo
las conecta con el navegador. Es una buena forma de mostrarle a la audiencia
que la interfaz web y los tests están validando exactamente el mismo código.

La primera ejecución tardará un poco más porque `gradlew`/`gradlew.bat`
descargan Gradle 8.10 automáticamente. Las siguientes serán más rápidas.

Después de correr los tests, abre el reporte HTML en tu navegador:
`build/reports/tests/test/index.html` (o `build/reports/tests/performanceTest/index.html`).

## Estructura del proyecto

```
.
├── build.gradle.kts
├── settings.gradle.kts
└── src
    ├── main
    │   ├── java/com/minishop
    │   │   ├── Main.java
    │   │   ├── auth/
    │   │   │   └── PasswordValidator.java
    │   │   ├── cart/
    │   │   │   ├── Product.java
    │   │   │   ├── CartItem.java
    │   │   │   ├── ShoppingCart.java
    │   │   │   └── InsufficientStockException.java
    │   │   └── web/
    │   │       └── WebApp.java
    │   └── resources/static
    │       └── index.html
    └── test/java/com/minishop
        ├── auth/
        │   └── PasswordValidatorTest.java
        ├── cart/
        │   └── ShoppingCartTest.java
        └── performance/
            ├── PasswordValidatorPerformanceTest.java
            └── ShoppingCartPerformanceTest.java
```

## Reglas de negocio

### PasswordValidator
Una contraseña es válida si:
- Tiene 8 o más caracteres
- Contiene al menos una mayúscula
- Contiene al menos un dígito
- Contiene al menos un carácter especial
- No contiene espacios en blanco

### ShoppingCart
- Cada `Product` tiene su propio stock. Al agregarlo al carrito, el stock se
  reduce; al quitarlo, se restaura.
- Si se intenta agregar más cantidad de la disponible, lanza
  `InsufficientStockException`.
- Se pueden aplicar códigos de descuento predefinidos: `SAVE10` (10%),
  `SAVE20` (20%), `WELCOME5` (5%).
- `checkout()` vacía el carrito y limpia el descuento; lanza excepción si el
  carrito está vacío.

## Sobre los tests de performance

Están marcados con `@Tag("performance")` y **excluidos** de la tarea `test`
normal, para que la suite de tests unitarios se mantenga rápida. Se ejecutan
aparte con `./gradlew performanceTest` y usan:

- `assertTimeout(...)` de JUnit 5 para afirmar que una operación masiva
  (100,000 validaciones de contraseña / 10,000 productos en el carrito)
  termina dentro de un límite de tiempo razonable.
- Mediciones manuales con `System.nanoTime()` para imprimir métricas de
  rendimiento (tiempo total, promedio por operación) que puedes mostrar en
  la exposición.
