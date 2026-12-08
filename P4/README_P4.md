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

**Resumen de lo entregado:** *en curso.* HU-01 está completa en la rama `p4-hu01` (último commit de código [`8a4e57f`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/8a4e57f41092cc9313b935f10315580ee5a5fd3d)): los siete escenarios BDD-01a–d, 02, 02b y 03 pasan en Cucumber y la regresión da 57 pruebas en GREEN (50 JUnit y 7 escenarios). HU-02 y HU-03 están pendientes.

**Uso de herramientas de IA:** el enunciado permite usar asistentes de IA como ayuda. Se ha utilizado Claude (IA de Anthropic) para proponer el código de las pruebas y de producción de cada paso del ciclo ATDD/TDD, siguiendo el contrato de aceptación y el laboratorio. Cada paso se ha aplicado por separado, se ha ejecutado en Eclipse o Maven, se ha observado su resultado real (`undefined`, `pending`, RED o GREEN) y solo entonces se ha hecho el commit con el mensaje de la convención. El autor ha revisado el código y es responsable de explicarlo.

## 2. Plan de trabajo y dependencias

Entrega individual: la misma persona realiza las dos etapas en el orden del enunciado. Cada etapa se desarrolla en su propia rama y se integra en `main` mediante un *pull request* con *merge commit* (sin *squash*), cuando la regresión completa está en GREEN.

| Incremento / HU / escenario | Responsable | Revisor | Dependencia y condición de inicio | Rama / PR | Estado |
|---|---|---|---|---|---|
| **Etapa 1: HU-01** (BDD-01a–d, 02, 02b, 03) | Adrián Martínez | — (individual) | Proyecto base compila | `p4-hu01` / PR a `main` | GREEN en [`8a4e57f`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/8a4e57f41092cc9313b935f10315580ee5a5fd3d) · [UML HU-01](docs/uml/hu01.md) |
| **Etapa 1: HU-02 hasta BDD-05d** (BDD-04, 05, 05a–d) | Adrián Martínez | — | Commit de fin de HU-01 integrado y GREEN | `p4-hu02` / *PR de relevo pendiente* | *pendiente* |
| **Etapa 2: HU-03** (BDD-06–09, 10–12 y 13d) | Adrián Martínez | — | **Commit GREEN de relevo de la etapa 1** | `p4-hu03` / *PR final pendiente* | *pendiente* |
| **HU-03: límites 15/15, 12/18, 18/12, 11/19 y 19/11 en JUnit** | Adrián Martínez | — | Dominio del ejercicio combinado | `p4-hu03` | *pendiente* |

**Commit de relevo de la etapa 1:** *pendiente.* **UML de HU-02:** *pendiente.*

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

**Acuerdos y dudas:** se sigue el contrato confirmado de [02-aceptacion.md](docs/enunciado/02-aceptacion.md) sin añadir requisitos (no se validan IDs duplicados, horarios ni sesiones inexistentes). Los cuatro casos admitidos se agrupan en un *Scenario Outline* y los dos excesos en otro, como permite el acuerdo de agrupación, porque cada fila ejecuta las mismas comprobaciones completas. BDD-03 queda como escenario individual para hacer explícita una regla distinta. Los valores 59, 60 y 1 pasaron sin cambios de código: se registraron como triangulación, sin forzar un RED.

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

## 5. Auditoría del escenario intermedio

*Pendiente.*

## 6. UML: evolución real y decisiones OO

**Fuente de los diagramas:** Mermaid `classDiagram` en `docs/uml/`, que GitHub muestra directamente.

| Corte UML | Ruta del diagrama | Hash real del estado representado | Nuevas clases y relaciones relevantes | Test/escenario que motivó el cambio |
|---|---|---|---|---|
| Tras HU-01 | [docs/uml/hu01.md](docs/uml/hu01.md) | [`8a4e57f`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/8a4e57f41092cc9313b935f10315580ee5a5fd3d) | `RegisterTrainingProposalUseCase`; `TrainingProposal` con referencias a dojo y sesión y la regla `rejectionReasonFor`; puerto `TrainingProposalRepository` y adaptador en memoria; `RegistrationResult` y `RejectionReason` | BDD-01a (aceptación y recuperación), BDD-02/BDD-03 (motivos de rechazo) y los dos refactor |
| Tras HU-02 | *pendiente* | | | |
| Tras HU-03 | *pendiente* | | | |

## 7. Dobles de prueba y colaboración

| Dependencia | Puerto / límite | Prueba y objetivo | Doble usado (stub / mock / fake) | Qué garantiza / qué NO demuestra | Test/commit |
|---|---|---|---|---|---|
| Persistencia de propuestas | `TrainingProposalRepository` | `RegisterTrainingProposalUseCaseTest` y los pasos de Cucumber: comprobar que la aceptada se recupera con sus referencias y que la rechazada no está | **Fake** con estado: `InMemoryTrainingProposalRepository` (un `LinkedHashMap`) | Garantiza el comportamiento observable (guardar y recuperar por id). No demuestra una persistencia real ni concurrencia | [`f273880`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/f27388061b008ec92e5dbb349e066974146f50d2) → [`7389b85`](https://github.com/adrimmz04/CalSo-Practicas-Adrian/commit/7389b8523c2680c9caf75b6892e2becc050bd52f) |
| Catálogo de dojos | `DojoRepository` | Las mismas pruebas obtienen SES-001 de DOJO-01 | Adaptador **real** entregado (`InMemoryDojoRepository`), no un doble: es el catálogo del proyecto base | Que el máximo de 60 minutos sale del catálogo y no de una constante del test | — |
| Proveedor IA | *HU-03, pendiente* | | | | |

**Aceptación integrada:** los siete escenarios de Cucumber usan el caso de uso, las reglas de dominio y el catálogo reales. En los rechazos (BDD-02, 02b y 03) el `Then` comprueba el motivo exacto y que la propuesta **no está registrada** para SES-001, consultando el estado del repositorio en memoria (no se verifica una llamada a `save`).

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
