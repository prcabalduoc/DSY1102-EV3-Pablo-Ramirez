# Administradora de viviendas

Aplicación de escritorio para registrar y administrar viviendas. Permite crear, consultar, editar y eliminar departamentos y casas mediante una interfaz desarrollada con JavaFX y persistencia en una base de datos Oracle a través de JDBC.

## Funcionalidades

- Registro de departamentos y casas.
- Listado de viviendas almacenadas en la base de datos.
- Edición y eliminación de registros.
- Validación de los datos ingresados.
- Cálculo automático del costo de arriendo.
- Mensajes de confirmación y error en la interfaz.
- Acceso a datos mediante el patrón DAO.

## Reglas de negocio

| Tipo | Costo base | Recargo |
| --- | ---: | --- |
| Departamento | $180.000 | 15 % si el gasto común no está al día |
| Casa | $250.000 | 10 % si tiene patio |

Además, la superficie debe estar entre 20 y 500 m², la cantidad de habitaciones debe ser mayor que cero y, en un departamento, el piso también debe ser mayor que cero.

## Tecnologías

- Java 21
- JavaFX 21
- Maven
- JDBC
- Oracle Database
- FXML

## Requisitos

Antes de ejecutar la aplicación se necesita:

- JDK 21 o superior.
- Apache Maven 3.9 o superior.
- Oracle Database 19c o superior en ejecución.
- Un usuario de Oracle con permisos para crear tablas y secuencias de identidad.

Para comprobar la instalación:

```bash
java --version
mvn --version
```

## Configuración de la base de datos

1. Crea o selecciona un usuario de Oracle para la aplicación.
2. Ejecuta con ese usuario el script [`scripts/viviendas_oracle.sql`](scripts/viviendas_oracle.sql). En SQL Developer se puede ejecutar con **F5**.
3. Configura la URL, el usuario y la contraseña en [`ConexionBD.java`](src/main/java/cl/duoc/viviendas/conexion/ConexionBD.java):

```java
private static final String URL = "jdbc:oracle:thin:@127.0.0.1:1521/FREEPDB1";
private static final String USUARIO = "tu_usuario";
private static final String CLAVE = "tu_contraseña";
```

> [!IMPORTANT]
> Las credenciales incluidas en el proyecto son valores de desarrollo. Cámbialas según tu entorno y evita publicar contraseñas reales en el repositorio.

El repositorio también contiene un script para MySQL 8. Sin embargo, la implementación actual está configurada para Oracle; para utilizar MySQL es necesario agregar su conector JDBC al `pom.xml` y adaptar `ConexionBD`.

## Instalación y ejecución

Clona el repositorio y entra a su directorio:

```bash
git clone <URL_DEL_REPOSITORIO>
cd <NOMBRE_DEL_REPOSITORIO>
```

Compila el proyecto:

```bash
mvn clean compile
```

Inicia la aplicación:

```bash
mvn javafx:run
```

También se puede ejecutar la clase `cl.duoc.viviendas.Launcher` desde un IDE con soporte para proyectos Maven.

## Uso

1. Selecciona el tipo de vivienda.
2. Ingresa el código, la superficie y la cantidad de habitaciones.
3. Completa los campos particulares:
   - Para un departamento: piso, estado del gasto común y estacionamiento.
   - Para una casa: indica si tiene patio.
4. Presiona **Registrar**.
5. Para modificar o borrar una vivienda, selecciónala en la tabla y presiona **Editar** o **Eliminar**.

## Estructura del proyecto

```text
.
├── scripts/
│   ├── viviendas_mysql.sql
│   └── viviendas_oracle.sql
├── src/main/java/cl/duoc/viviendas/
│   ├── conexion/       # Configuración y apertura de conexiones JDBC
│   ├── controller/     # Controlador de la interfaz JavaFX
│   ├── dao/            # Contrato DAO e implementación JDBC
│   ├── model/          # Vivienda, Casa y Departamento
│   ├── App.java        # Configuración de la aplicación JavaFX
│   └── Launcher.java   # Punto de entrada
├── src/main/resources/cl/duoc/viviendas/view/
│   └── main-view.fxml  # Vista principal
└── pom.xml             # Dependencias y configuración de Maven
```

## Arquitectura

La aplicación separa sus responsabilidades en capas:

- **Modelo:** contiene las entidades y sus reglas de negocio.
- **Vista:** define la interfaz mediante FXML.
- **Controlador:** gestiona las acciones del usuario y actualiza la vista.
- **DAO:** abstrae las operaciones CRUD y la persistencia JDBC.
- **Conexión:** centraliza la configuración de acceso a la base de datos.

## Licencia

Este proyecto no incluye actualmente una licencia. Si se publicará o distribuirá, agrega una licencia acorde con el uso previsto.
