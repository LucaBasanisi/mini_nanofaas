# Assignment 3 — Roadmap BDD (Outside-In su Workflow Engine, Reti di Petri & Concorrenza CSP)

Questo documento guida passo passo il completamento dell'**Assignment 3 (BDD)** su `mini_nanofaas` in modalità **outside-in**, sviluppando e verificando con Cucumber/Gherkin le 3 feature principali della **Fase 5** (`docs/sviluppo/ROADMAP.md`).

---

## Panoramica delle 3 Feature BDD

| # | Passo Roadmap | Feature BDD | File `.feature` | Pilastro Teorico |
| :-: | :--- | :--- | :--- | :--- |
| **1** | **Passo 5.1** | Modello WF-Net & Registrazione Workflow | `workflow_registration.feature` | Reti di Petri (WF-Net di van der Aalst) |
| **2** | **Passo 5.2** | Verifica Statica di Soundness al Deploy | `workflow_soundness.feature` | Safety/Liveness (CTL/LTL), Struttura di Kripke & Karp-Miller |
| **3** | **Passo 5.3** | Motore di Esecuzione, Rendezvous & Cancellazione | `workflow_execution.feature` | CCS/CSP, Rendezvous, `select` vs Timeout |

---

## Fase 1: Setup iniziale del repository e verifica ambiente

> **Regola per l'assistente:** NON scrivere codice al posto dell'utente. In ogni fase:
> - Fai prima una breve introduzione teorica che spieghi le scelte tecniche
> - Usa un approccio maieutico e di ragionamento (anche complesso e accademico): NON fornire direttamente i risultati o le soluzioni pronte, ma stimola l'utente con domande e ragionamenti guidati che lo portino autonomamente alla soluzione.
> - Guida poi l'utente passo passo spiegando cosa fare e dove farlo in IntelliJ IDEA, lasciando che sia l'utente a scrivere e testare il codice.

### Checklist Operativa
- [x] Confermare il repository `mini_nanofaas` e le 3 feature BDD (Passi 5.1, 5.2, 5.3).
- [x] Verificare che il progetto compili e che i test esistenti passino (`./gradlew test`).
- [x] Verificare l'accesso al repository per l'utente del corso e creare un branch dedicato (es. `feature/bdd-workflows`).

---

## Fase 2: Configurazione dell'ambiente BDD & Coverage (Cucumber + JUnit Platform + JaCoCo su Gradle)

> **Regola per l'assistente:** NON scrivere codice al posto dell'utente. In ogni fase:
> - Fai prima una breve introduzione teorica che spieghi le scelte tecniche
> - Usa un approccio maieutico e di ragionamento (anche complesso e accademico): NON fornire direttamente i risultati o le soluzioni pronte, ma stimola l'utente con domande e ragionamenti guidati che lo portino autonomamente alla soluzione.
> - Guida poi l'utente passo passo spiegando cosa fare e dove farlo in IntelliJ IDEA, lasciando che sia l'utente a scrivere e testare il codice.

### Scelte Tecniche & Teoria di Base
- **Separazione sorgenti e convenzioni (`TDD_Tutorial.pdf`)**: separare il codice di produzione (`src/main/java`) dai test (`src/test/java`) mantenendo **package speculari** e suffisso `Test` per le classi di unit test, così da impedire il packaging dei test nei binari e rendere immediata la navigazione.
- **Test Pyramid (`Clean_Code_BDD-noHidden.pdf`)**: predisporre Cucumber su JUnit Platform + Spring Boot per far girare gli scenari BDD al livello **Service / Domain** (veloci e stabili, evitando lenti script UI) e affiancarli a **JaCoCo** per misurare instruction & branch coverage.

