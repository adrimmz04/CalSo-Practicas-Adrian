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

**Resumen de lo entregado:** *pendiente.*

**Uso de herramientas de IA:** el enunciado permite usar asistentes de IA como ayuda. Se ha utilizado Claude (IA de Anthropic) para proponer el código de las pruebas y de producción de cada paso del ciclo ATDD/TDD, siguiendo el contrato de aceptación y el laboratorio. Cada paso se ha aplicado por separado, se ha ejecutado en Eclipse o Maven, se ha observado su resultado real (`undefined`, `pending`, RED o GREEN) y solo entonces se ha hecho el commit con el mensaje de la convención. El autor ha revisado el código y es responsable de explicarlo.

## 2. Plan de trabajo y dependencias

Entrega individual: la misma persona realiza las dos etapas en el orden del enunciado. Cada etapa se desarrolla en su propia rama y se integra en `main` mediante un *pull request* con *merge commit* (sin *squash*), cuando la regresión completa está en GREEN.

| Incremento / HU / escenario | Responsable | Revisor | Dependencia y condición de inicio | Rama / PR | Estado |
|---|---|---|---|---|---|
| **Etapa 1: HU-01** (BDD-01a–d, 02, 02b, 03) | Adrián Martínez | — (individual) | Proyecto base compila | `p4-hu01` / *PR pendiente* | *pendiente* |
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
8. **Excepciones a la política:** ninguna por ahora.

**Ejemplo real explicado:** *pendiente (se enlazará el primer `TDD-TEST` con su diagnóstico RED).*

## 4. Reglas de negocio y especificación ATDD

*Pendiente.*

## 5. Auditoría del escenario intermedio

*Pendiente.*

## 6. UML: evolución real y decisiones OO

*Pendiente.*

## 7. Dobles de prueba y colaboración

*Pendiente.*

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
