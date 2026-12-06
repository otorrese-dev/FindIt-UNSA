# FindIt UNSA

Sistema universitario de gestión de objetos perdidos y encontrados para la comunidad de la Universidad Nacional de San Agustín de Arequipa (UNSA).

El proyecto permite registrar objetos perdidos y encontrados, consultar reportes, identificar posibles coincidencias y gestionar el proceso de devolución mediante roles de usuario y administrador.

---

## 1. Estado del proyecto

El desarrollo se organizó en cuatro sprints principales:

- **Sprint 1 – Lógica de negocio:** Implementación de modelos, servicios y reglas de negocio utilizando POO y almacenamiento en memoria.
- **Sprint 2 – Interfaz gráfica:** Desarrollo de la interfaz con Java Swing, integración de los servicios y navegación según roles.
- **Sprint 3 – Persistencia local:** Incorporación de almacenamiento permanente mediante archivos de objetos, texto y binarios (`java.io`).
- **Sprint 4 – Base de datos en la nube:** Migración e integración de la persistencia principal a **Supabase (PostgreSQL)** utilizando **JDBC**. Se migraron los repositorios a SQL, se implementaron transacciones y se adaptaron los servicios, conservando los archivos del Sprint 3 como sistema de logs y respaldos.

Durante los diferentes sprints se realizaron refactorizaciones y correcciones para mejorar el funcionamiento del sistema, asegurando la consistencia de los datos y la separación de responsabilidades.

## 2. Tecnologías utilizadas

- **Lenguaje:** Java (JDK 21).
- **Interfaz gráfica:** Java Swing y AWT.
- **Arquitectura:** Organización por capas.
- **Persistencia local (Sprint 3):** Serialización de objetos, archivos de texto y binarios.
- **Base de datos (Sprint 4):** PostgreSQL alojado en Supabase.
- **Conectividad:** JDBC (Java Database Connectivity) con `PreparedStatement`.
- **Entorno de desarrollo:** IntelliJ IDEA, Eclipse, NetBeans o VS Code.

Para ejecutar la versión actual, es **obligatorio** incluir el driver de PostgreSQL (`postgresql-42.7.14.jar`) en la carpeta `lib/`.

## 3. Funcionalidades principales

### Usuario
- Iniciar sesión y registrar una cuenta.
- Registrar objetos perdidos y encontrados.
- Consultar y administrar sus propios reportes.
- Buscar objetos mediante los filtros disponibles.
- Consultar posibles coincidencias.
- Solicitar la devolución de un objeto.
- Consultar y actualizar su perfil.

### Administrador
- Consultar reportes registrados en el sistema.
- Gestionar usuarios.
- Revisar coincidencias.
- Administrar las solicitudes de devolución.
- Controlar las etapas del proceso de devolución.

## 4. Estructura del proyecto

El repositorio está organizado de la siguiente manera:

```text
FindIt-UNSA/
├── README.md
├── lib/
│   └── postgresql-42.7.14.jar    # Driver JDBC para PostgreSQL
├── sql/
│   ├── esquema_inicial.sql       # Creación de tablas en Supabase
│   └── datos_prueba.sql          # Datos iniciales (Admin y Ana)
├── data/                         # Generado automáticamente (Sprint 3)
│   ├── objetos/
│   │   └── datos_sistema.dat
│   ├── texto/
│   │   ├── historial.txt
│   │   └── reportes.txt
│   └── binarios/
│       └── estadisticas.bin
├── docs/
│   ├── arquitectura.md
│   ├── arquitectura_sprint3.md
│   ├── arquitectura_sprint4.md
│   ├── clases_sprint1.md
│   ├── contratos_integracion.md
│   ├── contratos_integracion_sprint4.md
│   ├── distribucion_integrantes.md
│   ├── distribucion_integrantes_sprint3.md
│   ├── distribucion_integrantes_sprint4.md
│   ├── instrucciones_ejecucion.md
│   ├── modelo_entidad_relacion.md
│   ├── modelo_relacional.md
│   ├── integrante_1.md
│   ├── integrante_2.md
│   ├── integrante_3.md
│   └── sprint2.md
└── src/
    └── main/
        └── java/
            └── finditunsa/
                ├── Main.java
                ├── archivos/
                │   ├── GestorArchivosBinarios.java
                │   ├── GestorArchivosObjetos.java
                │   └── GestorArchivosTexto.java
                ├── modelos/
                │   ├── CategoriaObjeto.java
                │   ├── Coincidencia.java
                │   ├── DatosSistema.java
                │   ├── Devolucion.java
                │   ├── EstadoDevolucion.java
                │   ├── EstadoReporte.java
                │   ├── Objeto.java
                │   ├── Reporte.java
                │   ├── ReporteEncontrado.java
                │   ├── ReportePerdido.java
                │   ├── Rol.java
                │   └── Usuario.java
                ├── repositorios/
                │   ├── ConexionBD.java
                │   ├── CoincidenciaRepository.java
                │   ├── DevolucionRepository.java
                │   ├── ReporteRepository.java
                │   └── UsuarioRepository.java
                ├── servicios/
                │   ├── AutenticacionService.java
                │   ├── BusquedaService.java
                │   ├── CoincidenciaService.java
                │   ├── DevolucionService.java
                │   └── ReporteService.java
                ├── utilidades/
                │   └── Validador.java
                └── interfaz/
                    ├── DashboardFrame.java
                    ├── LoginFrame.java
                    ├── RegistroFrame.java
                    ├── componentes/
                    │   ├── Estilos.java
                    │   ├── HeaderUsuario.java
                    │   ├── MenuLateral.java
                    │   ├── TablaReportes.java
                    │   └── TarjetaEstadistica.java
                    └── paneles/
                        ├── AdminDevolucionesPanel.java
                        ├── AdminReportesPanel.java
                        ├── AdminUsuariosPanel.java
                        ├── BusquedaPanel.java
                        ├── CoincidenciasPanel.java
                        ├── DevolucionesPanel.java
                        ├── DialogoRegistro.java
                        ├── InicioPanel.java
                        ├── MiPerfilPanel.java
                        └── MisReportesPanel.java

```

