# Plataforma interna ACME

Aplicación web donde cada empleado de ACME tiene un perfil y registra sus logros dentro de la empresa.

## Funciones

- Registro con nombre completo, correo único, cargo y contraseña encriptada.
- Inicio y cierre de sesión. Las páginas internas exigen haber iniciado sesión.
- Perfil con los datos del usuario y sus logros más recientes.
- Listado y creación de logros con título, fecha y descripción. Cada usuario ve solo los suyos.

## Tecnologías

Java 21, Spring Boot 4.1 (MVC, Security, Data JPA), Thymeleaf, SQLite y Maven.

## Instalación

Solo se necesita **Java 21** y conexión a internet la primera vez, para descargar las dependencias.
No hace falta instalar Maven ni SQLite.

Comprueba tu versión de Java:

```bash
java -version
```

En macOS con Homebrew, si el comando no encuentra Java:

```bash
brew install openjdk@21
export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home"
```

## Ejecución

Desde la carpeta del proyecto, en macOS o Linux:

```bash
sh mvnw spring-boot:run
```

En Windows:

```bat
mvnw.cmd spring-boot:run
```

Abre <http://localhost:8080>. Para detener la aplicación, presiona `Ctrl + C`.

La base de datos se crea sola en el archivo `acme.db`. Para empezar de cero, detén la aplicación y borra ese archivo.

Si el puerto 8080 está ocupado, usa otro (en Windows, con `mvnw.cmd`):

```bash
sh mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

## Uso

1. Entra a **Regístrate** y completa tus datos.
2. Inicia sesión con tu correo y contraseña.
3. En **Mi perfil** verás tus datos y los últimos tres logros.
4. En **Logros** puedes revisar el historial y agregar uno nuevo.
5. Usa **Cerrar sesión** al terminar.

## Pruebas

```bash
sh mvnw test
```

Usan una base separada (`target/test.db`), por lo que no modifican tus datos.

## Organización del código

| Carpeta | Responsabilidad |
|---|---|
| `model` | Entidades `Usuario` y `Logro` |
| `repository` | Acceso a la base de datos |
| `service` | Reglas de negocio |
| `controller` | Recibe las solicitudes y elige la vista |
| `dto` | Datos de los formularios y sus validaciones |
| `security` y `config` | Autenticación y permisos |
| `exception` | Errores propios del negocio |
| `resources/templates` | Vistas Thymeleaf |
| `resources/schema.sql` | Definición de las tablas |

## Modelo de datos

```mermaid
erDiagram
    USUARIOS ||--o{ LOGROS : registra
    USUARIOS {
        integer id PK
        varchar nombre_completo
        varchar correo UK
        varchar password
        varchar cargo
    }
    LOGROS {
        integer id PK
        varchar titulo
        date fecha
        varchar descripcion
        integer usuario_id FK
    }
```

## Informe técnico

Consulta [Informe técnico ACME](entregables/Informe_Tecnico_ACME.pdf).

La base local y los archivos de compilación se generan al ejecutar el proyecto y se excluyen del repositorio.
