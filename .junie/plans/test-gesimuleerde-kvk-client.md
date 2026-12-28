---
sessionId: session-261228-141234-1rbh
---

# Aanpak

### Doel
Maak `src/test/java/me/jvdz/fairder/api/services/SimulatedKvkRegistryClientTest.java` compileerbaar en behoud de afzonderlijke assertions voor beide clientmethoden. De gevraagde invoer `12345678`, `00001234`, `1234`, `null` en `1234abcd` is al afgedekt.

`client` is in de eerste drie testmethoden lokaal gedeclareerd en is daardoor niet zichtbaar in `isUnknownNumberWithLeadingSpace`. Declareer daar eveneens een lokale `SimulatedKvkRegistryClient`.

`SimulatedKvkRegistryClient.existsInRegistry` gebruikt inmiddels `trim()` vóór de prefixcontrole; de bestaande witruimtetest beschermt dit gedrag zodra die compileert. Productiecode en de aparte service- en controllertests vallen buiten dit testplan.

# Validatie

Vul de randgevallen aan met een lege string, negen cijfers en `00000000`. Voer de gerichte test uit met `.\mvnw.cmd '-Dtest=SimulatedKvkRegistryClientTest' 'test'` onder de in `pom.xml` vereiste Java-versie 25.

# Delivery Steps

###   Step 1: Herstel de test voor voorloopwitruimte
De regressietest kan een eigen clientinstantie gebruiken en compileert.

- Declareer in `isUnknownNumberWithLeadingSpace` een lokale `SimulatedKvkRegistryClient`, net als in de andere testmethoden.
- Behoud de afzonderlijke assertions voor formaat en registercontrole.

###   Step 2: Dek aanvullende randgevallen af
De formaat- en registercontrole zijn ook voor lege invoer, negen cijfers en de `0000`-prefix afgedekt.

- Voeg assertions toe voor een lege string, een nummer van negen cijfers en `00000000`.
- Voer de gerichte Maven-test uit en rapporteer het resultaat.