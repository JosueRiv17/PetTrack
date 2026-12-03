# PetTrack

**Aplicación móvil para administrar la cartilla de vacunación de las mascotas.**

PetTrack es una aplicación Android que permite a los dueños de mascotas registrar y consultar su información, mantener un historial de vacunación y recibir recordatorios de próximas dosis. Su objetivo es facilitar el seguimiento de las vacunas y mantener organizada la información de cada mascota desde un solo lugar.

La aplicación funciona sin conexión a internet y almacena la información localmente en el dispositivo.

## Características principales

### Gestión de usuarios
- Registro de nuevas cuentas.
- Inicio de sesión.
- Recuperación y cambio de contraseña.
- Opción para recordar la sesión.
- Edición de información del perfil.

### Gestión de mascotas
- Registro de mascotas con fotografía.
- Selección de imágenes desde la galería o captura con la cámara.
- Registro de nombre, raza, año de nacimiento, peso, sexo y estado de esterilización.
- Consulta, edición y eliminación de mascotas.

### Cartilla de vacunación
- Registro de vacunas aplicadas.
- Almacenamiento del nombre de la vacuna, folio o lote y número de registro.
- Registro de fechas de aplicación y próximas dosis.
- Consulta del historial de vacunación.
- Edición y eliminación de registros.

### Recordatorios
- Consulta de próximas dosis y vacunas vencidas.
- Notificaciones automáticas.
- Configuración de la hora de los avisos.
- Selección de anticipación: el mismo día, 1, 3 o 7 días antes.
- Reprogramación de recordatorios después de reiniciar o actualizar la aplicación.

### Configuración
- Edición del perfil.
- Cambio de contraseña.
- Activación y desactivación de notificaciones.
- Configuración de recordatorios.
- Eliminación de los datos de mascotas.
- Cierre de sesión.

## Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Java | Lenguaje de programación principal |
| XML | Diseño de interfaces |
| Android Studio | Entorno de desarrollo |
| SQLite | Almacenamiento local de información |
| SharedPreferences | Sesión y preferencias del usuario |
| AlarmManager | Programación de recordatorios |
| Android Notifications | Notificaciones de próximas dosis |
| Material Components | Componentes visuales |
| Gradle Kotlin DSL | Configuración del proyecto |

## Estructura del proyecto

```text
Proyecto/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/
│   └── libs.versions.toml
└── app/
    ├── build.gradle.kts
    └── src/
        └── main/
            ├── java/com/example/proyecto/
            │   ├── SplashActivity.java
            │   ├── InicioSesion.java
            │   ├── MainActivity.java
            │   ├── AgregarMascota.java
            │   ├── DetalleMascota.java
            │   ├── Configuracion.java
            │   ├── MascotaCartillaAdapter.java
            │   ├── Recordatorios.java
            │   ├── RecordatorioReceiver.java
            │   ├── DataBaseHelper.java
            │   └── Modelos/
            └── res/
                ├── layout/
                ├── drawable/
                ├── values/
                ├── values-night/
                └── xml/
```

## Base de datos

PetTrack utiliza SQLite para almacenar la información localmente.

La base de datos `MascotasDB.db` está compuesta por cuatro tablas principales:

| Tabla | Descripción |
|---|---|
| `usuarios` | Información y credenciales de los usuarios |
| `mascotas` | Información de las mascotas registradas |
| `inyecciones` | Catálogo de vacunas |
| `historial_vacunacion` | Relación entre mascotas y vacunas aplicadas |

Se utilizan claves foráneas para mantener la integridad de los datos y eliminaciones en cascada cuando corresponde.

Las contraseñas se almacenan mediante una huella SHA-256, en lugar de guardarse directamente como texto plano.

## Requisitos

- Android Studio.
- Android 7.0 (API 24) o superior para ejecutar la aplicación.
- JDK compatible con la configuración del proyecto.
- Gradle y Android Gradle Plugin compatibles con la versión de Android Studio utilizada.

No se requiere conexión a internet para utilizar las funciones principales de la aplicación.

## Instalación y ejecución

1. Clonar el repositorio:

   ```bash
   git clone URL_DEL_REPOSITORIO
   ```

2. Abrir Android Studio.

3. Seleccionar **Open** y elegir la carpeta del proyecto.

4. Esperar a que Gradle sincronice las dependencias.

5. Conectar un dispositivo Android o iniciar un emulador.

6. Ejecutar la aplicación desde Android Studio.

Sustituye `URL_DEL_REPOSITORIO` por la dirección HTTPS del repositorio.

## Almacenamiento y privacidad

- Los datos se almacenan localmente mediante SQLite.
- La sesión y las preferencias se administran con SharedPreferences.
- La aplicación no depende de un servidor externo.
- Se solicitan permisos de cámara y notificaciones cuando son necesarios.

## Autores

Proyecto desarrollado por:

- María Fernanda Forcada Reyes
- Josué Rivera Flores
- Geraldo García Hernández

**Asignatura:** ISW211 – Programación de Dispositivos Móviles  
**Institución:** UPAEP  
**Periodo:** Otoño 2026

---

**PetTrack**  
Aplicación desarrollada como proyecto académico para la administración y seguimiento de la vacunación de mascotas.
