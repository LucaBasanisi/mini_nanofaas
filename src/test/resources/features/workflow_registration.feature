# Lo stakeholder di riferimento è un sviluppatore (non io). Questa è un piattaforma di sviluppo, ha senso che sia uno sviluppatore
# Posso usare un linguaggio tecnico ha senso, potrei semplificarlo ancora di più
# per ora però scriviamo

# Il deadlock sarà il cuore della Feature #2 (workflow_soundness.feature).
# Qui nella Feature #1 (workflow_registration.feature) siamo un passo prima:
# validiamo che la definizione inviata sia una WF-Net ben formata (sintassi/struttura del grafo + funzioni esistenti)
# e che venga salvata nel catalogo.
# WF-Net strutturalmente valida: un solo inizio i, una sola fine o, tutti i nodi su un cammino i → o

# • Posti (Places): rappresentano stati / condizioni in cui possono trovarsi i token.
#     • Il source place (i) è l'unico posto senza archi entranti (dove nasce il token iniziale).
#     • Il sink place (o) è l'unico posto senza archi uscenti (dove deve arrivare il token finale).
#  • Transizioni (Transitions): ogni transizione è legata a una funzione registrata nel catalogo.
#  • Archi (Arcs): collegano sempre Posto → Transizione oppure Transizione → Posto (mai due nodi dello stesso tipo).

@registration
Feature: Register a flow of functions
  As a Developer
  I want to know if the WF-NETS created by me is correct
  So that I find the problems now and not after the execution

  Background:
    Given a WF-NET and a catalog to store functions
# forse some arcs non va bene perché potrebbe essercene anche solo uno di arco
# allo stesso tempo chi crea una WF-NET con un solo arco? Nessuno sano di mente
  @smoke
  Scenario: Valid WF-NET Registration
    When Developer register a WF-NET
    Then The registration is successfull
    And The WF-NET is created

# le <> funzionano solo nello scenario outline
  Scenario Outline: Invalid structure of the WF-NET
    When the developer register a WF-NET with <defect>
    Then the registration is refused
# scrivere when x is invalid non va bene. invalid si scrive nel then
    Examples:
      | defect | reason |
      | no source place | You need to add at least one source place |
      | multiple source places | You need to identify only one source place |
      | no sink place | You need to add at least one sink place |
      | multiple sink places | You need to identify only one sink place |
      | no transitions | You need to register at least one function to the catalog |
      | invalid transition | You need to work with a function already stored in the catalog |

# problema: devo definire "catalog" perché non lo so però

# pezzi isolati o non esistenti. Inoltre dovrebbero esserci anche pezzi che conducano a qualcosa
# il numero minimo di archi in una WF-NET è 2 archi (i → t e t → o)

# forse potrei anche aggiungere il concetto di rule, però devo capire come usarlo assieme a scenario otuline
# Rule: Members cannot transfer more points than they have
#Example: Steve tries to transfer more points than he has
#Given the following Frequent Flyer account balances:
#| owner | points | status-points |
#| Sarah | 100000 | 800 |
#| Steve | 50000 | 50 |
#When Steve tries to transfer 100000 points to Sarah
#Then the transfer should not be allowed