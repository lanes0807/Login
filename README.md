# TODO List

## 1. Descripción del proyecto

TODO List es una aplicación móvil desarrollada en Android Studio que permite a los usuarios organizar y administrar sus actividades mediante una lista de tareas.

La aplicación permite registrar tareas, consultar su información, modificarlas, cambiar su estado y eliminarlas. Su propósito es facilitar la organización de actividades personales mediante una interfaz sencilla y fácil de utilizar.

## 2. Objetivos del proyecto

- Desarrollar una aplicación móvil para administrar tareas.
- Permitir crear, consultar, editar y eliminar tareas.
- Organizar las tareas según su prioridad y estado.
- Guardar información para conservarla entre sesiones.
- Incorporar preferencias de configuración.
- Utilizar una API para intercambiar información con un servidor.
- Integrar sensores del dispositivo para agregar funciones a la aplicación.

## 3. Tecnologías utilizadas

- **Android Studio:** entorno de desarrollo.
- **Kotlin:** lenguaje de programación.
- **XML:** diseño de las interfaces.
- **Room:** almacenamiento local de información.
- **DataStore:** almacenamiento de preferencias de configuración.
- **Retrofit:** comunicación con el servidor mediante solicitudes HTTP.
- **Git y GitHub:** control de versiones y trabajo colaborativo.

## 4. Requisitos para ejecutar el proyecto

- Computadora con Android Studio instalado.
- JDK compatible con la versión del proyecto.
- Android SDK.
- Dispositivo Android o emulador.
- Conexión a internet o a la misma red Wi-Fi del servidor, cuando se utilicen las funciones que requieren comunicación con la API.
- Servidor de la API activo.

## 5. Instalación y ejecución

1. Descargar o clonar el repositorio desde GitHub.
2. Abrir Android Studio.
3. Seleccionar la opción **Open** y elegir la carpeta del proyecto.
4. Esperar a que Gradle termine de sincronizar las dependencias.
5. Configurar la dirección del servidor en `RetrofitClient.kt`.
6. Verificar que el servidor esté funcionando.
7. Conectar un dispositivo Android o iniciar un emulador.
8. Ejecutar la aplicación desde Android Studio.

## 6. Arquitectura y organización

El proyecto está desarrollado utilizando Kotlin para la lógica de programación y XML para las interfaces gráficas.

Sus componentes principales son:

- **Activities:** administran las diferentes pantallas de la aplicación.
- **Data:** contiene los elementos relacionados con el almacenamiento de información.
- **Network:** contiene la configuración de Retrofit y los servicios de comunicación con la API.
- **Configuración:** administra las preferencias guardadas mediante DataStore.
- **Resources:** contiene los diseños XML, imágenes, colores y otros recursos visuales.

## 7. Almacenamiento de información

### Room

Room se utiliza como herramienta de persistencia local para almacenar información de la aplicación. Permite trabajar con datos mediante entidades, DAO y una base de datos local.

### DataStore

DataStore permite guardar las preferencias de configuración del usuario, como:

- Tema claro u oscuro.
- Activación del cambio automático de tema.
- Notificaciones.
- Idioma de la aplicación.

Estas preferencias se conservan al cerrar y volver a abrir la aplicación.

### Servidor

La aplicación utiliza Retrofit para comunicarse con una API y realizar operaciones relacionadas con usuarios y tareas.

## 8. Comunicación con la API mediante Retrofit

Retrofit permite realizar solicitudes HTTP para intercambiar información entre la aplicación móvil y el servidor.

Los servicios utilizados en el proyecto incluyen:

| Método | Endpoint | Función |
|---|---|---|
| GET | `/health` | Comprobar el estado del servidor. |
| POST | `/users` | Registrar un usuario. |
| GET | `/users` | Consultar usuarios. |
| GET | `/users/{id}` | Consultar un usuario por ID. |
| PATCH | `/users/{id}` | Actualizar información de un usuario. |
| DELETE | `/users/{id}` | Eliminar un usuario. |
| POST | `/tasks` | Registrar una tarea. |
| GET | `/users/{id}/tasks` | Consultar tareas de un usuario. |
| GET | `/tasks/{id}` | Consultar una tarea por ID. |
| PATCH | `/tasks/{id}` | Actualizar una tarea. |
| DELETE | `/tasks/{id}` | Eliminar una tarea. |
| GET | `/users/{id}/groups` | Consultar los grupos de un usuario. |

## 9. Configuración del servidor

La dirección del servidor se establece en el archivo `RetrofitClient.kt`, dentro de la constante `BASE_URL`.

Ejemplo:

```kotlin
private const val BASE_URL = "http://DIRECCION_IP:3000/"
```

La dirección IP debe corresponder a la computadora donde se ejecuta el servidor. Cuando se utiliza un dispositivo físico, ambos equipos deben tener comunicación mediante la misma red.

## 10. Sensores del dispositivo

La aplicación incorpora dos sensores para agregar funciones adicionales:

- **Acelerómetro:** detecta movimientos o sacudidas del dispositivo.
- **Sensor de luz:** permite cambiar automáticamente entre el tema claro y oscuro según la iluminación detectada.

## 11. Integrantes del equipo

- Luis Ángel Neri Velázquez.
- Celeste Zoraya Ortiz Aguilar.
- María José Moreno Reyes.
- Allisson Vanessa López Zapata.

## 12. Control de versiones

El proyecto utiliza Git y GitHub para administrar los cambios realizados durante el desarrollo.

El repositorio permite almacenar el código fuente, organizar las modificaciones y colaborar entre los integrantes del equipo mediante ramas y solicitudes de integración (*Pull Requests*).

## 13. Conclusión

El desarrollo de TODO List permite aplicar conocimientos de programación móvil, almacenamiento de información, comunicación con servicios web y diseño de interfaces.

La aplicación busca ofrecer una herramienta sencilla para organizar actividades y administrar tareas, integrando diferentes tecnologías de Android para mejorar su funcionamiento y utilidad.