### Checklist Operativa
- [x] Aggiungere le dipendenze Cucumber in `build.gradle` (`cucumber-java`, `cucumber-junit-platform-engine`, `cucumber-spring`, `junit-platform-suite`) e abilitare il plugin **JaCoCo** per la code coverage.
- [x] Creare la struttura delle cartelle di test (`src/test/resources/features`, package delle step definitions e package speculari in `src/test/java` per gli unit test).
- [x] Sincronizzare Gradle in IntelliJ IDEA e verificare il supporto Gherkin/Cucumber.

---

## Fase 3: Scrittura dei file `.feature` in Gherkin (Outside-In)

> **Regola per l'assistente:** NON scrivere codice al posto dell'utente. In ogni fase:
> - Fai prima una breve introduzione teorica che spieghi le scelte tecniche
> - Usa un approccio maieutico e di ragionamento (anche complesso e accademico): NON fornire direttamente i risultati o le soluzioni pronte, ma stimola l'utente con domande e ragionamenti guidati che lo portino autonomamente alla soluzione.
> - Guida poi l'utente passo passo spiegando cosa fare e dove farlo in IntelliJ IDEA, lasciando che sia l'utente a scrivere e testare il codice.

### Teoria & Criteri di Specifica
- **Metodi Formali (TLA+ / WF-Nets) vs Testing (BDD) — Il gap Modello-Implementazione**: i metodi formali (**TLA+** di Leslie Lamport, usato da AWS per DynamoDB/S3, e la **Soundness** sulle WF-Nets di van der Aalst) verificano proprietà su *tutti* gli stati possibili del modello matematico; il **BDD** (*black-box*) colma il gap verificando tramite specifiche eseguibili che il codice reale esposto via REST rispetti il comportamento atteso.
- **Quality Assurance vs Quality Checking**: scrivere gli scenari *prima* del codice trasforma i test da controllo a posteriori (*Quality Checking*) a garanzia di qualità guidata dai requisiti (*Quality Assurance*).
- **Safety vs Liveness negli scenari di Soundness (Formalizzazione CTL / LTL)**:
  - **Safety** (*"Nothing bad ever happens"*): corrisponde alla **Proper Completion** (al raggiungimento del sink $o$, nessun token orfano resta nei posti intermedi). Esprimibile sia in **LTL** ($\mathbf{G}(M(o) > 0 \implies \forall p \neq o,\ M(p) = 0)$) sia in **CTL** ($\mathbf{AG}(\dots)$); violazione dimostrabile con **controesempio finito**.
  - **Liveness** (*"Something good eventually happens"*): corrisponde all'**Option to Complete** ($\mathbf{AG\ EF}(M = [o])$ in **CTL** — *branching time*, **non esprimibile in LTL** senza ipotesi di *fairness*, poiché $\mathbf{F}(M = [o])$ sarebbe troppo forte in presenza di cicli/retry) e all'**assenza di transizioni morte** ($\forall t,\ \mathbf{EF}\ \text{enabled}(t)$ in **CTL**).
- **Gherkin pulito (`Clean_Code_BDD-noHidden.pdf`)**: descrivere solo il **comportamento osservabile** dallo stakeholder (*"the scenario says WHAT, the step definitions decide HOW"*), senza dettagli di database o implementazione interna.

