# Plan EP4 – Trello y GitHub (Equipo 17)

> Los commits y tarjetas deben reflejar trabajo REAL de cada integrante (IE 3.3.2). Repártanse las tareas, háganlas en su máquina y revisen el código del otro antes de unir ramas.

## Tarjetas (Por hacer · En progreso · En revisión · Hecho)
| Tarjeta | Responsable sugerido |
|---|---|
| Diseñar el modelo de datos remoto (Usuario, CheckIn, Profesional, Cita) | Ambos |
| usuarios-service: entidad, registro, login con BCrypt, perfil | Integrante 1 |
| checkins-service: CRUD, validación de usuario, conteo | Integrante 1 |
| citas-service: profesionales, citas, estados, vista profesional | Integrante 1 |
| Retrofit: RetrofitService + interfaces + repositorios | Integrante 2 |
| Migrar Auth, CheckIn y Citas de Room a repositorios | Integrante 2 |
| Pantallas: estados de carga/error y botón Reintentar | Integrante 2 |
| API externa Open-Meteo + tarjeta de clima en el Home | Integrante 1 |
| Pruebas unitarias: Validador, Seguridad, ClimaTexto, repositorios | Integrante 1 |
| Pruebas unitarias: ViewModels | Integrante 2 |
| Generar .jks y APK firmado | Ambos |
| README y capturas | Ambos |
| Revisión cruzada (cada uno explica lo que no hizo) | Ambos |

## Commits sugeridos
- feat(backend): crear usuarios-service con registro, login (BCrypt) y perfil
- feat(backend): crear checkins-service con CRUD y validación de usuario
- feat(backend): crear citas-service con profesionales, citas y vista profesional
- feat(app): agregar Retrofit y RetrofitService con 4 clientes
- feat(app): crear repositorios, SesionLocal y fabrica de ViewModels
- refactor(app): migrar Auth, CheckIn y Citas de Room a microservicios
- feat(app): consumir API externa Open-Meteo y mostrar clima en el Home
- feat(ui): agregar estados de carga, errores de conexión y Reintentar
- test: pruebas de Validador, Seguridad, ClimaTexto y repositorios
- test: pruebas de ViewModels (Auth, CheckIn, Citas, Clima, Chat)
- chore: configurar firma del APK (build.gradle.kts) y agregar jks
- docs: actualizar README para EP4

## Ramas
`main` · `develop` · `feature/backend-usuarios` · `feature/backend-checkins` · `feature/backend-citas` · `feature/retrofit` · `feature/api-externa` · `feature/tests`. PR de cada feature a `develop`, revisado por el otro integrante.

## Entrega
1. Repositorio GitHub (https://github.com/feligonzalezr-ctrl/VitairosM) con acceso al docente.
2. Subir el mismo código (zip) al enlace AVA grupal (un integrante).
3. Cada integrante activa su enlace AVA individual (nombre, apellido, N° de equipo, nombre de la app).
4. **No tocar el repositorio después de la fecha límite.**
