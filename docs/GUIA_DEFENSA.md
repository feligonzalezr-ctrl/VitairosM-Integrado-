# Guía para la defensa individual (sin IA)

## Recorrido de un check-in (para explicar la arquitectura)
`CheckIn.kt` (pantalla) → `CheckInViewModel.guardar()` (valida con `Validador`; si la nota es crítica, lo detecta localmente) → `CheckInRepository.crear()` → `CheckInsApi` (Retrofit, `POST api/checkins`)
→ `CheckInController.crear()` (checkins-service) → `UsuarioClient.existe()` (pregunta a usuarios-service) → JPA → H2. Luego `listar()` vuelve a pedir la bitácora y `Historial` la muestra.

## Modificación 1: campo nuevo en el check-in (ej. `horasSueno`)
1. `backend/checkins-service/.../CheckIn.java`: `private Integer horasSueno;` + getter/setter; copiarlo en `CheckInController.actualizar`.
2. Reiniciar checkins-service (`ddl-auto=update` crea la columna).
3. App `data/Modelos.kt`: `val horasSueno: Int? = null` en `CheckIn`.
4. `CheckInViewModel`: estado, `nuevo()`, `editar()` y el `CheckIn(...)` de `guardar()`.
5. Pantalla `CheckIn.kt`: un campo nuevo; `Historial` lo muestra.
6. Test: caso en `CheckInViewModelTest`.

## Modificación 2: endpoint nuevo (ej. cantidad de citas de un usuario)
1. `CitaRepository.java`: `long countByUsuarioEmail(String email);`
2. `CitaController.java`: `@GetMapping("/conteo") public Long conteo(@RequestParam String usuarioEmail) {...}`
3. App `RetrofitService.kt` (`CitasApi`): `@GET("api/citas/conteo") suspend fun conteo(@Query("usuarioEmail") email: String): Long`
4. `Repositorios.kt` → ViewModel → pantalla.

## Modificación 3: nueva validación
`Validador.kt` (y la anotación equivalente en el servidor) + mensaje + caso en `UtilTest`.

## Modificación 4: corregir un error
URL o puerto equivocado (`ApiConfig` / `application.properties`), nombre de campo distinto entre app y servidor, `@PUT` mal escrito. Lee el Logcat (filtro `OkHttp`) y la consola de Spring.

## Preguntas probables
- **¿Por qué MVVM?** Separa UI, estado y datos; el ViewModel sobrevive a rotaciones; la lógica se prueba sin pantalla.
- **¿Qué hace `RetrofitService` y por qué 4 baseUrl?** Construye los clientes: 3 microservicios propios (http local) y 1 API externa (https).
- **¿Diferencia entre API externa y microservicio?** El microservicio es nuestro (modelo, endpoints, BD); Open-Meteo es de un tercero y solo la consumimos. Si falla, `ClimaViewModel` captura el error y la app sigue.
- **¿Qué es `10.0.2.2`?** El `localhost` del PC visto desde el emulador.
- **¿Por qué `usesCleartextTraffic`?** Los servicios locales usan http y Android lo bloquea por defecto.
- **¿Cómo se protege la contraseña?** BCrypt en el servidor; la app no la guarda. El PIN de bloqueo es local (hash SHA-256 en SharedPreferences) y nunca viaja.
- **¿Por qué citas-service llama a otros servicios?** Valida al usuario y arma la vista profesional (alias + check-ins de 7 días solo si hay autorización): comunicación entre microservicios.
- **¿Por qué el protocolo de crisis funciona aunque el servidor falle?** La detección es local y `guardar()` llama a `alExito(true)` también en el `catch`.
- **¿Qué se mockea en las pruebas?** Repositorios/APIs, `SesionLocal` (FakeSesion) y `ProgramadorAvisos`: se prueba solo la lógica sin red ni Android.
- **¿Qué hace `MainDispatcherRule`?** Reemplaza `Dispatchers.Main`, que no existe en pruebas JVM.
- **¿Cómo se firma el APK?** `keytool` crea el .jks → `keystore.properties` → `signingConfigs` en `app/build.gradle.kts` → `assembleRelease`.
- **¿Por qué se quitó Room?** La persistencia pasó a ser remota; se pierde el modo offline (limitación documentada).
