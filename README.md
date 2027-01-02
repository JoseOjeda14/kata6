# Kata 6 - Ingeniería del Software II

En esta sexta kata he trabajado la **persistencia con SQLite** en Java aplicando el enfoque de **puertos y adaptadores (arquitectura hexagonal)**. El objetivo es encapsular toda la infraestructura de base de datos (`Connection`, `Statement`, `PreparedStatement` y `ResultSet`) detrás de un puerto de salida (`PersonStore`), de forma que el modelo de dominio (`Person`) y el resto de la aplicación no dependan del motor de almacenamiento ni de JDBC.

## Objetivo

* Conectar Java con **SQLite** mediante JDBC y mapear filas de `ResultSet` a objetos del dominio (`Person`).
* Definir una interfaz común (`PersonStore`) como **puerto de salida** para poder intercambiar implementaciones sin reescribir la lógica principal.
* Implementar **SQLite** (`SqlPersonStore` + `SqliteDialect`) y un segundo adaptador sencillo en memoria (`InMemoryPersonStore`), además de comprobar la extensibilidad con **MySQL** en Docker (`MysqlDialect`).
* Gestionar explícitamente las transacciones (`commit` / `rollback`), el cierre automático de recursos (`try-with-resources`) y los errores (`SQLException` e `IOException`).

## Dependencias y versión de JDK

* **JDK:** OpenJDK 26.
* **Gestor de proyectos:** Maven (`kata6`).
* **Dependencias principales (`pom.xml`):**
  * **SQLite JDBC:** `org.xerial:sqlite-jdbc:3.49.1.0`
  * **MySQL Connector/J:** `com.mysql:mysql-connector-j:9.2.0`
* **Infraestructura opcional (Docker Compose):**
  * **MySQL:** `mysql:8.4` (puerto `3306`, base de datos `people`).
  * **Adminer:** `adminer` (puerto `8080`, interfaz web para visualizar la tabla `people`).

## Estructura del proyecto

* `db/`:
  * `schema.sql`: script SQL reproducible con la definición de la tabla `people` (`id`, `name`, `birthday`) y los datos iniciales (`Jose` y `Miguel`).
  * `sqlite/`: carpeta donde se genera localmente el fichero `people.db` al ejecutar la aplicación (ignorado en Git).
  * `mysql/`: carpeta de volumen para los datos locales de MySQL en Docker (ignorada en Git).
* `docker-compose.yaml`: levanta los servicios `mysql-db` y `adminer` para la prueba opcional de migración a MySQL.
* `src/main/java/software/ulpgc/katas/`:
  * `architecture/model/Person.java`: `record` puro del dominio (`id`, `name`, `birthday`), sin referencias a SQL.
  * `architecture/ports/PersonStore.java`: **puerto de salida** (`extends Closeable`) con `loadAll()`, `load(int id)`, `store(Person)` y `store(List<Person>)`.
  * `infrastructure/adapters/InMemoryPersonStore.java`: adaptador sencillo en memoria (`LinkedHashMap`) para comparar resultados con SQLite sin necesidad de Docker.
  * `infrastructure/adapters/SqlPersonStore.java`: adaptador JDBC que implementa `PersonStore`, encapsula el `ResultSet` y el mapeo (`readPerson`), usa `PreparedStatement` parametrizado (`?`), gestiona transacciones (`commit`/`rollback`) y cierra recursos en `close()`.
  * `infrastructure/dialects/SqliteDialect.java`: sentencias SQL propias de SQLite (`TEXT`, `INTEGER` y `ON CONFLICT(id) DO UPDATE SET`).
  * `infrastructure/dialects/MysqlDialect.java`: sentencias SQL propias de MySQL (`VARCHAR(255)`, `BIGINT` y `ON DUPLICATE KEY UPDATE`).
  * `Main.java`: punto de entrada con tres modos de ejecución (`normal`, `--fail` y `--mysql`) trabajando siempre contra `PersonStore`.

## Cómo compilar y ejecutar

1. **Requisitos previos:** tener instalado **IntelliJ IDEA** con **OpenJDK 26** (y **Docker Desktop** solo si se quiere probar el modo opcional `--mysql`).
2. **Compilar desde IntelliJ:** abrir la carpeta `kata6`, recargar Maven desde el panel lateral y ejecutar **`Lifecycle → compile`** (o `mvn compile` si Maven está en el `PATH`).
3. **Modos de ejecución de `software.ulpgc.katas.Main`:**
   * **Modo normal (SQLite vs. Memoria):** ejecutar `Main` sin argumentos desde IntelliJ.
   * **Modo fallo controlado (`--fail`):** en *Run → Edit Configurations... → Program arguments*, escribir `--fail` y ejecutar `Main`.
   * **Modo migración a MySQL (`--mysql`, opcional):**
     1. Asegurarse de tener el puerto `8080` libre y levantar los contenedores desde la raíz de `kata6`:

        ```powershell
        docker compose up -d
        ```
     2. Ejecutar `Main` con el argumento `--mysql`.
     3. Al terminar, detener los contenedores con:

        ```powershell
        docker compose down
        ```

## Cómo se verificó la solución

1. **Consulta correcta y comparación entre adaptadores (modo normal):**
   * Al ejecutar `Main` sin argumentos se crea `db/sqlite/people.db` y se guardan y recuperan `Jose` y `Miguel` mediante `loadAll()` y `load(1)`.
   * Se repite la misma operación con `InMemoryPersonStore` y en consola se comprueba que ambos devuelven exactamente los mismos objetos (`Same result (SQLite == Memory): true`, `exit code 0`).
2. **Gestión de fallo controlado (`--fail`):**
   * Apuntando a una carpeta inexistente (`db/carpeta_inexistente/people.db`), la aplicación captura explícitamente la `SQLException` y muestra el mensaje de error junto con su `SQLState`, sin ocultar el fallo ni devolver listas vacías.
3. **Sustitución de motor con MySQL y Adminer (`--mysql`):**
   * Se leen las filas desde SQLite y se guardan en MySQL reutilizando el mismo `SqlPersonStore` con `MysqlDialect`.
   * Accediendo a Adminer en `http://localhost:8080` (servidor `mysql-db`, usuario `user`, contraseña `1234`, BD `people`), se comprueba la tabla `people` creada automáticamente con las filas de `Jose` y `Miguel`.

## Repetición deliberada

La kata se ha repetido en el repositorio con el mismo alcance (conexión JDBC, consultas parametrizadas, mapeo de `ResultSet` a `Person`, puerto de salida `PersonStore` y ejecución desde `Main`), manteniendo un historial de commits claro sin usar `Amend`. Entre iteraciones se han introducido pequeñas variaciones, como la actualización de los datos de prueba en `db/schema.sql` y `Main.java` (`Jose` y `Miguel`) y la comprobación de los distintos modos de ejecución.



## Vídeo 
Enlace al vídeo de la kata 6: https://youtu.be/vkFIm-wBtOQ