## 5. Distribución de responsabilidades

### Sprint 1 – Lógica de negocio

| Integrante | Módulo | Clases y servicios |
| --- | --- | --- |
| **Integrante 1** | Usuarios y autenticación | `Usuario.java`, `Rol.java`, `UsuarioRepository.java`, `AutenticacionService.java`, `Validador.java`. |
| **Integrante 2** | Objetos y reportes | `Objeto.java`, `Reporte.java`, `ReportePerdido.java`, `ReporteEncontrado.java`, `CategoriaObjeto.java`, `EstadoReporte.java`, `ReporteService.java`. |
| **Integrante 3** | Búsqueda y devoluciones | `Coincidencia.java`, `Devolucion.java`, `BusquedaService.java`, `CoincidenciaService.java`, `DevolucionService.java`. |

### Sprint 2 – Interfaz gráfica

| Integrante | Módulo | Archivos y paneles |
| --- | --- | --- |
| **Integrante 1** | Autenticación y usuarios | `LoginFrame.java`, `RegistroFrame.java`, `MiPerfilPanel.java`, `AdminUsuariosPanel.java`. |
| **Integrante 2** | Gestión de reportes | `DialogoRegistro.java`, `MisReportesPanel.java`, `AdminReportesPanel.java`, `TablaReportes.java`. |
| **Integrante 3** | Búsqueda y devoluciones | `BusquedaPanel.java`, `CoincidenciasPanel.java`, `DevolucionesPanel.java`, `AdminDevolucionesPanel.java`. |
| **Todos** | Integración y navegación | `Main.java`, `DashboardFrame.java`, `MenuLateral.java`, `HeaderUsuario.java`, `InicioPanel.java`, `Estilos.java`. |

### Sprint 3 – Persistencia en archivos

| Integrante | Módulo | Archivos y responsabilidades |
| --- | --- | --- |
| **Integrante 1** | Persistencia de usuarios | `UsuarioRepository.java`: Adaptación del repositorio para guardar y recuperar usuarios serializados en `.dat`. |
| **Integrante 2** | Persistencia de reportes | `GestorArchivosTexto.java` e integración en `ReporteService.java`: Registro de actividades (`historial.txt`) y exportación (`reportes.txt`). |
| **Integrante 3** | Integración y binarios | `DatosSistema.java`, `GestorArchivosObjetos.java`, `GestorArchivosBinarios.java` y `Main.java`: Centralización de listas, estadísticas binarias (`estadisticas.bin`) y carga inicial. |

### Sprint 4 – Base de datos (Supabase / JDBC)

| Integrante | Módulo | Archivos y responsabilidades |
| --- | --- | --- |
| **Integrante 1** | Usuarios y conexión | Configuración de Supabase y diseño de tabla `usuarios`. Creación de `ConexionBD.java` y migración completa de `UsuarioRepository.java` a JDBC. |
| **Integrante 2** | Objetos y reportes | Diseño de tablas `objetos` y `reportes`. Creación de `ReporteRepository.java` (con transacciones SQL) y adaptación de `ReporteService.java` (conexión BD + logs `.txt`). |
| **Integrante 3** | Devoluciones, coincidencias e integración | Diseño de tablas `devoluciones` y `coincidencias`. Creación de `DevolucionRepository.java`, `CoincidenciaRepository.java` y adaptación de sus respectivos servicios. Coordinación de `Main.java`. |

## 6. Refactorizaciones y correcciones

Durante la integración de los diferentes sprints se realizaron modificaciones para adaptar la lógica de negocio y conectar la base de datos.

