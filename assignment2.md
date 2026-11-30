# Roadmap 2nd Assignment — GitLab CI/CD (`mini_nanofaas`)

Questa roadmap è pensata come percorso guidato passo passo per completare il **2nd Assignment** su `mini_nanofaas` in un **team di 4 persone**.

> **Regola per l'assistente**: **NON scrivere codice al posto dell'utente.** In ogni fase:
> 1. Fai prima una **breve introduzione teorica** che spieghi le scelte tecniche (es. cos'è Gradle vs Maven, perché configuriamo la cache in un certo modo, ecc.).
> 2. Guida poi l'utente passo passo spiegando *cosa* fare e *dove* farlo in IntelliJ IDEA, lasciando che sia l'utente a scrivere e testare il codice.

---

## Obiettivi e Vincoli dell'Assignment

- **6 Stage obbligatori**: `build`, `verify`, `test`, `package`, `release`, `docs` (+ `deploy` opzionale).
- **Vincolo `verify`**: analisi **statica** e **dinamica** eseguite **in parallelo**.
- **Vincolo team (4+ persone)**: almeno **2 pipeline su 2 branch git diversi** (es. `develop` e `master`). Ogni branch può eseguire un sottoinsieme di stage, ma insieme devono coprire tutti e 6 gli stage obbligatori.
- **Documentazione**:
  - `.gitlab-ci.yml` deve contenere **commenti** che spiegano i singoli step.
  - `README.md` deve includere: breve descrizione di ogni stage, lista dei membri del gruppo, URL della repository GitLab (`2026_assignment2_{your_project_name}`).
  - Esportazione del `README.md` in **PDF** per la consegna su eLearning (prima consegna intermedia + seconda consegna finale).
- **Accesso docenti**: aggiungere `sw_dev_process_course` come **Developer** sulla repo GitLab.

---

## Piano di Lavoro Passo Passo

### Fase 0 — Setup Repository e Branching Strategy
- [x] Creare la repository su GitLab: `2026_assignment2_{your_project_name}` e collegarla da IntelliJ (**Git → Manage Remotes... → Push**).
- [x] Aggiungere l'utente `sw_dev_process_course` con ruolo **Developer** (da GitLab: **Manage → Members**).
- [x] Definire la strategia dei **2 branch** per il team da 4 persone (in IntelliJ dal widget **Git Branch** in basso a destra o **Git → Branches... → New Branch**):
  - **Branch `develop`** (integrazione continua): `build` → `verify` (statica + dinamica in parallelo) → `test`.
  - **Branch `master`** (rilascio e documentazione): `build` → `verify` → `test` → `package` → `release` → `docs` *(+ `deploy` opzionale)*.
- [x] Verificare che il progetto compili e giri in locale: dalla finestra **Gradle** di IntelliJ (pannello laterale destro) eseguire **Tasks → build → build** (equivalente a `./gradlew build`).

### Fase 1 — Stage `build` (Compilazione e Dipendenze)
- **Cosa impariamo**: come GitLab Runner scarica le dipendenze Gradle e compila il progetto Java usando la cache per velocizzare i job.
- [x] Creare/modificare `.gitlab-ci.yml` in IntelliJ (sfruttando autocompletamento e validazione YAML integrata) configurando il job `build` con un'immagine Docker Java/Gradle adatta.
- [x] Impostare `cache` per `.gradle/` e `artifacts` per passare i file compilati agli stage successivi.

### Fase 2 — Stage `verify` (Analisi Statica e Dinamica in Parallelo) *(prima versione: PMD + JaCoCo — sostituita in Fase 7 da Checkstyle/SpotBugs + JFR)*
> **Nota:** l'assistente fa prima un'introduzione teorica e poi guida passo passo; **l'utente scrive il codice**.
- **Cosa impariamo**: differenza tra analisi statica (qualità/bug senza eseguire il codice) e analisi dinamica (comportamento/coverage a runtime), e come farle girare **in parallelo** su GitLab CI.
- **Analisi statica (in locale + CI)**:
  - [x] Introduzione teorica: cos'è l'analisi statica (PMD / Checkstyle / SpotBugs) e perché non richiede l'esecuzione del codice.
  - [x] Aggiungere il plugin scelto (es. `pmd`) in `build.gradle` e fare **Reload All Gradle Projects** in IntelliJ.
  - [x] Configurare il blocco del plugin in `build.gradle` (es. output su console e `ignoreFailures` per non bloccare subito sui warning).
  - [x] Testare il task in locale dal pannello **Gradle → Tasks → verification** (es. `pmdMain`) e aprire il report HTML in `build/reports/`.
  - [x] Aggiungere lo stage `verify` in `stages:` di `.gitlab-ci.yml`.
  - [x] Scrivere il job `verify_static_job` in `.gitlab-ci.yml` (`stage: verify`, `needs: ["build_job"]`, `artifacts` per i report, `rules` per `develop` e `master`).
- **Analisi dinamica (in locale + CI)**:
  - [x] Introduzione teorica: cos'è l'analisi dinamica (es. JaCoCo code coverage) e perché richiede l'esecuzione dei test.
  - [x] Aggiungere il plugin `jacoco` in `build.gradle` e fare **Reload All Gradle Projects**.
  - [x] Configurare `jacocoTestReport` (report XML/HTML) e collegarlo a `test` (`finalizedBy`) in `build.gradle`.
  - [x] Testare in locale da **Gradle → Tasks → verification → jacocoTestReport** (oppure **Run with Coverage** in IntelliJ) e aprire il report HTML.
  - [x] Scrivere il job `verify_dynamic_job` in `.gitlab-ci.yml` (`stage: verify`, `needs: ["build_job"]`, `artifacts` per `build/reports/jacoco/`, `rules` per `develop` e `master`).
- **Verifica su GitLab**:
  - [x] Fare **Commit & Push** su `develop` da IntelliJ.
  - [x] Aprire **Build → Pipelines** su GitLab e verificare graficamente che `verify_static_job` e `verify_dynamic_job` partano **in parallelo** nello stage `verify`.

### Fase 3 — Stage `test` (Unit / Integration Test)
> **Nota:** l'assistente fa prima un'introduzione teorica e poi guida passo passo; **l'utente scrive il codice**.
- **Cosa impariamo**: automatizzare l'esecuzione dei test in CI e integrare i risultati JUnit direttamente nell'interfaccia di GitLab.
- [x] Introduzione teorica: differenza tra test unitari/di integrazione, ruolo di JUnit Platform in Gradle e come GitLab legge i report XML.
- [x] Eseguire e verificare tutti i test in locale in IntelliJ (tasto destro su `src/test` → **Run 'All Tests'** o **Gradle → Tasks → verification → test**).
- [x] Controllare dove Gradle salva i report XML (`build/test-results/test/TEST-*.xml`).
- [x] Aggiungere `test` in `stages:` di `.gitlab-ci.yml`.
- [x] Scrivere il job `test_job` in `.gitlab-ci.yml` (`./gradlew test --no-daemon`) con `needs` dagli step precedenti.
- [x] Configurare `artifacts:reports:junit` su `build/test-results/test/TEST-*.xml` (con `when: always`) per vedere i test nella tab **Tests** di GitLab.
- [x] Fare **Commit & Push** su `develop` e verificare che la tab **Tests** della pipeline su GitLab mostri tutti i test passati.

### Fase 4 — Stage `package` (Creazione dell'Artefatto)
> **Nota:** l'assistente fa prima un'introduzione teorica e poi guida passo passo; **l'utente scrive il codice**.
- **Cosa impariamo**: generare il pacchetto eseguibile (`.jar` Spring Boot) pronto per la distribuzione, **solo** sul branch di rilascio (`master`).
- [x] Introduzione teorica: differenza tra `jar` standard e `bootJar` (fat/uber JAR di Spring Boot) e perché `package` gira solo su `master`.
- [x] Testare in locale da IntelliJ (**Gradle → Tasks → build → bootJar**) e verificare il `.jar` generato dentro `build/libs/`.
- [x] Aggiungere `package` in `stages:` di `.gitlab-ci.yml`.
- [x] Scrivere il job `package_job` in `.gitlab-ci.yml` (`./gradlew bootJar --no-daemon`).
- [x] Salvare `build/libs/*.jar` in `artifacts:paths` per passarlo allo stage `release`.
- [x] Impostare `rules:` in modo che `package_job` giri **solo** su `master` (`$CI_COMMIT_BRANCH == "master"`).

### Fase 4.5 — Approfondimento: Gradle Cache, Build Cache (`FROM-CACHE`) e Artifacts
> **Nota:** l'assistente fa prima un'introduzione teorica e poi guida passo passo; **l'utente scrive il codice**.
- **Cosa impariamo**: capire a fondo cosa passa tra un job GitLab e l'altro (GitLab `cache` vs `artifacts`), perché `UP-TO-DATE` richiede `executionHistory`/`fileHashes`/`buildOutputCleanup`, e come funziona la **Gradle Build Cache** (`--build-cache` → `FROM-CACHE`).
- [x] Introduzione teorica: differenza tra GitLab `cache`, GitLab `artifacts`, Gradle incremental build (`UP-TO-DATE`) e Gradle Build Cache (`FROM-CACHE` dentro `.gradle/caches/build-cache-1/`).
- [x] Esperimento 1: `package_job` con `needs: ["build_job", ...]` senza `executionHistory` → osservato `:compileJava` rieseguito (`4 actionable tasks: 4 executed`, ~3m05s totali).
- [x] Esperimento 2: aggiunta di `.gradle/*/executionHistory` e `.gradle/*/fileHashes` in cache → tempo sceso (~2m30s), ma `:compileJava` ancora rieseguito per assenza di `buildOutputCleanup`.
- [x] Esperimento 3: attivare la **Gradle Build Cache** (`-Dorg.gradle.caching=true` in `GRADLE_OPTS` o `--build-cache`), ripulire i `cache: paths:` a `.gradle/wrapper` e `.gradle/caches`, e verificare nei log di `package_job` (e degli altri job) se `:compileJava` stampa `FROM-CACHE`.
- [x] *(Opzionale)* Usare `--info` su `./gradlew` per leggere il motivo esatto per cui Gradle riesegue o riusa dalla cache un task.
- [x] Confrontare i risultati (con e senza `build_job` nei `needs:` di `package_job`) e scegliere la configurazione definitiva.

### Fase 5 — Stage `release` (Docker Image & Container Registry)
> **Nota:** l'assistente fa prima un'introduzione teorica e poi guida passo passo; **l'utente scrive il codice**.
- **Cosa impariamo**: costruire un'immagine Docker usando il `Dockerfile` del progetto e pubblicarla sul **GitLab Container Registry**.
- [x] Introduzione teorica: cos'è un Container Registry, come funziona Docker-in-Docker (`dind`) vs Kaniko/Buildah su GitLab CI, e cosa sono le variabili automatiche `CI_REGISTRY`, `CI_REGISTRY_USER`, `CI_JOB_TOKEN`.
- [x] Ispezionare il `Dockerfile` esistente in IntelliJ per capire quali file si aspetta (es. il `.jar` prodotto nello stage `package`).
- [x] Aggiungere `release` in `stages:` di `.gitlab-ci.yml`.
- [x] Scrivere il job `release_job` in `.gitlab-ci.yml` (con `rules` solo su `master` e `needs: ["package_job"]`).
- [x] Configurare `docker login` verso `$CI_REGISTRY` usando `$CI_JOB_TOKEN`.
- [x] Configurare `docker build` e `docker push` dell'immagine taggata con `$CI_COMMIT_SHORT_SHA` e `latest`.
- [x] Dopo il merge su `master`, verificare su GitLab in **Deploy → Container Registry** che l'immagine sia stata pubblicata.
- [x] Da risolvere questo problema: docker login -u "$CI_REGISTRY_USER" -p "$CI_JOB_TOKEN" "$CI_REGISTRY" WARNING! Using --password via the CLI is insecure. Use --password-stdin.  WARNING! Your password will be stored unencrypted in /root/.docker/config.json. Configure a credential helper to remove this warning. See
  https://docs.docker.com/engine/reference/commandline/login/#credential-stores Login Succeeded

### Fase 6 — Stage `docs` (Generazione e Pubblicazione Documentazione)
> **Nota:** l'assistente fa prima un'introduzione teorica e poi guida passo passo; **l'utente scrive il codice**.
- **Cosa impariamo**: generare documentazione automatica dal codice (Javadoc) e pubblicarla gratis su **GitLab Pages**.
- [x] Introduzione teorica: cos'è Javadoc, come funziona **GitLab Pages** e perché il job deve chiamarsi obbligatoriamente `pages` con output nella cartella `public/`.
- [x] Testare in locale in IntelliJ (**Gradle → Tasks → documentation → javadoc**) e controllare l'HTML generato in `build/docs/javadoc/`.
- [x] Aggiungere `docs` in `stages:` di `.gitlab-ci.yml`.
- [x] Scrivere il job `pages` in `.gitlab-ci.yml` (con `rules` solo su `master`).
- [x] Nello `script`, eseguire `./gradlew javadoc --no-daemon` e copiare `build/docs/javadoc/*` dentro `public/`.
- [x] Configurare `artifacts:paths: [public]`.
- [x] Dopo il merge su `master`, verificare su GitLab in **Deploy → Pages** che il sito della documentazione sia raggiungibile.


### Fase 7 - Cose da fare
- [ ] **Refactoring Stage `verify`: sostituire PMD + JaCoCo con Checkstyle / SpotBugs + JFR**
   > **Motivazione:** evitare che JaCoCo riesegua i test unitari/di integrazione già previsti nello stage `test`, e separare nettamente stile/bug (analisi statica) da profiling JVM a runtime (analisi dinamica).
   - [ ] **Introduzione teorica**: ruolo di **Checkstyle** (stile/convenzioni su `.java`), **SpotBugs** (bug detection su bytecode `.class`, verificando la compatibilità con Java 25) e **JFR — Java Flight Recorder** (profiling dinamico nativo della JDK 25 su CPU, GC, allocazioni, lock).
   - [ ] **Pulizia configurazione precedente**: rimuovere `pmd` e `jacoco` da `build.gradle` (oppure lasciare JaCoCo disaccoppiato da `verify`) e rimuovere i job `lint_pmd` e `lint_jacoco` da `.gitlab-ci.yml`.
   - [ ] **Analisi statica — Checkstyle**: aggiungere il plugin `checkstyle` in `build.gradle` (con configurazione regole `config/checkstyle/checkstyle.xml` e `ignoreFailures = true`), testare in locale (`./gradlew checkstyleMain`) e aggiungere il job `verify_checkstyle` in `.gitlab-ci.yml` con `artifacts` per `build/reports/checkstyle/`.
   - [ ] **Analisi statica — SpotBugs**: verificare la compatibilità del plugin `com.github.spotbugs` con Java 25, configurarlo in `build.gradle` (`ignoreFailures = true`), testare in locale (`./gradlew spotbugsMain`) e aggiungere il job `verify_spotbugs` in `.gitlab-ci.yml` con `artifacts` per `build/reports/spotbugs/`.
   - [ ] **Analisi dinamica — JFR (Java Flight Recorder)**: configurare il job `verify_jfr` in `.gitlab-ci.yml` (senza dipendenze extra in `build.gradle`, sfruttando la JDK 25) avviando una registrazione `-XX:StartFlightRecording=...` (es. avvio breve dell'app + chiamata `/actuator/health` o workload mirato), estrarre il riepilogo con `jfr summary` e salvare `.jfr` + report negli `artifacts`.
   - [ ] **Verifica su GitLab**: fare Commit & Push su `develop` e verificare in **Build → Pipelines** che i job statici (Checkstyle / SpotBugs) e il job dinamico (JFR) partano **in parallelo** nello stage `verify`, lasciando i test JUnit esclusivamente allo stage `test`.

- [ ] **Cambio di immagine Docker tra gli stage (`eclipse-temurin:25-jdk` vs `docker`/`kaniko`)**
   - Negli stage `build`, `verify` e `test` il runner usa `eclipse-temurin:25-jdk` perché servono Java e Gradle per compilare e testare.
   - Nello stage `release` serve invece uno strumento che sappia leggere il `Dockerfile` e fare `push` sul GitLab Container Registry (`docker` con `dind` oppure `kaniko`).
   - Se i test falliscono prima, lo stage `release` non parte: si evita così di pubblicare immagini rotte.

- [ ] **Doppia compilazione nel `Dockerfile` attuale**
   - Il `Dockerfile` attuale è **multi-stage** e al suo interno esegue già `./gradlew bootJar --no-daemon -x test`.
   - **Pro**: il `Dockerfile` è autosufficiente (funziona anche in locale con `docker build .`).
   - **Contro**: in CI si compila Java due volte (prima nei job Gradle, poi di nuovo dentro `docker build`).
   - **Da decidere**: tenere la doppia compilazione per semplicità oppure far sì che il `Dockerfile` (o un target dedicato) riusi direttamente il `.jar` prodotto da `package_job`.

- [ ] **Quando pubblicare l'immagine Docker (`rules:`)**
   - Su GitHub Actions (`docker-publish.yml`) la pubblicazione avveniva solo sui tag `v*.*.*` o con lancio manuale.
   - **Da decidere** su GitLab: eseguire `release` ad ogni push/merge su `master` (come previsto dalla Fase 5), solo sui tag `v*`, oppure anche su `develop` con un tag dedicato (es. `:develop`) senza sovrascrivere `:latest`.

- [ ] **Sicurezza e privacy delle CI/CD Variables su GitLab**
   - Vedere come proteggere segreti, token e chiavi (es. SSH, deploy hook, credenziali cloud):
     - **Protected**: variabili esposte solo su branch/tag protetti (es. `master`).
     - **Masked / Masked and hidden**: valori oscurati nei log dei job (e non più leggibili in chiaro dall'interfaccia).
     - **Tipo `File` vs `Variable`**: quando passare un segreto come file temporaneo (es. chiavi SSH o JSON di Google Cloud).
     - **Hashing / sicurezza dei segreti**: best practice per non committare mai segreti nel repo e verificare/proteggere i valori sensibili.


### Fase 8 — Stage `deploy` *(Opzionale)*
> **Nota:** l'assistente fa prima un'introduzione teorica e poi guida passo passo; **l'utente scrive il codice**.
- [ ] Introduzione teorica: differenza tra Continuous Delivery (`release`) e Continuous Deployment (`deploy`) e gestione sicura di chiavi SSH nelle GitLab CI/CD Variables.
- [ ] *(Opzionale)* Configurare il job `deploy_job` su `master` per collegarsi via SSH a una VM ed eseguire `docker pull` + `docker run` dell'immagine pubblicata nello stage `release`.

### Fase 9 — Rifinitura, Parent-Child Pipelines, Commenti e Consegna
> **Nota:** l'assistente fa prima un'introduzione teorica e poi guida passo passo; **l'utente scrive il codice**.
- [ ] Fare **Merge** di `develop` su `master` (tramite **Merge Request** su GitLab) e verificare che la pipeline completa (`build` → `verify` → `test` → `package` → `release` → `docs`) su `master` diventi tutta verde.
- [ ] **Refactoring a Parent-Child Pipelines** *(opzionale/consigliato per rendere esplicite le 2 pipeline su 2 branch)*:
  - [ ] Introduzione teorica: come funzionano `trigger`, `include`, `strategy: depend` e le particolarità di GitLab Pages (`pages`) con le child pipelines.
  - [ ] Estrarre `variables`, `default` e i job condivisi in `.gitlab/ci/common.yml`.
  - [ ] Creare le child pipelines dedicate (es. `.gitlab/ci/develop.yml` e `.gitlab/ci/master.yml`) e trasformare `.gitlab-ci.yml` nel parent router con `rules:` e `trigger:`.
  - [ ] Verificare su GitLab che entrambe le pipeline (`develop` e `master`) restino verdi dopo il refactoring.
- [ ] Rileggere `.gitlab-ci.yml` (e gli eventuali file in `.gitlab/ci/`) e verificare che ogni stage e job abbia **commenti chiari** in italiano/inglese che spiegano i singoli step (requisito obbligatorio dell'assignment).
- [ ] Aggiornare `README.md` aggiungendo:
  - Breve descrizione di ogni stage della pipeline.
  - Lista completa dei 4 membri del gruppo.
  - URL della repository GitLab (`2026_assignment2_{your_project_name}`).
- [ ] Esportare `README.md` in **PDF** (da IntelliJ o da browser/VS Code/Pandoc) e controllare che formattazione e link siano leggibili.
- [ ] Caricare il PDF su **eLearning** (un solo membro del gruppo per ciascuna delle 2 consegne previste).