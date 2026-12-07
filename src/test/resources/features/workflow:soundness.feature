# verifica la semantica dinamica (comportamento dei token a partire dalla marcatura
#  iniziale [i]) prima che il workflow venga eseguito.

# Una WF-Net è sound (van der Aalst) se soddisfa tre proprietà, riconducibili a Safety e Liveness:
#  1. Option to Complete (Liveness — "something good eventually happens"):
#  da ogni marcatura M raggiungibile da [i], è sempre possibile raggiungere la marcatura finale [o].
#  Violazione tipica: Deadlock (es. XOR-Split seguito da AND-Join: un solo ramo riceve
#  il token, ma il join ne aspetta due e si blocca per sempre).

#  2. Proper Completion & Boundedness (Safety — "nothing bad ever happens")
#  se si raggiunge il sink o, allora [o] è l'unico token rimasto nella rete
#  (nessun token orfano in altri posti) e il numero di token non cresce all'infinito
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
  So that I can blah blah blah
