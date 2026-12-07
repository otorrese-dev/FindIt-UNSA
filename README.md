# FindIt UNSA

Sistema universitario de gestión de objetos perdidos y encontrados para la comunidad de la Universidad Nacional de San Agustín de Arequipa (UNSA).

El proyecto permite registrar objetos perdidos y encontrados, consultar reportes, identificar posibles coincidencias y gestionar el proceso de devolución mediante roles de usuario y administrador.

---

## 1. Estado del proyecto

El desarrollo se organizó en cuatro sprints principales:

- **Sprint 1 – Lógica de negocio:** Implementación de modelos, servicios y reglas de negocio utilizando POO y almacenamiento en memoria.
- **Sprint 2 – Interfaz gráfica:** Desarrollo de la interfaz con Java Swing, integración de los servicios y navegación según roles.
- **Sprint 3 – Persistencia local:** Incorporación de almacenamiento permanente mediante archivos de objetos, texto y binarios (`java.io`).
- **Sprint 4 – Base de datos, Catálogos e Imágenes:** Migración de la persistencia principal a **Supabase (PostgreSQL)** mediante **JDBC** con transacciones. Integración de **Supabase Storage** para el manejo de imágenes. Se implementaron catálogos dinámicos (áreas, colores, marcas), se optimizó el motor de coincidencias con un algoritmo ponderado (0-100) y se rediseñó el panel principal con pestañas. Los archivos del Sprint 3 se conservan como bitácora de auditoría y respaldos locales.

Durante los diferentes sprints se realizaron refactorizaciones y correcciones para mejorar el funcionamiento del sistema, asegurando la consistencia de los datos y la separación de responsabilidades.

## 2. Tecnologías utilizadas

- **Lenguaje:** Java (JDK 21).
- **Interfaz gráfica:** Java Swing y AWT.
- **Arquitectura:** Organización por capas.
- **Persistencia local (Sprint 3):** Serialización de objetos, archivos de texto y binarios.
- **Base de datos (Sprint 4):** PostgreSQL alojado en Supabase.
- **Almacenamiento de archivos:** Supabase Storage (API REST vía `HttpClient`).
- **Conectividad:** JDBC (Java Database Connectivity) con `PreparedStatement`.
- **Entorno de desarrollo:** IntelliJ IDEA, Eclipse, NetBeans o VS Code.

Para ejecutar la versión actual, es **obligatorio** incluir el driver de PostgreSQL (`postgresql-42.7.14.jar`) en la carpeta `lib/`.

## 3. Funcionalidades principales

### Usuario

- Iniciar sesión y registrar una cuenta.
- Registrar objetos perdidos y encontrados adjuntando fotografías (almacenadas en la nube).
- Seleccionar áreas universitarias y catálogos dinámicos (con opción de ingresar valores personalizados).
- Consultar y administrar sus propios reportes.
- Buscar objetos y visualizar detalles con fotos en el panel global.
- Consultar posibles coincidencias calculadas por porcentaje (0-100%).
- Solicitar la devolución de un objeto.
- Consultar y actualizar su perfil.

### Administrador

- Consultar reportes globales y auditar imágenes.
- Gestionar usuarios y crear nuevos administradores.
- Administrar catálogos (colores, marcas, lugares) y áreas universitarias.
- Revisar y recalcular coincidencias.
- Controlar las etapas del proceso de devolución (Solicitada, Verificada, Autorizada, Entregada).

## 4. Estructura del proyecto

El repositorio está organizado de la siguiente manera:

