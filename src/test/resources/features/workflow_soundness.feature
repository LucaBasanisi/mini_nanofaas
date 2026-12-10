# verifica la semantica dinamica (comportamento dei token a partire dalla marcatura
#  iniziale [i]) prima che il workflow venga eseguito.

# Una WF-Net è sound (van der Aalst) se soddisfa tre proprietà, riconducibili a Safety e Liveness:
#  1. Option to Complete (Liveness — "something good eventually happens"):
#  da ogni marcatura M raggiungibile da [i], è sempre possibile raggiungere la marcatura finale [o].
#  Violazione tipica: Deadlock (es. XOR-Split seguito da AND-Join: un solo ramo riceve
#  il token, ma il join ne aspetta due e si blocca per sempre).

#  2. Proper Completion & Boundedness (Safety — "nothing bad ever happens")
# cioè alla fine il numero di token in una rete di petri è invariante, che comporta che quando si arriva
# alla fine nel sink o la marcatura [o] è l'unico token rimasto nella rete
#
#  (unboundedness rilevata con Karp-Miller, es. AND-Split seguito da XOR-Join o ciclo generatore di token).


#  3. No Dead Transitions (Liveness): non esistono transizioni che non siano mai abilitabili
#  in nessuna esecuzione a partire da [i].
#
#  Inoltre un rifiuto è davvero utile allo sviluppatore solo se restituisce
#  un controesempio (la traccia di transizioni o la marcatura problematica che viola la proprietà).
@soundness
Feature:
  As a developer
  I want to verify the soundness of my WF-NET
  So that I can avoid deadlocks, dead transitions, orphan tokens and multiple completion before executions

  Background:
    Given a function catalog with registered functions
    And a workflow catalog
    And a registred WF-Net

  Rule: A structurally valid WF-Net that satisfy soundness properties
    @smoke
    Scenario: Valid WF-Net verification
      When a WF-Net is verified
      Then the verification is succesfull
      And the WF-Net is ready to be executed

  Rule: A structurally valid WF-Net that don't satisfy soundness properties

    Scenario Outline: Invalid WF-Net registration
      When a WF-Net is verified resulting in <defect>
      Then the execution is refused because of <reason>

      Examples:
        | defect                         | reason                                                             |