| Archivo | Responsable | Modificación |
| --- | --- | --- |
| `EstadoDevolucion.java` | Integrante 3 | Creación del enumerado para representar los cuatro estados de devolución. |
| `Devolucion.java` | Integrante 3 | Adaptación para incluir el estado, fechas y el método `setId` (necesario para BD). |
| `DevolucionService.java` | Integrante 3 | Implementación de máquina de estados y conexión con repositorio de BD + archivos. |
| `CoincidenciaService.java` | Integrante 3 | Corrección del contador `secuenciaId` y adaptación a base de datos. |
| `AutenticacionService.java` | Integrante 1 | Incorporación de `actualizarPerfil()` para guardar cambios en la BD. |
| `InicioPanel.java` | Integrante 2 | Incorporación de `refrescar()` para actualizar estadísticas dinámicamente. |
| `ConexionBD.java` | Sprint 4 | Corrección de URL JDBC (`jdbc:postgresql://`) y uso de puerto `5432` (Session Pooler) para `PreparedStatement`. |
| `CoincidenciaRepository.java` | Sprint 4 | Corrección de tipos (Uso de `Arrays.asList()` y `import java.util.Arrays`). |
| `Main.java` | Integración | Verificación de conexión a Supabase y carga de logs de texto/binarios al iniciar. |

### Flujo de devolución

El proceso de devolución utiliza cuatro estados:

1. **SOLICITADA:** el usuario registra una solicitud de devolución.
2. **VERIFICADA:** el administrador comprueba la información del hallazgo.
3. **AUTORIZADA:** el administrador aprueba la entrega.
4. **ENTREGADA:** se concreta la devolución y se actualiza el estado de los reportes a `DEVUELTO`.

## 7. Arquitectura del sistema

El proyecto utiliza una arquitectura en capas estricta:

1. **Modelos:** Entidades del sistema (`Usuario`, `Objeto`, `Reporte`, etc.).
2. **Repositorios:** Acceso a datos. Utilizan JDBC (Supabase) y los Gestores de Archivos (Sprint 3).
3. **Servicios:** Reglas de negocio. Invocan a los repositorios.
4. **Archivos:** Módulo de auditoría (logs) y respaldo local.
5. **Interfaz gráfica:** Paneles Swing. No contienen lógica de negocio.
6. **Main:** Carga la conexión a BD, inicializa servicios y lanza la interfaz.

### Persistencia Híbrida

* **Principal:** Base de datos PostgreSQL en Supabase (`PreparedStatement`).
* **Secundaria:** Archivos `.txt` y `.bin` que registran la actividad para respaldo local.

## 8. Identidad visual

La interfaz utiliza una paleta inspirada en los colores de la UNSA (tonos vino y borgoña), centralizada en `Estilos.java`.

## 9. Persistencia mediante archivos (Sprint 3)

Se conservan los archivos en la carpeta `data/` generados por los 3 gestores. Estos ya no son la fuente principal de datos, sino registros de actividad y respaldo local.

## 10. Base de datos PostgreSQL (Sprint 4)

La aplicación utiliza **Supabase**. Los scripts SQL están en la carpeta `sql/` y la conexión se realiza mediante la clase `ConexionBD.java`.

### Requisitos de configuración

1. Crear el proyecto en Supabase.
2. Ejecutar `esquema_inicial.sql` y `datos_prueba.sql` en el SQL Editor de Supabase.
3. Abrir `ConexionBD.java` y configurar las credenciales reales:
```java
private static final String URL = "jdbc:postgresql://[tu-host]:5432/postgres";
private static final String USER = "postgres.[tu-referencia]";
private static final String PASSWORD = "[tu-contraseña]";

```


4. Asegurarse de tener el archivo `.jar` del driver en la carpeta `lib/`.

## 11. Reglas de desarrollo

1. **No duplicar lógica:** La interfaz solo llama a los servicios.
2. **Separación de acceso a datos:** Las consultas SQL viven en los repositorios.
3. **Seguridad:** Uso de `PreparedStatement` y conservación de logs en texto.
4. **Persistencia conservada:** Los archivos del Sprint 3 se mantienen activos para auditoría.

## 12. Requisitos de ejecución

* Tener instalado **Java JDK 21**.
* Tener el driver `postgresql-42.x.x.jar` en la carpeta `lib/`.
* Conexión a internet para acceder a la base de datos Supabase.

## 13. Compilación y ejecución

Abrir una terminal en la carpeta raíz del proyecto.

### Windows (CMD)

Compilar todas las clases (incluyendo el driver):

```cmd
if not exist out mkdir out
dir /s /B src\main\java\*.java > fuentes.txt
javac -encoding UTF-8 -cp "lib/*" -d out @fuentes.txt

```

Ejecutar la aplicación:

```cmd
java -cp "out;lib/*" finditunsa.Main

```

### Windows (PowerShell)

Compilar:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -cp "lib/*" -d out (Get-ChildItem -Recurse src/main/java -Filter *.java).FullName

```

Ejecutar:

```powershell
java -cp "out;lib/*" finditunsa.Main

```

### Linux / macOS

Compilar:

```bash
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src/main/java -name "*.java")

```

Ejecutar:

```bash
java -cp "out:lib/*" finditunsa.Main

```

---

**FindIt UNSA**

Sistema de gestión de objetos perdidos y encontrados.

Universidad Nacional de San Agustín de Arequipa.

```

```
