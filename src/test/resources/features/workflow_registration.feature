@registration
Feature: Register a flow of functions with a valid structure
  As a Developer
  I want to register a workflow modeled as a WF-Net
  So that structural and catalog errors are caught at registration time rather than at execution time

  Background:
    Given a function catalog with registered functions
    And a workflow catalog

  Rule: A structurally valid WF-Net referencing existing functions is accepted

    @smoke
    Scenario: Valid WF-Net registration
      When the developer registers a valid WF-Net
      Then the registration is successful
      And the WF-Net is stored in the workflow catalog

  Rule: A WF-Net with structural defects or unknown functions is rejected

    Scenario Outline: Invalid WF-Net registration
      When the developer registers a WF-Net with "<defect>"
      Then the registration is refused because "<reason>"

      Examples:
        | defect                         | reason                                                             |
        | no source place                | You need to add at least one source place                          |
        | multiple source places         | You need to identify only one source place                         |
        | no sink place                  | You need to add at least one sink place                            |
        | multiple sink places           | You need to identify only one sink place                           |
        | no transitions                 | You need to include at least one transition in the WF-Net          |
        | unknown function in transition | You need to work with a function already stored in the catalog     |
        | isolated place                 | Every node must be connected on a path from source to sink         |
        | isolated transition            | Every node must be connected on a path from source to sink         |
        | node not on a path from i to o | Every node must lie on a directed path from source to sink         |
        | place-to-place arc             | Arcs must alternate between places and transitions (bipartite net) |
        | transition-to-transition arc   | Arcs must alternate between places and transitions (bipartite net) |
