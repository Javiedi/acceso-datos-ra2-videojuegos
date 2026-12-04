# Proyecto Acceso a Datos (RA2) — Gestión de Videojuegos

Aplicación en Java con JDBC sobre MariaDB para la gestión de un catálogo de videojuegos y plataformas, aplicando el patrón DAO, mapeo de resultados a objetos de dominio, liberación segura de recursos y control de transacciones.

---

## 5. Estructura de la base de datos

### 5.1 Modelo relacional y tablas
La base de datos organiza la información mediante una relación **1:N** entre `plataformas` y `videojuegos`: una plataforma puede tener asociados múltiples videojuegos, y cada videojuego referencia a una plataforma a través de su clave foránea (`id_plataforma`).

* **Evidencia:** `evidencias/AD-2.e_estructura.png`

### 5.2 Integridad referencial
Se comprueba que la restricción de clave foránea (`FOREIGN KEY`) impide insertar o enlazar un videojuego con un `id_plataforma` inexistente en la tabla `plataformas`, protegiendo la coherencia relacional de los datos.

* **Evidencia:** `evidencias/AD-2.e_integridad.png`

---

## 6. Modificación de datos

### 6.1 Operaciones con `PreparedStatement`
En `VideojuegoDAO` se implementan las operaciones de escritura utilizando `PreparedStatement` con parámetros posicionales (`?`):
* **Inserción (`INSERT`):** da de alta un nuevo videojuego y recupera la clave primaria generada automáticamente (`RETURN_GENERATED_KEYS`).
* **Actualización (`UPDATE`):** modifica campos como el precio y el estado del videojuego identificado por su `id`.
* **Borrado (`DELETE`):** elimina el registro indicado por su `id` cuando ya no es necesario.

El uso de consultas parametrizadas evita la concatenación directa de cadenas SQL, previene inyección SQL y facilita la reutilización de sentencias compiladas.

### 6.2 Pruebas antes y después
Se validan las operaciones de inserción, actualización y borrado contrastando el estado de los datos antes y después de ejecutar cada acción:

* **Inserción:** `evidencias/AD-2.f_insert_antes.png` y `evidencias/AD-2.f_insert_despues.png`
* **Actualización:** `evidencias/AD-2.f_update_antes.png` y `evidencias/AD-2.f_update_despues.png`
* **Borrado:** `evidencias/AD-2.f_delete_antes.png` y `evidencias/AD-2.f_delete_despues.png`

---

## 7. Objetos para los resultados

### 7.1 Clases modelo y método de mapeo
Los registros devueltos por las consultas SQL se transforman en objetos del dominio (`Videojuego` y `Plataforma`) mediante un método auxiliar de mapeo en el DAO (por ejemplo, `mapearVideojuego(ResultSet)`), manteniendo separada la capa de acceso a datos de la representación en memoria.

### 7.2 Correspondencia entre columnas SQL y atributos Java

| Columna SQL (`videojuegos`) | Tipo SQL | Atributo Java (`Videojuego`) | Tipo Java |
| :--- | :--- | :--- | :--- |
| `id` | `INT` (PK, AUTO_INCREMENT) | `id` | `int` / `Integer` |
| `titulo` | `VARCHAR` | `titulo` | `String` |
| `genero` | `VARCHAR` | `genero` | `String` |
| `precio` | `DECIMAL` | `precio` | `double` / `BigDecimal` |
| `estado` | `VARCHAR` | `estado` | `String` |
| `id_plataforma` | `INT` (FK -> `plataformas.id`) | `idPlataforma` | `int` / `Integer` |

---

## 8. Consultas

### 8.1 Consultas implementadas en el DAO
En `VideojuegoDAO` se incluyen consultas de lectura para distintos casos de uso:
* **Consulta general:** recupera todos los videojuegos registrados.
* **Consulta filtrada con parámetro (`?`):** filtra los videojuegos según un criterio como el género (por ejemplo, `'RPG'`).
* **Consulta con `JOIN`:** combina `videojuegos` y `plataformas` (`INNER JOIN` / `JOIN`) para mostrar el nombre de la plataforma junto con los datos del videojuego.

### 8.2 Ejecución y resultados
Al ejecutar las consultas desde la aplicación Java, se obtienen y muestran por consola los registros filtrados y el listado enriquecido con la plataforma correspondiente.

* **Evidencia:** `evidencias/AD-2.h_consultas.png`

---

## 9. Liberación de recursos

### 9.1 `try-with-resources` y comprobación de cierre
Las operaciones JDBC emplean bloques `try-with-resources` para garantizar que `ResultSet`, `PreparedStatement` y `Connection` se cierren automáticamente al finalizar el bloque, incluso si se produce una excepción. Mediante la comprobación de estado (`isClosed()`), se verifica que los recursos quedan cerrados al salir del `try`.

* **Evidencia:** `evidencias/AD-2.i_cierre.png`

### 9.2 Impacto técnico en concurrencia
Las interfaces JDBC heredan de `AutoCloseable`, lo que permite que `try-with-resources` cierre los objetos en **orden inverso** a su declaración (`ResultSet` -> `PreparedStatement` -> `Connection`). En un escenario con 2.000 usuarios concurrentes, no liberar conexiones y cursores provoca agotamiento del pool de conexiones o de descriptores y sockets del sistema operativo, bloqueos y caídas del servicio por fugas de recursos.

---

## 10. Transacciones

### 10.1 Método transaccional (`commit` y `rollback`)
En `VideojuegoDAO` (`registrarYReservarTransaccion`) se desactiva temporalmente el autocompletado (`conn.setAutoCommit(false)`) para agrupar varias operaciones dependientes en una única unidad lógica. Si todas las sentencias se completan sin error, se confirma con `conn.commit()`; si ocurre cualquier excepción, se revierte todo con `conn.rollback()`. En el bloque `finally` se restaura `setAutoCommit(true)` antes de cerrar la conexión.

### 10.2 Pruebas de éxito y fallo
* **Escenario con éxito (`COMMIT`):** se realizan las operaciones previstas y ambos cambios quedan persistidos en la base de datos.
  * **Evidencia:** `evidencias/AD-2.j_commit.png`
* **Escenario con fallo simulado (`ROLLBACK`):** al forzarse un error durante la secuencia, se ejecuta el `rollback` y ninguna de las modificaciones parciales queda guardada.
  * **Evidencia:** `evidencias/AD-2.j_rollback.png`

### 10.3 Importancia del `rollback`
El `rollback` es esencial para mantener la atomicidad y consistencia de los datos cuando una operación compuesta falla a mitad de camino. Sin él, quedarían cambios parciales o huérfanos en la base de datos (como un alta sin su actualización o reserva asociada), corrompiendo el estado del sistema.
