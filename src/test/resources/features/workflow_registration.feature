# cosa non va bene? se ci sono più inizii, più fini,
# pezzi isolati o non esistenti. Inoltre dovrebbero esserci anche pezzi che conducano a qualcosa


# Il deadlock sarà il cuore della Feature #2 (workflow_soundness.feature).
# Qui nella Feature #1 (workflow_registration.feature) siamo un passo prima:
# validiamo che la definizione inviata sia una WF-Net ben formata (sintassi/struttura del grafo + funzioni esistenti)
# e che venga salvata nel catalogo.
# WF-Net strutturalmente valida: un solo inizio i, una sola fine o, tutti i nodi su un cammino i → o

@registration
Feature: Register a flow of functions
  As a Developer
  I want to know if the WF-NETS created by me is correct
  So that I find the problems now and not after the execution

  Background:
    Given at least one function in function catalog

  @smoke
  Scenario: Valid WF-NET Registration
    When Developer register a WF-NET
    Then The registration is successfull
    And The WF-NET is created

  Scenario Outline: Invalid structure of the WF-NET
    When the "<structure>" of the WF-NET is invalid
    Then the registration is refused with a "<message>"

    Examples:
      | structure           | message                                      |
      | no starter function | you need to initiliaze your workflow/WF-NET! |