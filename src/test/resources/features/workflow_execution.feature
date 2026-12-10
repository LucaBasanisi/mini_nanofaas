# eseguiamo il workflow di funzioni (la WF-Net) e verifichiamo gli errori che si creano a runtime (sincronizzazione, backpressure....)

@execution
Feature: Execute a flow of functions
  As a User
  I want to execute a flow of functions
  So that I can use an unnecessary flow of functions for my irrelevant business

  Background:
    Given a function catalog with registered functions
    And a workflow catalog

  Rule: A WF-Net that follow a pattern and successfully execute without errors
#   1. Pattern di esecuzione: sequenza, parallelismo (AND-Split / AND-Join con barriera di sincronizzazione)
#   e scelta condizionale (XOR-Split / XOR-Join in base al payload JSON).
    @smoke
    Scenario: Sequential WF-Net execution
      Given a WF-Net with a sequential pattern
      When the user execute the WF-Net
      Then the execution is successful
      And every functions is executed within an order

    Scenario: Parallel WF-Net execution
      Given a WF-Net with a parallelism pattern
      When the user execute the WF-Net
      Then the execution is successful
      And every functions executed is synchronized


    Scenario: Conditional WF-Net execution
      Given a WF-Net with a conditional pattern
      When the user execute the WF-Net
      Then the execution is successful
      And some functions have been executed in spite of others

#  Semantica Rendezvous: semantica CCS/CSP con SynchronousQueue, dove il produttore aspetta il consumatore invece di accumulare code infinite).
# avvio l'esecuzione solo se un nodo worker è libero. Altrimenti se devo aspettare si crea backpressure.
  Rule: a WF-Net that execute and handle backpressure successfully
    Scenario: WF-Net execution in hostile environment
      Given a registered WF-Net
      And all the workers are occupied
      When the user execute the WF-Net
      Then the execution is successful
      And the platform wait for worker to return free


#  3. Timeout vs Cancellazione indipendente: cosa succede se un'invocazione va in timeout o se il client cancella un workflow mentre sta girando
#  (incluso il fail-fast su un AND-Join senza lasciare token orfani o job fantasma).
#
  Rule: Interrupted execution of a WF-Net
    Scenario: Timeout because of backpressure
      Given a registered WF-Net
      And all the workers are occupied
      When the user execute the WF-Net
      And wating for workers the time limits exceed
      Then the execution is terminated
      And the platform return an error to the user

    Scenario: Timeout because of lengthy execution
      Given a registered WF-Net
      When the user execute the WF-Net
      And the lenght of the execution exceed time limits
      Then the execution is terminated
      And the platform return an error to the user

    Scenario: Delete by user
      Given a registered WF-Net
      When the user execute the WF-Net
      And the user suddently terminate the execution
      Then the execution is terminated
      And no ghost jobs remain active
      And no orphan token stay in execution

    Scenario: Auto Delete in parallel pattern
      Given a WF-Net with a parallelism pattern
      When the user execute the WF-Net
      And an error occur in the worflow because of the parallelism
      Then the execution is terminated
      And no ghost jobs remain active
      And no orphan token stay in execution
      And the platform return an error to the user

