# P4 · Entrega de ATDD, TDD y pruebas orientadas a objetos

**Caso de estudio:** propuestas de entrenamiento para sesiones programadas en dojos · [Enunciado](docs/enunciado/ENUNCIADO.md) · [Contrato de aceptación](docs/enunciado/02-aceptacion.md) · [Laboratorio HU-01](docs/enunciado/04-laboratorio-hu01.md)

## 1. Grupo, repositorio y estado

| Campo | Información |
|---|---|
| Integrantes | Adrián Martínez Zamora ([@adrimmz04](https://github.com/adrimmz04)). Entrega individual |
| Repositorio | https://github.com/adrimmz04/CalSo-Practicas-Adrian |
| Rama de integración / commit final | `main` / *pendiente* |
| Ruta de proyecto Maven | [`P4/`](.) (`mvn -f P4/pom.xml clean verify` desde la raíz del repositorio) |
| Fecha y versión de entrega | *pendiente* |
| Resultados de ejecución final | *pendiente* |
| Workflow GitHub Actions | [`.github/workflows/p4-ci-sonar.yml`](../.github/workflows/p4-ci-sonar.yml) · ejecución final *pendiente* |
| SonarQube / Quality Gate CalSo | *pendiente* |

**Resumen de lo entregado:** *en curso.* La etapa 1 está completa: HU-01 (siete escenarios, integrada en `main` con el PR #1) y HU-02 (seis escenarios BDD-04, 05 y 05a–d) en la rama `p4-hu02`, último commit de código [`048befa`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/048befafe4342e7570c37641ac4746a622d9a897). La regresión da 99 pruebas en GREEN (86 JUnit y 13 escenarios Cucumber). HU-03 está pendiente.

**Uso de herramientas de IA:** el enunciado permite usar asistentes de IA como ayuda. Se ha utilizado Claude (IA de Anthropic) para proponer el código de las pruebas y de producción de cada paso del ciclo ATDD/TDD, siguiendo el contrato de aceptación y el laboratorio. Cada paso se ha aplicado por separado, se ha ejecutado en Eclipse o Maven, se ha observado su resultado real (`undefined`, `pending`, RED o GREEN) y solo entonces se ha hecho el commit con el mensaje de la convención. El autor ha revisado el código y es responsable de explicarlo.

## 2. Plan de trabajo y dependencias

Entrega individual: la misma persona realiza las dos etapas en el orden del enunciado. Cada etapa se desarrolla en su propia rama y se integra en `main` mediante un *pull request* con *merge commit* (sin *squash*), cuando la regresión completa está en GREEN.

| Incremento / HU / escenario | Responsable | Revisor | Dependencia y condición de inicio | Rama / PR | Estado |
|---|---|---|---|---|---|
| **Etapa 1: HU-01** (BDD-01a–d, 02, 02b, 03) | Adrián Martínez | — (individual) | Proyecto base compila | `p4-hu01` / PR a `main` | GREEN en [`8a4e57f`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/8a4e57f41092cc9313b935f10315580ee5a5fd3d) · [UML HU-01](docs/uml/hu01.md) |
| **Etapa 1: HU-02 hasta BDD-05d** (BDD-04, 05, 05a–d) | Adrián Martínez | — | Commit de fin de HU-01 integrado y GREEN | `p4-hu02` / PR de relevo a `main` | GREEN en [`048befa`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/048befafe4342e7570c37641ac4746a622d9a897) · [UML HU-02](docs/uml/hu02.md) |
| **Etapa 2: HU-03** (BDD-06–09, 10–12 y 13d) | Adrián Martínez | — | **Commit GREEN de relevo de la etapa 1** | `p4-hu03` / *PR final pendiente* | *pendiente* |
| **HU-03: límites 15/15, 12/18, 18/12, 11/19 y 19/11 en JUnit** | Adrián Martínez | — | Dominio del ejercicio combinado | `p4-hu03` | *pendiente* |

**Commit de relevo de la etapa 1:** [`048befa`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/048befafe4342e7570c37641ac4746a622d9a897) (`ATDD-FEAT HU-02 BDD-04+BDD-05`), con 99 pruebas y 13 escenarios en GREEN, integrado en `main` mediante el PR de `p4-hu02` con *merge commit*. La etapa 2 (HU-03) parte de ese estado integrado. **UML de HU-02:** [docs/uml/hu02.md](docs/uml/hu02.md).

**Incidencias de coordinación:** ninguna (entrega individual).

## 3. Política de commits y técnica elegida de auditoría

**Técnica elegida:** historial de hitos por escenario más tabla de hashes. Cada escenario BDD se recorre con commits reales en el momento en que se produce cada fase, y el apartado 5 enlaza cada hito con su hash, la prueba ejecutada y el resultado observado.

**Política adoptada antes del trabajo:**

1. **Granularidad:** un commit por fase lógica. La especificación Gherkin, el *glue* pendiente, cada prueba JUnit nueva, su implementación mínima, cada refactorización y la automatización final de los pasos van en commits separados. Nunca se mezclan en un mismo commit una prueba nueva y el código que la hace pasar.
2. **Mensajes:** `TIPO HU-XX BDD-YY: descripción en español`, con los tipos `ATDD-TEST`, `ATDD-FEAT`, `TDD-TEST`, `TDD-FEAT` y `TDD-REFACTOR`. Si un cambio afecta a varios escenarios se concatenan con `+` (por ejemplo `BDD-02+BDD-03`). Los commits de infraestructura que no pertenecen al ciclo (proyecto base, workflow, documentación) llevan el prefijo `P4 -`.
3. **RED auténtico:** el commit `TDD-TEST` se hace después de ejecutar la prueba nueva y observar que falla, antes de escribir código de producción. En la tabla del apartado 5 se indica el tipo de RED: **RED de compilación** (la prueba usa una clase o un método que aún no existe) o **RED de aserción** (compila y la aserción falla). Un fallo del entorno (dependencias, Eclipse, Maven) no se registra como RED.
4. **GREEN mínimo:** el commit `TDD-FEAT` se hace tras ejecutar la prueba y comprobar GREEN junto con todas las anteriores (Run As > JUnit Test sobre `src/test/java` o `mvn -f P4/pom.xml test`).
5. **REFACTOR:** solo cuando hay una mejora real de diseño (por ejemplo, trasladar una regla al dominio o unificar un contrato). Se comprueba la regresión en GREEN antes y después, y código y pruebas afectadas van en un único commit lógico. No se fuerzan refactorizaciones.
6. **ATDD exterior:** el escenario Gherkin se versiona antes del código (`ATDD-TEST`, con Cucumber en `undefined`), después el *glue* pendiente (`ATDD-TEST`, en `pending`) y, cuando todos sus `Then` comprueban el resultado real y el escenario está en GREEN, la automatización (`ATDD-FEAT`). `undefined` y `pending` son estados del ciclo exterior, no RED de una regla de negocio. Las pruebas que ya pasan con el código existente (valores límite que la regla ya cubre) se registran como caracterización o triangulación, sin provocar fallos artificiales.
7. **Conservación y auditoría:** no se usa `squash`, `rebase`, `amend` ni `force-push` sobre commits que se presentan como evidencia. Los commits en RED o `pending` viven en la rama de trabajo; `main` solo recibe la rama completa en GREEN mediante PR con *merge commit*. Para revisar un hito: `git show HASH -- P4/` y `git diff HASH_A HASH_B -- P4/`; en GitHub, el historial de la rama y la ejecución de Actions del PR.
8. **Excepciones a la política:** una. El commit [`44a5a04`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/44a5a04197cb3e19a383b13cd5cd6ea01e766911) (`ATDD-TEST` de los rechazos) incluye, además de la *feature* y del *glue* pendiente, un ajuste de configuración en `RunCucumberTest`: las filas de cada *Scenario Outline* se nombran con su escenario (`BDD-02b - ...`) en lugar de `Example #1.2`. Sin él, Surefire confundía filas de *outlines* distintos con el mismo nombre y contaba 50 pruebas en vez de 52. No cambia ninguna regla ni ningún resultado de Cucumber; solo el informe.

**Ejemplo real explicado:** [`f6c3306`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/f6c3306f8aeab9ebde1cdd0b8dd184344be6c5d4) (`TDD-TEST HU-01 BDD-01a: exigir aceptación de una propuesta de 45 minutos`) es un **RED de compilación**: el test usa `RegisterTrainingProposalUseCase`, que aún no existía, y Maven se detiene en `testCompile` con `cannot find symbol: class RegisterTrainingProposalUseCase`. El siguiente commit, [`d3bbc6b`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/d3bbc6b3fa8491589efa09a7f407d3523168a137), es su GREEN mínimo. Como ejemplo de **RED de aserción**, [`349e06c`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/349e06c060f233d230ecf639127f85a275f7564a): el test de duración cero compila, pero falla con `Multiple Failures (2 failures)` porque la propuesta se aceptaba (`expected: <false> but was: <true>`) y se guardaba.

## 4. Reglas de negocio y especificación ATDD

| Regla | HU | Escenario BDD y feature | Datos representativos/límites | Resultado observable acordado | Estado |
|---|---|---|---|---|---|
| RG-01 · Una propuesta básica se acepta si su duración cabe en el máximo de la sesión programada (límite superior inclusivo) | HU-01 | BDD-01a ([línea 3](src/test/resources/features/hu01-register-proposal.feature#L3)); BDD-01b, 01c, 01d (*Scenario Outline*, [línea 9](src/test/resources/features/hu01-register-proposal.feature#L9)) | SES-001 de DOJO-01, máximo 60: 45, 59, 60 y 1 minutos | Aceptada; recuperable con su duración, `dojoId = DOJO-01` y `sessionId = SES-001` | GREEN |
| RG-02 · Una duración que supera el máximo de la sesión se rechaza | HU-01 | BDD-02 y BDD-02b (*Scenario Outline*, [línea 21](src/test/resources/features/hu01-register-proposal.feature#L21)) | 75 (partición de exceso) y 61 (valor inmediatamente superior) | Rechazada con `PROPOSAL_EXCEEDS_AVAILABLE_DURATION`; no registrada para SES-001 | GREEN |
| RG-03 · La duración debe ser positiva | HU-01 | BDD-03 ([línea 32](src/test/resources/features/hu01-register-proposal.feature#L32)) | 0 minutos | Rechazada con `INVALID_PROPOSAL_DURATION`; no registrada | GREEN |
| RG-04 · Una propuesta detallada combina ejercicios técnicos y físicos; si todos cumplen, se registra y se recupera con ellos | HU-02 | BDD-05a ([línea 8](src/test/resources/features/hu02-add-exercises.feature#L8)) | TECHNICAL 25 (BO) + PHYSICAL 20 (LOW) = 45 en SES-001 | Aceptada; recuperable con sus dos ejercicios, 45 minutos y sus referencias | GREEN |
| RG-05 · La lista de una propuesta detallada no puede estar vacía | HU-02 | BDD-05c ([línea 28](src/test/resources/features/hu02-add-exercises.feature#L28)) | Lista vacía, 45 declarados | Rechazada con `EXERCISES_REQUIRED`; no registrada | GREEN |
| RG-06 · Cada ejercicio dura más de 0 minutos | HU-02 | BDD-05d ([línea 33](src/test/resources/features/hu02-add-exercises.feature#L33)); el caso negativo, solo en JUnit | 0 + 45 = 45; −5 + 50 = 45 | Rechazada con `INVALID_EXERCISE_DURATION`; no registrada | GREEN |
| RG-07 · La suma de los ejercicios coincide con la duración declarada | HU-02 | BDD-05b ([línea 20](src/test/resources/features/hu02-add-exercises.feature#L20)) | Declara 50; ejercicios 25 + 20 | Rechazada con `EXERCISE_DURATION_MISMATCH`; no registrada | GREEN |
| RG-08 · Intensidad permitida por nivel: BEGINNER LOW; INTERMEDIATE LOW/MEDIUM; ADVANCED todas | HU-02 | BDD-05 ([línea 50](src/test/resources/features/hu02-add-exercises.feature#L50)); tabla completa en `IntensityTest` | PHYSICAL 45 HIGH en SES-001 (BEGINNER) | Rechazada con `INTENSITY_NOT_ALLOWED`; no registrada | GREEN |
| RG-09 · Todas las armas requeridas por un técnico deben estar en el dojo (el conjunto puede estar vacío) | HU-02 | BDD-04 ([línea 41](src/test/resources/features/hu02-add-exercises.feature#L41)) | TECHNICAL 45 con NUNCHAKU; DOJO-01 tiene BO y KATANA | Rechazada con `REQUIRED_WEAPON_UNAVAILABLE`; no registrada | GREEN |
| RG-10 · Orden de validación (CA-02.1c): duración global → lista → duración individual → suma → intensidad → armas | HU-02 | Solo JUnit, como permite el contrato (`RegisterDetailedTrainingProposalTest`) | Combinaciones de dos infracciones a la vez | Se comunica el primer motivo de la secuencia | GREEN |

**Acuerdos y dudas:** se sigue el contrato confirmado de [02-aceptacion.md](docs/enunciado/02-aceptacion.md) sin añadir requisitos (no se validan IDs duplicados, horarios ni sesiones inexistentes). Los cuatro casos admitidos se agrupan en un *Scenario Outline* y los dos excesos en otro, como permite el acuerdo de agrupación, porque cada fila ejecuta las mismas comprobaciones completas. BDD-03 queda como escenario individual para hacer explícita una regla distinta. Los valores 59, 60 y 1 pasaron sin cambios de código: se registraron como triangulación, sin forzar un RED.

En HU-02 la *feature* usa un `Background` con el contexto común (SES-001 BEGINNER de 60 minutos, DOJO-01 con BO), comprobado contra el catálogo real. Cada escenario de rechazo tiene un único incumplimiento, como fija el contrato. La propuesta básica de HU-01 se registra con `register` y la detallada con `registerDetailed`: así se distingue «sin ejercicios especificados» (válida) de «lista vacía» (BDD-05c, rechazada) sin reescribir HU-01.

### 4.1. Historial de hitos de HU-01 (rama `p4-hu01`)

Cada fila es un commit real, hecho después de ejecutar `clean verify` en Eclipse (Maven) y observar el resultado indicado. «Pruebas» es el total de Surefire (JUnit + escenarios Cucumber).

| # | Commit | Mensaje | Resultado observado |
|---|---|---|---|
| 1 | [`f9b7d7b`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/f9b7d7b76b2010bd895bc7faaa84b72d2f689a9d) | ATDD-TEST HU-01 BDD-01a: definir escenario y suite de aceptación | Cucumber `1 undefined`; 44 pruebas, 1 en rojo |
| 2 | [`e8b06f8`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/e8b06f8ae37f8e335fb4703aea7d6802a886db40) | ATDD-TEST HU-01 BDD-01a: preparar glue pendiente de implementación | Cucumber `1 pending`; 44 pruebas, 1 en rojo |
| 3 | [`f6c3306`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/f6c3306f8aeab9ebde1cdd0b8dd184344be6c5d4) | TDD-TEST HU-01 BDD-01a: exigir aceptación de una propuesta de 45 minutos | **RED de compilación**: `cannot find symbol: class RegisterTrainingProposalUseCase` |
| 4 | [`d3bbc6b`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/d3bbc6b3fa8491589efa09a7f407d3523168a137) | TDD-FEAT HU-01 BDD-01a: aceptar propuesta ajustada a la sesión | Test nuevo GREEN; 45 pruebas, solo el escenario pending en rojo |
| 5 | [`f273880`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/f27388061b008ec92e5dbb349e066974146f50d2) | TDD-TEST HU-01 BDD-01a: exigir recuperación de la propuesta y sus identificadores | **RED de compilación**: faltan `TrainingProposal` e `InMemoryTrainingProposalRepository` |
| 6 | [`7389b85`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/7389b8523c2680c9caf75b6892e2becc050bd52f) | TDD-FEAT HU-01 BDD-01a: guardar y recuperar propuestas mediante su repositorio | 2 tests del caso de uso GREEN; 46 pruebas, solo el pending en rojo |
| 7 | [`741cf80`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/741cf80d8d53191141c611f9e252970f6d0ae9d9) | ATDD-FEAT HU-01 BDD-01a: verificar aceptación y recuperación mediante Cucumber | `1 Scenarios (1 passed)`; 46 pruebas GREEN |
| 8 | [`0f2a66f`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/0f2a66f90bbcad5006e4052f03294b939276c98c) | ATDD-TEST HU-01 BDD-01b+BDD-01c+BDD-01d: especificar valores admitidos | Triangulación, pasan sin cambios: `4 passed`; 49 pruebas GREEN |
| 9 | [`44a5a04`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/44a5a04197cb3e19a383b13cd5cd6ea01e766911) | ATDD-TEST HU-01 BDD-02+BDD-02b+BDD-03: especificar rechazos por duración con glue pendiente | `7 Scenarios (3 pending, 4 passed)`; 52 pruebas, 3 en rojo |
| 10 | [`349e06c`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/349e06c060f233d230ecf639127f85a275f7564a) | TDD-TEST HU-01 BDD-03: exigir rechazo de una duración cero sin registro | **RED de aserción**: `Multiple Failures (2 failures)`; 53 pruebas, 1 fallo + 3 pending |
| 11 | [`6c26d8b`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/6c26d8b3cfe174fb462598d317cbba4edb59329d) | TDD-FEAT HU-01 BDD-03: impedir el registro de duración cero | JUnit GREEN; 53 pruebas, solo los 3 pending en rojo |
| 12 | [`e749e9e`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/e749e9e8178916c76ebb37b8d426f5183788d919) | TDD-TEST HU-01 BDD-02+BDD-02b: consolidar el rechazo de 75 y 61 minutos sin registro | Consolidación, pasa sin cambios; 55 pruebas, solo los 3 pending en rojo |
| 13 | [`86f59a5`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/86f59a5ca918e7ba04b01d5b2ccf78675297e919) | TDD-TEST HU-01 BDD-02+BDD-03: exigir motivos explícitos de rechazo | **RED de compilación**: faltan `RejectionReason`, `RegistrationResult` y `registerWithOutcome` |
| 14 | [`beb8eba`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/beb8ebaef3e48068e5a0f6d9380e349367d7f728) | TDD-FEAT HU-01 BDD-02+BDD-03: informar del motivo del rechazo | 7 tests del caso de uso GREEN; 57 pruebas, solo los 3 pending en rojo |
| 15 | [`64c09c6`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/64c09c6162bf97389ae880b16b7834abd2044c3c) | TDD-REFACTOR HU-01 BDD-02+BDD-03: unificar register y actualizar sus pruebas | Mismo resultado antes y después (57 pruebas, 3 pending) |
| 16 | [`a9d2ba5`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/a9d2ba5ef64a07d0770b9a62e83dae5188d5ce6e) | ATDD-FEAT HU-01 BDD-01a+…+BDD-03: completar aceptación | `7 Scenarios (7 passed)`, `28 Steps (28 passed)`; **57 pruebas GREEN** |
| 17 | [`8a4e57f`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/8a4e57f41092cc9313b935f10315580ee5a5fd3d) | TDD-REFACTOR HU-01 BDD-02+BDD-03: trasladar la regla de duración al dominio | 57 pruebas GREEN antes y después |

Para revisar un hito: `git show HASH -- P4/`; para ver la evolución entre dos: `git diff HASH_A HASH_B -- P4/`.

### 4.2. Historial de hitos de HU-02 (rama `p4-hu02`)

Mismo criterio que en 4.1. Los escenarios BDD-05b, 05d y 05 reutilizan pasos ya automatizados: su ciclo exterior es `ATDD-TEST` con el escenario **fallando de verdad** y pasan a GREEN con el `TDD-FEAT` de su regla, sin un `ATDD-FEAT` propio porque no queda *glue* por completar. BDD-05c y BDD-04 tienen un paso nuevo y cierran con su `ATDD-FEAT`.

| # | Commit | Mensaje | Resultado observado |
|---|---|---|---|
| 1 | [`cfdab90`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/cfdab90815720cb61e40835e0c3aecb8d0c627de) | ATDD-TEST HU-02 BDD-05a: definir escenario de propuesta mixta y su contexto | Cucumber `1 undefined`; 58 pruebas, 1 en rojo |
| 2 | [`3f4608a`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/3f4608a12c3050dbc5a8c413957ad46f5023452d) | ATDD-TEST HU-02 BDD-05a: preparar glue pendiente de implementación | Cucumber `1 pending`; 58 pruebas, 1 en rojo |
| 3 | [`89423a2`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/89423a2bff6d5c39695e4f6421a908166813d5d5) | TDD-TEST HU-02 BDD-05a: exigir aceptación y recuperación de una propuesta mixta | **RED de compilación**: faltan `Exercise`, `TechnicalExercise`, `PhysicalExercise`, `Intensity` y `exercises()` |
| 4 | [`aafaadb`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/aafaadbdb0ff546547aeb0d5a48f89de11f186c3) | TDD-FEAT HU-02 BDD-05a: registrar propuestas detalladas con ejercicios técnicos y físicos | Test nuevo GREEN; 59 pruebas, solo el pending en rojo |
| 5 | [`256d28a`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/256d28a04ff31a9010faebcd1b4bd8e613b27304) | TDD-REFACTOR HU-02 BDD-05a: eliminar la duplicación entre register y registerDetailed | Mismo resultado antes y después |
| 6 | [`318e8d1`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/318e8d14b28595b6a44d67331aa0bf18ab72ec47) | ATDD-FEAT HU-02 BDD-05a: verificar propuesta mixta mediante Cucumber | `8 Scenarios (8 passed)`; 59 pruebas GREEN |
| 7 | [`151fcda`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/151fcdac8541cfc1df43ff1ef9593223a5666d0d) | ATDD-TEST HU-02 BDD-05b+BDD-05c+BDD-05d: especificar rechazos de la lista de ejercicios | `11 Scenarios (2 failed, 1 pending, 8 passed)`: 05b y 05d fallan de verdad (se aceptaban), 05c pending; 62 pruebas |
| 8 | [`f7e97c7`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/f7e97c7bae5574405c5bed8f196683c6ceb77809) | TDD-TEST HU-02 BDD-05c: exigir rechazo de una lista de ejercicios vacía | **RED de compilación**: falta `EXERCISES_REQUIRED` |
| 9 | [`f314614`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/f3146144cc2547bcc9914b22fdef41aebf79a3e9) | TDD-FEAT HU-02 BDD-05c: exigir al menos un ejercicio en la propuesta detallada | 63 pruebas; siguen los 3 rojos de Cucumber |
| 10 | [`089b63e`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/089b63e63424adaa04f1cd72bafc902b9b4576be) | TDD-TEST HU-02 BDD-05d: exigir rechazo de ejercicios con duración no positiva | **RED de compilación**: falta `INVALID_EXERCISE_DURATION` |
| 11 | [`cf5eb9b`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/cf5eb9bae6f1b433e74300e6b0ee9adf8caadd2c) | TDD-FEAT HU-02 BDD-05d: rechazar ejercicios con duración no positiva | 65 pruebas; BDD-05d pasa a GREEN |
| 12 | [`f6b85b8`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/f6b85b8536b763c9c3a0b98768d4bd749198f698) | TDD-TEST HU-02 BDD-05b: exigir coherencia entre la suma de ejercicios y la duración declarada | **RED de compilación**: falta `EXERCISE_DURATION_MISMATCH` |
| 13 | [`bfc5c2c`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/bfc5c2c8c7e95fdb86245940817e7ca7362fb479) | TDD-FEAT HU-02 BDD-05b: validar la suma de duraciones de los ejercicios | 66 pruebas; BDD-05b pasa a GREEN, solo 05c pending |
| 14 | [`da392e1`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/da392e12140ea1d3934129663d5b6ef1df7d85fb) | TDD-TEST HU-02 BDD-05b+BDD-05c+BDD-05d: proteger el orden de validación de la estructura | Protección del orden, pasa sin cambios; 69 pruebas |
| 15 | [`3eebc60`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/3eebc6075abdcadabcfd815d1c1367bca6fa093c) | ATDD-FEAT HU-02 BDD-05b+BDD-05c+BDD-05d: completar aceptación de los rechazos de la lista | `11 Scenarios (11 passed)`; 69 pruebas GREEN |
| 16 | [`2b547eb`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/2b547ebeac7e36165144791fee804bf1f166a5e4) | ATDD-TEST HU-02 BDD-04+BDD-05: especificar rechazos por arma e intensidad | `13 Scenarios (1 failed, 1 pending, 11 passed)`: BDD-05 falla de verdad, BDD-04 pending; 71 pruebas |
| 17 | [`ffc54de`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/ffc54def4ab378a2d8da04fa1530e9a1d819236e) | TDD-TEST HU-02 BDD-05: exigir rechazo de intensidad no admitida para el nivel | **RED de compilación**: falta `INTENSITY_NOT_ALLOWED` |
| 18 | [`28c684d`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/28c684d789a3c2ef5c4bb28f064ac38aa9db0403) | TDD-FEAT HU-02 BDD-05: rechazar intensidades no admitidas | Mínimo (BEGINNER solo LOW); BDD-05 GREEN; 72 pruebas |
| 19 | [`970b2c5`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/970b2c590d288e0b22da2f275aab121ed0450114) | TDD-TEST HU-02 BDD-05: exigir la tabla completa de intensidades por nivel | **RED de aserción**: `IntensityTest` [6], HIGH en INTERMEDIATE, `expected: <false> but was: <true>`; 81 pruebas |
| 20 | [`5f682d6`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/5f682d6dd3f3800aeec816ed60f47f1494e7c387) | TDD-FEAT HU-02 BDD-05: completar las intensidades permitidas por nivel | Las 9 filas GREEN; 81 pruebas, solo BDD-04 pending |
| 21 | [`0fd10c5`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/0fd10c5aa2a71c1043e0e703112da2dcb159163d) | TDD-TEST HU-02 BDD-04: exigir rechazo de un arma requerida no disponible | **RED de compilación**: falta `REQUIRED_WEAPON_UNAVAILABLE` |
| 22 | [`4326895`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/4326895a85f00d2571d4c4f1c950c808486d60f0) | TDD-FEAT HU-02 BDD-04: comprobar las armas requeridas frente al dojo | 82 pruebas, solo BDD-04 pending (por su Given) |
| 23 | [`ccc7edf`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/ccc7edf0329efcf09e2614a832465f59ca1736ae) | TDD-TEST HU-02 BDD-04+BDD-05: proteger la prioridad de las restricciones y las armas opcionales | Protección, pasa sin cambios; 85 pruebas |
| 24 | [`329ec2e`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/329ec2edc4221c87185a56dea113695b5ca1e785) | TDD-REFACTOR HU-02 BDD-04+BDD-05: delegar las restricciones en cada tipo de ejercicio | Mismo resultado antes y después (85 pruebas) |
| 25 | [`447f980`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/447f9807070873dac98716079cbbe897c412a413) | TDD-TEST HU-02 BDD-04+BDD-05: probar el contrato común de Exercise y sus implementaciones | Pruebas OO, pasan; 97 pruebas |
| 26 | [`057e301`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/057e3018fb92a49b5b4944aa6f943dbcb65d9be4) | TDD-TEST HU-02 BDD-04+BDD-05a: verificar la colaboración con el repositorio mediante un mock | Mock de Mockito, pasa; 99 pruebas |
| 27 | [`048befa`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/048befafe4342e7570c37641ac4746a622d9a897) | ATDD-FEAT HU-02 BDD-04+BDD-05: completar aceptación de los rechazos por arma e intensidad | `13 Scenarios (13 passed)`, `67 Steps (67 passed)`; **99 pruebas GREEN** |

## 5. Auditoría del escenario intermedio

*Pendiente.*

## 6. UML: evolución real y decisiones OO

**Fuente de los diagramas:** Mermaid `classDiagram` en `docs/uml/`, que GitHub muestra directamente.

| Corte UML | Ruta del diagrama | Hash real del estado representado | Nuevas clases y relaciones relevantes | Test/escenario que motivó el cambio |
|---|---|---|---|---|
| Tras HU-01 | [docs/uml/hu01.md](docs/uml/hu01.md) | [`8a4e57f`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/8a4e57f41092cc9313b935f10315580ee5a5fd3d) | `RegisterTrainingProposalUseCase`; `TrainingProposal` con referencias a dojo y sesión y la regla `rejectionReasonFor`; puerto `TrainingProposalRepository` y adaptador en memoria; `RegistrationResult` y `RejectionReason` | BDD-01a (aceptación y recuperación), BDD-02/BDD-03 (motivos de rechazo) y los dos refactor |
| Tras HU-02 | [docs/uml/hu02.md](docs/uml/hu02.md) | [`048befa`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/048befafe4342e7570c37641ac4746a622d9a897) | Interfaz `Exercise` con `TechnicalExercise` y `PhysicalExercise` (records); `Intensity`; la propuesta agrega su lista de ejercicios; `detailedRejectionReasonFor` con el orden de CA-02.1c; restricciones polimórficas por tipo de ejercicio; `registerDetailed` | BDD-05a (ejercicios), BDD-05b–d (estructura), BDD-04/05 (restricciones) y el refactor a polimorfismo |
| Tras HU-03 | *pendiente* | | | |

## 7. Dobles de prueba y colaboración

| Dependencia | Puerto / límite | Prueba y objetivo | Doble usado (stub / mock / fake) | Qué garantiza / qué NO demuestra | Test/commit |
|---|---|---|---|---|---|
| Persistencia de propuestas | `TrainingProposalRepository` | `RegisterTrainingProposalUseCaseTest` y los pasos de Cucumber: comprobar que la aceptada se recupera con sus referencias y que la rechazada no está | **Fake** con estado: `InMemoryTrainingProposalRepository` (un `LinkedHashMap`) | Garantiza el comportamiento observable (guardar y recuperar por id). No demuestra una persistencia real ni concurrencia | [`f273880`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/f27388061b008ec92e5dbb349e066974146f50d2) → [`7389b85`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/7389b8523c2680c9caf75b6892e2becc050bd52f) |
| Catálogo de dojos | `DojoRepository` | Las mismas pruebas obtienen SES-001 de DOJO-01 | Adaptador **real** entregado (`InMemoryDojoRepository`), no un doble: es el catálogo del proyecto base | Que el máximo de 60 minutos sale del catálogo y no de una constante del test | — |
| Persistencia de propuestas (colaboración) | `TrainingProposalRepository` | `RegisterTrainingProposalCollaborationTest`: observar la interacción del caso de uso con el puerto | **Mock** (Mockito) con `verify` y `ArgumentCaptor` | Que la aceptada se entrega a `save` una sola vez y con todo su contenido, y que una rechazada no llega a `save`. No demuestra que se pueda recuperar: eso lo prueba el *fake* | [`057e301`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/057e3018fb92a49b5b4944aa6f943dbcb65d9be4) |
| Proveedor IA | *HU-03, pendiente* | | | | |

**Aceptación integrada:** los escenarios de Cucumber (siete de HU-01 y seis de HU-02) usan el caso de uso, las reglas de dominio y el catálogo reales. En los rechazos (BDD-02, 02b y 03) el `Then` comprueba el motivo exacto y que la propuesta **no está registrada** para SES-001, consultando el estado del repositorio en memoria (no se verifica una llamada a `save`).

## 8. Ejecución y evaluación de calidad final

**Cómo reproducir la entrega**, desde la raíz del repositorio:

```powershell
mvn -f P4/pom.xml clean verify
```

Desde Eclipse: *File > Import > Maven > Existing Maven Projects* sobre la carpeta `P4`; después *Run As > Maven build…* con *Goals* `clean verify`, o *Run As > JUnit Test* sobre `src/test/java`.

*Resultados y análisis pendientes.*

## 9. Evidencias y comprobación de entrega

- [ ] Enlace al vídeo individual accesible, con voz en tiempo real sincronizada con la interacción y duración máxima de 7 minutos.
- [x] Política de commits y técnica de auditoría descritas antes del primer ciclo.
- [ ] Regresión final con pruebas JUnit y escenarios Cucumber reales; ningún `Then` vacío ni `pending` final.
- [ ] Tres versiones UML fieles a commits históricos y decisiones justificadas.
- [ ] Documentación del uso de stubs, mocks y fakes y de las pruebas integradas.
- [ ] CI, JaCoCo y SonarQube enlazados y analizados críticamente.
- [ ] Incidencias, limitaciones y pendientes declarados.
