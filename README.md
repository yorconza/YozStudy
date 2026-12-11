# YozStudy

**Planificador de rutinas de estudio con mapa de lugares donde mejor rendís.**

## Descripción de la idea

YozStudy es una aplicación móvil Android que ayuda a estudiantes a organizar su rutina de estudio en bloques por materia, con duración, prioridad y estado. Además de planificar el tiempo, permite registrar dónde se estudia (biblioteca, café, casa, universidad) y calificar cada lugar según su ambiente (silencio, wifi, comodidad), de modo que la persona descubra en qué lugares rinde más. También permite adjuntar fotos de apuntes o de la pizarra a cada bloque de estudio.

**Problemática que resuelve:** muchos estudiantes no tienen una idea clara sobre qué rutina de estudio y qué condiciones les convienen para un mejor aprendizaje. La aplicación les da un plan visible, filtrable y con evidencia de sus avances.

**Público objetivo:** estudiantes de colegio, universidad o autodidactas.

## Video Demo

* **Demostración completa de YozStudy :** [Ver video en Google Drive](https://drive.google.com/file/d/1oNbxcxQfjakENvs4nqZpJ81XBBmAsHok/view?usp=sharing)
*

## Integrante

| Nombre | Rol |
|---|---|
| Yordi Contreras Zamora | Estudiante |

## Funcionalidades

| Requisito | Estado | Detalle de implementación en YozStudy |
|---|---|---|
| **CRUD del sistema** | Implementado | Creación, lectura, edición y eliminación completa de bloques de estudio (`StudyBlocksFormActivity` y `StudyBlockDetailActivity`) con materia, tema, duración, prioridad, horario, lugar y estado (`PENDING` / `DONE`), incluyendo diálogos de confirmación al actualizar o borrar. |
| **Base de datos local** | Implementado | Persistencia local funcional implementada mediante **Room (SQLite)** (`AppDatabase`, entidades, DAOs y repositorio en `ServiceLocator`) para guardar y consultar bloques, materias y lugares entre sesiones. |
| **Filtros por estado (Pendiente / Hecho)** | Implementado | Filtrado en tiempo real en `MainActivity` mediante píldoras de estado (**All**, **Pending**, **Done**) con contadores dinámicos. **Pendiente:** filtrar por materia, día de la semana, prioridad y ordenamiento. |
| **Perfil de usuario** | Implementado (básico) | Vista básica (`ProfileActivity`) de solo lectura conectada a Room que muestra el nombre, total de bloques y lugar activo, junto con la barra de navegación inferior (**Rutina**, **Mapa**, **Perfil**). **Pendiente:** implementar el perfil al 100 % (edición de datos del usuario, metas y preferencias). |
| **Mapa y navegación del mapa** | Pendiente | `StudyPlacesActivity` muestra únicamente la tarjeta con indicadores del lugar (silencio, Wi-Fi, comodidad) sobre un fondo simulado; no se completó la navegación interna del mapa ni se integró la **API de Mapas** (Google Maps SDK / OSMdroid). |
| **Consumo de API-REST** | Pendiente | Toda la información se gestiona de forma local con Room; no se llegó a implementar la integración con una **API-REST** remota. |
| **Acceso a cámara o galería** | Pendiente | No se integró la captura ni selección de fotografías de apuntes o pizarra en los bloques de estudio. |

## Pantallas y mockups

### 1. Inicio / Mi rutina
Lista de bloques de estudio del día con barra de progreso y botón flotante para agregar.

![Inicio](docs/mocks/1_inicio.png)

### 2. Lista con filtros
Chips de filtro (materia, día, prioridad, estado) y ordenamiento.

![Filtros](docs/mocks/2_filtros.png)

### 3. Crear / editar bloque
Formulario con materia, tema, duración, prioridad, lugar y foto adjunta (cámara o galería).

![Formulario](docs/mocks/3_formulario.png)

### 4. Detalle del bloque
Información completa, foto adjunta, lugar y botones de editar y borrar.

![Detalle](docs/mocks/4_detalle.png)

### 5. Mapa de lugares
Marcadores de lugares de estudio con su calificación.

![Mapa](docs/mocks/5_mapa.png)

### 6. Diálogos
Confirmar borrado, elegir hora y calificar el lugar.

<img src="docs/mocks/6_dialogos.png" alt="Diálogos" width="280">

> **Nota sobre los mockups:** Las imágenes mostradas en esta sección corresponden únicamente a los bocetos iniciales de diseño y planificación; no son alusivas ni representan la interfaz visual ni las funcionalidades implementadas en la versión final de la aplicación.

### Buenas prácticas de UX consideradas

- Navegación simple con barra inferior (Rutina, Mapa, Perfil).
- Un solo botón de acción principal por pantalla.
- Confirmación antes de acciones destructivas.
- Estados vacíos con mensaje claro ("Aún no tenés bloques de estudio").
- Colores y tamaños de texto con buen contraste y legibilidad.
- Retroalimentación visual al completar un bloque (progreso del día).

## Tecnologías

- **Lenguaje:** Kotlin
- **IDE:** Android Studio
- **Base de datos local:** Room (SQLite)
- **Mapas:** Google Maps SDK / OSMdroid *(pendiente)*
- **Red / API:** API-REST *(pendiente)*
- **Cámara y galería:** ActivityResult API / CameraX *(pendiente)*
- **Arquitectura:** MVVM / Repository Pattern

## Estructura del repositorio

```text
YozStudy/
├── app/                # Código fuente de la aplicación Android
├── docs/
│   └── mocks/          # Imágenes de los mockups
└── README.md