### Checklist Operativa
- [ ] Strutturare ogni file `.feature` con **User Story** (`As a ... I want ... so that ...`) e criteri di accettazione chiari.
- [ ] Applicare le best practice Gherkin: **`Background`** per eliminare i `Given` duplicati, **`Scenario Outline` + `Examples`** per scenari parametrici, **Tags** (`@registration`, `@soundness`, `@execution`, `@smoke`) e **Single Act Rule** (un solo `When` / comportamento per scenario).
- [ ] Scrivere `workflow_registration.feature` (**Feature #1 — Passo 5.1**):
  - Registrazione dichiarativa (`POST /v1/workflows`, JSON/YAML) di una **WF-Net valida** (unico source $i$, unico sink $o$, ogni nodo su un cammino da $i$ a $o$) e sua disponibilità nel catalogo.
  - Rifiuto di grafi malformati (più source/sink, nodi disconnessi o fuori cammino $i \to o$, transizioni associate a funzioni inesistenti).
- [ ] Scrivere `workflow_soundness.feature` (**Feature #2 — Passo 5.2**):
  - Accettazione di una WF-Net **sound** al deploy.
  - Rifiuto immediato con errore descrittivo e **controesempio** in caso di: (1) **Deadlock** (*Option to Complete* violata — *Liveness*), (2) **Token orfani / Unboundedness** (*Proper Completion* violata — *Safety*), (3) **Transizioni morte** (funzioni mai abilitabili — *Liveness*).
- [ ] Scrivere `workflow_execution.feature` (**Feature #3 — Passo 5.3**):
  - Esecuzione di workflow con pattern **Sequence**, **AND-Split / AND-Join** (fork/join parallelo con barriera) e **XOR-Split / XOR-Join** (scelta condizionale sul payload JSON).
  - **Rendezvous & Backpressure**: comportamento sotto saturazione dei worker.
  - **Timeout vs Cancellazione Indipendente**: timeout di consegna/esecuzione vs cancellazione asincrona esterna di un'istanza in corso e *fail-fast* su AND-Join (senza token orfani né job fantasma).

---

## Fase 4: Step Definitions, Runner & Double Loop (BDD Outside, TDD Inside)

> **Regola per l'assistente:** NON scrivere codice al posto dell'utente. In ogni fase:
> - Fai prima una breve introduzione teorica che spieghi le scelte tecniche
> - Usa un approccio maieutico e di ragionamento (anche complesso e accademico): NON fornire direttamente i risultati o le soluzioni pronte, ma stimola l'utente con domande e ragionamenti guidati che lo portino autonomamente alla soluzione.
> - Guida poi l'utente passo passo spiegando cosa fare e dove farlo in IntelliJ IDEA, lasciando che sia l'utente a scrivere e testare il codice.

### Teoria, Algoritmi & Principi Architetturali
- **The Double Loop (*BDD Outside, TDD Inside*)**: il ciclo esterno è guidato da uno scenario Gherkin rosso (**BDD**, *black-box*, ore/giorni); per portarlo al verde si eseguono micro-cicli interni di unit test (**TDD**, *white-box*, *Red → Green → Refactor*, minuti) applicando le **3 leggi del TDD** e *"First make it work, then make it right, then make it fast"*.
- **Functional Core, Imperative Shell & PINCH**: isolare la logica pura dagli effetti collaterali. Modello WF-Net (`Marking`, regole di firing) e `SoundnessVerifier` formano un **Functional Core puro** (funzioni **PINCH**: *Pure, Insulated, Nameable, Contextual, Homogeneous*); controller REST, persistenza e `WorkflowExecutionEngine` sono l'**Imperative Shell**.
- **Algoritmo di Soundness — Struttura di Kripke, CTL Model Checking & Karp-Miller (Passo 5.2)**:
  - I rami paralleli (`AND-Split`) causano *State Space Explosion* ($\ge 2^k$).
  - I cicli che generano token senza consumarli rendono lo spazio degli stati infinito (*Unboundedness*). Si rilevano tramite il **Coverability Tree di Karp-Miller**: se lungo un cammino dallo stato iniziale si raggiunge una marcatura $M'$ strettamente maggiore di una marcatura antenata $M$ ($M' \ge M$ ovunque e $M'(p) > M(p)$ in almeno un posto), quel posto cresce all'infinito ($\omega$) e la rete è **non sound**.
  - **Separazione in 2 strati puri (Model Checking CTL)**:
    1. **Costruzione della Struttura di Kripke** $K = (S, S_0, R, L)$ dal grafo delle marcature (stati = marcature raggiungibili, archi $R$ e inversi $R^{-1}$ = firing, interrompendo subito in caso di unboundedness Karp-Miller).
    2. **Operatori CTL puri di *labeling* / punto fisso**: `satEF` (singola BFS all'indietro su $R^{-1}$, costo $O(|S| + |R|)$) e `satAG` (verifica su tutti gli stati raggiungibili con estrazione del cammino minimo da $s_0$ come **controesempio**). La Soundness si esprime dichiarativamente come $\mathbf{AG}(\neg\text{orphans})$, $\mathbf{AG\ EF}(M=[o])$ e $\forall t,\ s_0 \models \mathbf{EF}\ \text{enabled}(t)$.
- **Concorrenza nel Motore — Reti di Petri (*True Concurrency*) vs CCS/CSP (*Rendezvous & Scelta*) (Passo 5.3)**:
  - **Rendezvous e Backpressure**: in **CCS** (Robin Milner) due azioni complementari ($a, \bar{a}$) si sincronizzano in $\tau$; in **CSP** (Tony Hoare) il rendezvous è un evento condiviso sincrono. In codice reale si traduce nei canali unbuffered di Go (`make(chan T)`) e in **`SynchronousQueue`** (capacità zero) in Java: il mittente sa che il worker ha preso in carico il lavoro solo al termine del rendezvous, imponendo *backpressure* naturale.
  - **Scelta Esterna (`select`) vs Timeout**: il `select` di Go tra `jobs <- job` e `<-ctx.Done()` realizza la scelta esterna CSP ($P \Box Q$) in modo atomico; in Java, `offer(job, timeout)` impone solo un limite temporale locale.
  - **Simulare `select` sulla JVM**: coordinare `SynchronousQueue.put()` e `Thread.interrupt()` (o `StructuredTaskScope`) su Virtual Threads richiede di gestire la *race condition* in cui un worker chiama `take()` nello stesso istante in cui arriva il segnale di cancellazione.
- **Clean Code & Clean Tests (Refactoring)**:
  - **Design & Igiene OO**: 4 regole del *Simple Design* di Kent Beck, **SOLID**, **CQS** (*Command–Query Separation*), **Tell, Don't Ask (TDA)**, **Law of Demeter (LoD)**, **DRY** (*Rule of Three*) e **Stepdown Rule** (*newspaper metaphor*).
  - **Test puliti**: **FIRST** (*Fast, Isolated, Repeatable, Self-validating, Timely*), **Single Act Rule**, *assertions first, act later*, prevenzione dell'***Assertion Roulette*** (poche asserzioni coerenti con messaggi descrittivi se multiple), nomi dei metodi di unit test in stile BDD (`when...Then...`), **Mock** per dipendenze esterne, **Setup/Tear-down** puliti (`@BeforeEach`/`@AfterEach`, Cucumber `@Before`/`@After`), e **composizione (helper/DSL classes)** al posto di *base class* di test.

### Checklist Operativa
- [ ] Configurare il runner JUnit Platform Suite e `@CucumberContextConfiguration` con Spring Boot (livello **Service / Domain** della Test Pyramid).
- [ ] Implementare le Step Definitions come **Testing DSL** usando **Cucumber Expressions** (`{string}`, `{int}`, `{word}`) e verificare lo stato **Rosso** iniziale degli scenari (ciclo esterno BDD).
- [ ] Applicare il **Double Loop (BDD Outside, TDD Inside)** per costruire progressivamente:
  1. **Functional Core puro — Passo 5.1 (Modello WF-Net)**: `Place`, `Transition` (associata a `FunctionSpec`), `Arc` (con pesi), `Marking` (stato token e payload), validazione strutturale WF-Net (unico $i$, unico $o$, connettività $i \to o$).
  2. **Functional Core puro — Passo 5.2 (Verifica Statica di Soundness come CTL Model Checking)**: costruzione della `KripkeStructure` (grafo delle marcature + controllo unboundedness di Karp-Miller), operatori CTL puri (`satEF` via backward BFS e `satAG` con generazione di **controesempi**) e `SoundnessVerifier` dichiarativo per *Option to Complete* ($\mathbf{AG\ EF}[o]$), *Proper Completion* ($\mathbf{AG}\neg\text{orphans}$) e assenza di transizioni morte ($\mathbf{EF}\ \text{enabled}(t)$).
  3. **Imperative Shell — Passo 5.1 & 5.3 (REST & Motore Concorrente CSP)**: endpoint `POST /v1/workflows` con persistenza nel catalogo e `WorkflowExecutionEngine` con ID istanza, ciclo di firing, pattern Sequence/AND/XOR, **Virtual Threads (Java 21+/25) + `SynchronousQueue`** (rendezvous/backpressure), `offer(timeout)` e cancellazione cooperativa indipendente / *fail-fast* su AND-Join.
- [ ] Applicare le best practice TDD in tutti gli unit test (package speculari `*Test`, nomi `when...Then...`, *assertions first*, niente *Assertion Roulette*, Mock, Setup/Tear-down, composizione al posto di *base class*).
- [ ] Eseguire **Refactoring Clean Code** ad ogni ciclo verde: verificare **PINCH**, **SOLID**, **CQS**, **TDA**, **LoD**, **Stepdown Rule** e proprietà **FIRST** (sincronizzazioni deterministiche nei test concorrenti, zero `Thread.sleep` fragili).

---

## Fase 5: Esecuzione della suite BDD/TDD, Coverage e analisi dei risultati

> **Regola per l'assistente:** NON scrivere codice al posto dell'utente. In ogni fase:
> - Fai prima una breve introduzione teorica che spieghi le scelte tecniche
> - Usa un approccio maieutico e di ragionamento (anche complesso e accademico): NON fornire direttamente i risultati o le soluzioni pronte, ma stimola l'utente con domande e ragionamenti guidati che lo portino autonomamente alla soluzione.
> - Guida poi l'utente passo passo spiegando cosa fare e dove farlo in IntelliJ IDEA, lasciando che sia l'utente a scrivere e testare il codice.

### Checklist Operativa
- [ ] Eseguire l'intera suite BDD + TDD da IntelliJ IDEA e da terminale (`./gradlew test jacocoTestReport`).
- [ ] Raccogliere il conteggio esatto dei test passati/falliti e analizzare la copertura (**JaCoCo**: instruction & branch coverage) sui package delle 3 feature.
- [ ] Analizzare e documentare la causa di ogni eventuale test fallito.
- [ ] *(Opzionale)* Verificare l'esecuzione automatica della suite e del report JaCoCo in **CI** (es. GitHub Actions).

---

## Fase 6: Stesura del Report finale e verifica della consegna

### Checklist Operativa
- [ ] Redigere il report finale con tutti i punti richiesti da `BDD.pdf`:
  1. URL del repository selezionato.
  2. URL del repository con i test case BDD (accessibile all'utente del corso).
  3. Descrizione delle 3 feature testate (collegando Reti di Petri / WF-Nets, Soundness formalizzata in **CTL/LTL** su Struttura di Kripke con Karp-Miller e tabella `Proprietà ↔ Formula CTL/LTL ↔ Tipo ↔ Algoritmo ↔ Scenario BDD`, e semantica CCS/CSP con Rendezvous e cancellazione).
  4. Spiegazione del codice che implementa i test case BDD (evidenziando *gap modello-implementazione*, *Double Loop*, *White-box TDD vs Black-box BDD*, *Test Pyramid*, *Testing DSL*, *Functional Core / Imperative Shell* e criteri *FIRST*).
  5. Conteggio di test passati e falliti (con spiegazione per ogni eventuale fallimento) e sintesi della **Code Coverage (JaCoCo)**.
- [ ] Verificare permessi del repository, commit/push finale e consegna.
