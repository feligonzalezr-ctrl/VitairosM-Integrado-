url: https://github.com/feligonzalezr-ctrl/VitairosM

# VITAIROS-M – Experiencia móvil de orientación y acompañamiento (MVP académico)

Proyecto de **DSY1105 Desarrollo de Aplicaciones Móviles (DuocUC)**, basado en el caso VITAIROS-M (VITAIROS SpA, CITT Duoc UC Valparaíso). Incluye la **Evaluación Parcial 4**: integración con microservicios Spring Boot, API externa, pruebas unitarias y APK firmado.

**Integrantes:** Felipe Gonzalez · **Equipo N°:** 17

> MVP con datos ficticios o sintéticos. VITAIROS-M no diagnostica, no entrega terapia ni reemplaza la atención profesional.

## Pantallas implementadas
1. **Onboarding y acceso demo:** límites éticos, aceptación explícita, registro, login y "Ingresar como Usuario Demo".
2. **Home de continuidad:** saludo, check-in de hoy, "Tu próximo paso", próxima cita, historial y acceso a ayuda urgente.
3. **Check-in emocional e historial:** 5 niveles de ánimo (solo el ánimo es obligatorio), categoría, etiquetas, energía y nota; bitácora cronológica con resumen de 7 días; editar y eliminar.
4. **Orientación conversacional:** chat con respuestas rápidas guiado por un árbol de decisiones fijo, que termina en "Tu próximo paso". Incluye respiración guiada animada.
5. **Profesionales y citas ficticias:** catálogo con filtro, horarios simulados, motivo, autorización de guía de contexto, estados de la cita (Solicitada, Confirmada, Reprogramada, Cancelada, Realizada) y vista profesional de prueba.

## Seguridad y ética
- Botón **Ayuda urgente** visible en las pantallas principales.
- **Protocolo de crisis:** si el chat o la nota del check-in contienen expresiones críticas, se interrumpe el flujo y se muestra una pantalla de alta prioridad con llamadas de un toque (*4141, Salud Responde, SAMU) y contacto de persona de confianza (mensaje automático simulado).
- Los números oficiales **deben verificarse antes de cualquier despliegue real**. La detección de expresiones críticas es una demo y no sustituye una validación clínica.
- Bloqueo local opcional con PIN de 4 dígitos (el hash del PIN se guarda solo en el teléfono, nunca en el servidor). Gráficos y mensajes sin diagnóstico ni puntajes de salud mental.

## Arquitectura (MVVM + microservicios)
```
App Android (Compose + MVVM)                         Backend (Spring Boot 3, Java 17, H2)
ui/  ->  viewmodel/  ->  data/ (repositorios)  --Retrofit-->  usuarios-service  :8081  (usuarios, BCrypt)
                                               --Retrofit-->  checkins-service :8082  (check-ins)  --HTTP--> usuarios-service
                                               --Retrofit-->  citas-service    :8083  (profesionales, citas) --HTTP--> usuarios-service, checkins-service
                                               --Retrofit-->  API externa Open-Meteo (https, clima)
```
- `data/`: modelos (`Modelos.kt`), `Repositorios.kt`, `SesionLocal` (sesión y PIN locales), `Mocks` (solo contenido fijo: textos y árbol de conversación) y `remote/RetrofitService.kt` (4 clientes Retrofit).
- `viewmodel/`: `AuthViewModel`, `CheckInViewModel`, `CitasViewModel`, `ClimaViewModel`, `ChatViewModel` y `FabricaVM`.
- `ui/`: pantallas en Jetpack Compose (Material 3, identidad VITAIROS-M), con estados de carga, error y **Reintentar**.
- `util/`: `Validador`, `Seguridad`, `ClimaTexto`, `Recursos` (llamadas y notificaciones).
- Room se eliminó: la persistencia ahora es remota (microservicios). En el teléfono solo queda la sesión y el PIN.

## Microservicios (carpeta `backend/`)
| Servicio | Puerto | Base de datos | Endpoints principales |
|---|---|---|---|
| usuarios-service | 8081 | H2 `usuariosdb` | `POST /api/usuarios/registro` · `POST /api/usuarios/login` · `GET/PUT /api/usuarios/{email}` · `GET /api/usuarios/ping` |
| checkins-service | 8082 | H2 `checkinsdb` | `GET/POST /api/checkins` · `GET/PUT/DELETE /api/checkins/{id}` · `GET /api/checkins/conteo` · `GET /api/checkins/ping` |
| citas-service | 8083 | H2 `citasdb` | `GET /api/profesionales` · `GET/POST /api/citas` · `PUT /api/citas/{id}` · `PUT /api/citas/{id}/estado` · `GET /api/citas/profesional` |

