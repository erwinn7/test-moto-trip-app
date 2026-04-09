# README Tests - MotoTrip

Ce document résume les tests demandés, où les trouver, les cas obligatoires et les bonus.

## 1) Tests unitaires

### User (points, premium)
- Fichier: `src/test/java/com/example/testmototrip/UserTest.java`
- Couvre:
  - ajout de points
  - statut premium (true/false)
  - test paramétré sur l'ajout de points

### Trip (join, start, règles)
- Fichier: `src/test/java/com/example/testmototrip/TripTest.java`
- Couvre:
  - ajout d'un participant
  - refus si trip plein
  - refus si premium requis
  - refus si trip déjà démarré
  - refus du start sans participant
  - start valide (trip démarré)

## 2) Service (Mockito)

- Fichier: `src/test/java/com/example/testmototrip/TripServiceTest.java`
- Couvre:
  - createTrip (cas valide)
  - createTrip avec capacité invalide
  - joinTrip (cas valide)
  - erreur trip inexistant
  - erreur user inexistant

## 3) Intégration (H2)

- Fichier: `src/test/java/com/example/testmototrip/TripRepositoryIntegrationTest.java`
- Couvre:
  - persistance User/Trip
  - relation User -> Trip (participant persisté)
- Configuration test H2:
  - `src/test/resources/application.properties`

## 4) API REST (MockMvc)

- Fichier: `src/test/java/com/example/testmototrip/TripControllerMockMvcTest.java`
- Endpoints couverts:
  - POST /api/users
  - POST /api/trips
  - POST /api/trips/{id}/join
  - POST /api/trips/{id}/start
  - GET /api/trips

## 5) E2E

- Fichier: `src/test/java/com/example/testmototrip/MotoTripE2ETest.java`
- Scénario couvert:
  - create user -> create trip -> join -> start -> vérification de l'état

## Cas obligatoires

Les cas obligatoires sont couverts dans plusieurs couches (unitaire/service/API):
- trip full
- premium refusé
- trip déjà démarré
- user inexistant
- trip inexistant
- capacité invalide

Fichiers principaux pour ces cas:
- `src/test/java/com/example/testmototrip/TripTest.java`
- `src/test/java/com/example/testmototrip/TripServiceTest.java`
- `src/test/java/com/example/testmototrip/TripControllerMockMvcTest.java`

## Bonus

### Tests paramétrés
- Fichier: `src/test/java/com/example/testmototrip/UserTest.java`
- Méthode: `addPoints_parameterized`

### Test concurrence
- Fichier: `src/test/java/com/example/testmototrip/TripConcurrencyBonusTest.java`
- Simule 2 joins concurrents sur un trip

### Couverture de branches
- Répartie sur les tests unitaires + service + REST
- Toutes les branches métier critiques de join/start/createTrip sont exercées

## Lancement rapide

Depuis la racine du projet:

```bash
./mvnw test
```

Ou depuis IntelliJ:
- Clic droit sur `src/test/java` -> Run 'All Tests'
- Ou lancer chaque classe de test séparément
