# verifica la semantica dinamica (comportamento dei token a partire dalla marcatura iniziale [i]) prima che il workflow venga eseguito.
@soundness
Feature: Register a flow of functions with a valid semantic
  As a developer
  I want to verify the soundness of my WF-NET
  So that deadlocks, dead transitions, orphan tokens and multiple completion are caught at registration time rather than at execution time

  Background:
    Given a function catalog with registered functions
    And a workflow catalog
# non ha senso mettere nel background una valid WF-Net perché queste 2 feature vengono eseguite in parallelo
# siamo nella fase di registrazione, non esiste ancora una "valid WF-Net"

  Rule: A structurally valid WF-Net that satisfy soundness properties
    @smoke
    Scenario: Valid WF-Net verification
      When the developer registers a sound WF-Net
      Then the registration is successful
      And the WF-Net is stored in the workflow catalog

  Rule: A structurally valid WF-Net that don't satisfy soundness properties

    Scenario Outline: Invalid WF-Net registration
      When the developer register a WF-Net with "<defect>" problems
      Then the registration is refused because "<reason>"
      And the developer receives "<counter example>"

      Examples:
        | defect              | reason                                                     | counter example                                                   |
        | deadlock            | one place don't have enough token to transition            | the WF-Net marking and the firing trace                           |
        | multiple completion | the sink place has received a token but the marking is > 1 | the WF-Net marking, the place with the token and the firing trace |
        | unboundedness       | there is a endless loop that produce new tokens            | the firing trace                                                  |
        | livelock            | there is a endless loop that don't produce new tokens      | the firing trace                                                  |
        | dead transitions    | there is a transition that is never executed               | the places and the sources involved                               |

# dead transitions: una transizione è dead se non riceverà mai sufficienti token per essere eseguita, tipo XOR → AND
# il problema qua è che se la transizione non scatta non posso fornire un firing trace (non in tutti i casi insomma)


# token orfani: ogni volta che un token arriva nel sink o non deve esserci altro token in giro per la rete
# Immagina la rete: un AND-Split seguito da uno XOR-Join: L'AND-Split duplica il token e ne manda uno su p₁ e uno su p₂.
# Lo XOR-Join non aspetta entrambi i rami: appena arriva il token da p₁, scatta e mette un token nel sink o.

# cioè alla fine il numero di token in una rete di petri è invariante, che comporta che quando si arriva
# alla fine nel sink o la marcatura [o] è l'unico token rimasto nella rete

# deadlock: c'è uno XOR e 2 porte in uscita, lo XOR invia la marcatura ad una solo delle porte
# Dopo lo XOR c'è un AND, che ha bisogno sempre di 2 input, ma non può fare nulla. si è bloccato tutto
# dentro ogni place ci sono i token. La cardinalità di tutti i token della rete è detta Marking (marcatura)
# un firing trace è l'intera sequenza delle transizioni scattate
# da ogni marcatura M raggiungibile da [i], è sempre possibile raggiungere la marcatura finale [o].