- Validaciones en el servidor (Bean Validation) equivalentes a `Validador.kt`; códigos 201/400/401/403/404/409.
- Comunicación entre servicios: checkins-service y citas-service validan al usuario en usuarios-service; citas-service consulta a checkins-service el resumen de 7 días **solo si la persona autorizó la guía** (vista profesional).
- Datos sintéticos de demostración (se crean solos): `demo@vitairos.cl / demo123`, `profesional@vitairos.cl / demo123`, 4 profesionales ficticios y registros de ejemplo.
- Consola de cada base: `http://localhost:808X/h2-console` (JDBC `jdbc:h2:file:./data/<nombre>`; usuario `sa`, sin clave).

## API externa
| Método | URL | Uso |
|---|---|---|
| GET | `https://api.open-meteo.com/v1/forecast?latitude=-33.05&longitude=-71.62&current=temperature_2m,weather_code&timezone=America/Santiago` | Tarjeta "Tu día en Valparaíso" del Home: temperatura, estado del cielo y una sugerencia amable (sin API key). Si falla, el resto de la app sigue funcionando. |

## Recursos nativos
- **Marcador telefónico** (llamada de un toque a canales de ayuda y persona de confianza).
- **Notificaciones** con permiso en tiempo de ejecución y programación con AlarmManager (check-in diario y aviso 2 horas antes de una cita).

## Cómo ejecutar
**Requisitos:** JDK 17+, Android Studio (JDK 17), emulador o celular con API 24+.

1. **Microservicios** (primero `usuarios-service`). Cada uno trae `mvnw.cmd` (no hace falta instalar Maven en Windows).
   - Windows: doble clic en `backend/iniciar-servicios.bat` (abre tres ventanas). A mano: `cd backend\usuarios-service` → `.\mvnw.cmd spring-boot:run`, y lo mismo en `checkins-service` y `citas-service`.
   - Linux/Mac (con Maven): `backend/iniciar-servicios.sh`.
   - La primera vez descarga librerías (varios minutos). Cada servicio debe terminar con `Started ...Application`.
   - Comprobar: `http://localhost:8081/api/usuarios/ping`, `http://localhost:8082/api/checkins/ping` y `http://localhost:8083/api/citas/ping` deben mostrar `{"estado":"ok"}`.
2. **App:** abrir la carpeta en Android Studio, esperar el Gradle Sync y ejecutar (▶). El emulador llega al PC con `10.0.2.2` (objeto `ApiConfig` en `data/remote/RetrofitService.kt`). Con celular físico, cambiar esas URLs por la IP del PC en la WiFi.
3. Probar con **Ingresar como Usuario Demo**, o entrar como profesional con `profesional@vitairos.cl / demo123`.
4. Para ver el protocolo de crisis, escribe una frase como "no quiero vivir" en el chat o en la nota del check-in (solo para pruebas); funciona aunque el servidor esté caído.
5. **Pruebas unitarias:** `./gradlew test` (o clic derecho en `app/src/test` → *Run Tests with Coverage* para ver el % de cobertura).

### Si la app dice "no hay conexión con el servidor"
1. `java -version` debe ser 17 o superior.
2. Verifica que los tres servicios estén encendidos (URLs de ping de arriba).
3. En la pantalla inicial de la app toca **"Probar conexión con el servidor"**: muestra el motivo exacto.
4. Si cambias un puerto, cámbialo en `application.properties` y en `ApiConfig`.

### Generar el APK firmado
```bash
# 1) Crear la llave (.jks) una sola vez
keytool -genkeypair -v -keystore keystore/vitairos.jks -alias vitairos -keyalg RSA -keysize 2048 -validity 10000
# 2) Copiar keystore.properties.example -> keystore.properties y poner tus contraseñas
# 3) Compilar el release firmado
./gradlew assembleRelease
# Resultado: app/build/outputs/apk/release/app-release.apk  (copiarlo a la carpeta entrega/)
```
Alternativa gráfica: *Build → Generate Signed App Bundle / APK → APK*. La firma se configura en `app/build.gradle.kts` (`signingConfigs`).

### Capturas (agregar en `docs/capturas/`)
- `![APK firmado](docs/capturas/apk.png)` · `![Llave jks](docs/capturas/jks.png)`

## Pruebas unitarias
JUnit 4 + MockK + kotlinx-coroutines-test sobre `Validador`, `Seguridad`, `ClimaTexto`, los repositorios (códigos HTTP y errores de red) y los ViewModels (Auth, CheckIn, Citas, Clima, Chat). La red se simula con mocks.

## Limitaciones conocidas
- Ya no hay modo offline para check-ins y citas (la persistencia es remota); sin conexión se muestra "Pendiente de sincronizar" y el botón Reintentar. El protocolo de crisis sí funciona sin conexión.
- Autenticación simplificada de demostración (sin tokens JWT); datos exclusivamente ficticios.

## Marca
Colores, gradiente y logo según el *Manual de identidad visual VITAIROS-M v3.0*. El logo se usa como imagen, sin reescribirlo. La tipografía Outfit no está incluida: se usa la fuente del sistema.