```text
FindIt-UNSA/
├── README.md
├── lib/
│   └── postgresql-42.7.14.jar    # Driver JDBC para PostgreSQL
├── sql/
│   ├── esquema.sql               # Creación de tablas en Supabase
├── data/                         # Generado automáticamente (Sprint 3)
│   ├── objetos/
│   │   └── datos_sistema.dat
│   ├── texto/
│   │   ├── historial.txt
│   │   └── reportes.txt
│   └── binarios/
│       └── estadisticas.bin
├── docs/
│   └── (archivos .md de documentación y distribución)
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
                │   ├── Area.java
                │   ├── Catalogo.java
                │   ├── CategoriaObjeto.java
                │   ├── Coincidencia.java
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
                │   ├── AreaRepository.java
                │   ├── CatalogoRepository.java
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
                │   ├── ReporteService.java
                │   └── SupabaseStorageService.java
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
                        ├── AdminCatalogosPanel.java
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
| **Integrante 1** | Persistencia de usuarios | `UsuarioRepository.java`: Adaptación para guardar/recuperar usuarios serializados en `.dat`. |
| **Integrante 2** | Persistencia de reportes | `GestorArchivosTexto.java` e integración en `ReporteService.java`: Registro de actividades (`historial.txt`). |
| **Integrante 3** | Integración y binarios | `GestorArchivosObjetos.java`, `GestorArchivosBinarios.java` y `Main.java`: Estadísticas y carga inicial. |

### Sprint 4 – Base de Datos, Catálogos, Imágenes y Coincidencias

| Integrante | Módulo | Archivos y responsabilidades |
| --- | --- | --- |
| **Integrante 1** | Conexión, Usuarios y Catálogos | Configuración de Supabase. Creación de `ConexionBD.java`, migración de `UsuarioRepository.java`, creación de `AreaRepository.java` y `CatalogoRepository.java`. Desarrollo de `AdminCatalogosPanel.java` y lógica de seguridad RLS. |
| **Integrante 2** | Objetos, Reportes y Formularios | Creación de `ReporteRepository.java` (transacciones SQL). Refactorización de `ReporteService.java`. Actualización de `DialogoRegistro.java` (JComboBox dinámicos, opción "Otro", `JFileChooser` para imágenes) y `MisReportesPanel.java`. |
| **Integrante 3** | Coincidencias, Storage e Integración | Creación de `CoincidenciaRepository.java`, `DevolucionRepository.java` y `SupabaseStorageService.java` (API HTTP para fotos). Implementación del algoritmo 0-100 en `CoincidenciaService.java`. Rediseño de `InicioPanel.java` (pestañas y renderizado de imágenes) y `CoincidenciasPanel.java`. |

## 6. Refactorizaciones y correcciones destacadas

| Archivo | Modificación |
| --- | --- |
| `EstadoDevolucion.java` | Creación del enumerado para los cuatro estados de devolución. |
| `Devolucion.java` | Adaptación para incluir estado, fechas y el método `setId` (necesario para BD). |
| `CoincidenciaService.java` | Implementación del algoritmo de puntuación ponderado (0-100) y conexión a BD. |
| `AutenticacionService.java` | Incorporación de `actualizarPerfil()` para guardar cambios en la BD. |
| `ConexionBD.java` | Configuración de URL JDBC con `?prepareThreshold=0` para evitar conflictos de transacciones. |
| `InicioPanel.java` | Uso de `JTabbedPane` para separar "Mi actividad" de los "Reportes globales" y renderizado de imágenes. |
| `Main.java` | Aplicación de `UIManager` para el Look and Feel nativo y verificación de conexión a BD. |

### Flujo de devolución

El proceso de devolución utiliza cuatro estados:

1. **SOLICITADA:** el usuario registra una solicitud de devolución.
2. **VERIFICADA:** el administrador comprueba la información del hallazgo.
3. **AUTORIZADA:** el administrador aprueba la entrega.
4. **ENTREGADA:** se concreta la devolución y se actualiza el estado de los reportes a `DEVUELTO`.

## 7. Arquitectura del sistema

El proyecto utiliza una arquitectura en capas estricta:

1. **Modelos:** Entidades del sistema (`Usuario`, `Objeto`, `Reporte`, `Area`, `Catalogo`, etc.).
2. **Repositorios:** Acceso a datos. Utilizan JDBC (Supabase).
3. **Servicios:** Reglas de negocio (validaciones, algoritmo de coincidencias, integración con Storage).
4. **Archivos:** Módulo de auditoría (logs) y respaldo local del Sprint 3.
5. **Interfaz gráfica:** Paneles Swing. No contienen lógica de negocio.
6. **Main:** Carga la conexión a BD, inicializa servicios y lanza la interfaz.

## 8. Identidad visual

La interfaz utiliza una paleta inspirada en los colores de la UNSA (tonos vino y borgoña), centralizada en `Estilos.java`.

## 9. Persistencia Híbrida (Nube y Archivos)

- **Principal (Nube):** Base de datos PostgreSQL en Supabase (`PreparedStatement`) y almacenamiento de archivos multimedia en Supabase Storage.
- **Secundaria (Local):** Archivos `.txt` y `.bin` en la carpeta `data/` que registran la actividad para respaldo y auditoría.

## 10. Base de datos y Storage en Supabase

La aplicación utiliza **Supabase**. Los scripts SQL están en la carpeta `sql/` y la conexión se realiza mediante `ConexionBD.java`.

### Requisitos de configuración

1. Crear el proyecto en Supabase.
2. Ejecutar `esquema_inicial.sql` y `datos_prueba.sql` en el SQL Editor de Supabase.
3. Ejecutar el script para las mejoras del Sprint 4 (catálogos, áreas, foto_url).
4. En **Storage**, crear un bucket público llamado `imagenes-reportes` y configurar las políticas RLS para permitir `INSERT` y `SELECT`.
5. Abrir `ConexionBD.java` y `SupabaseStorageService.java` y configurar las credenciales reales (URL, User, Password y Anon Key).
6. Asegurarse de tener el archivo `.jar` del driver en la carpeta `lib/`.

## 11. Reglas de desarrollo

1. **No duplicar lógica:** La interfaz solo llama a los servicios.
2. **Separación de acceso a datos:** Las consultas SQL viven en los repositorios.
3. **Seguridad:** Uso de `PreparedStatement` y conservación de logs en texto.
4. **Persistencia conservada:** Los archivos del Sprint 3 se mantienen activos para auditoría.

## 12. Requisitos de ejecución

- Tener instalado **Java JDK 21**.
- Tener el driver `postgresql-42.x.x.jar` en la carpeta `lib/`.
- Conexión a internet para acceder a la base de datos Supabase y al Storage.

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
