<img src="./conception-uml/carte-covoiturage.png" alt="Carte du covoiturage" width="90" align="right">

# Application de covoiturage

## 1. Contexte du projet

Cette application permet de gérer une plateforme de covoiturage entre conducteurs et passagers.
Un conducteur peut enregistrer un véhicule et publier un trajet composé de plusieurs points d'arrêt.
Un passager peut rechercher un trajet, choisir un point de montée et un point de descente, puis réserver une ou plusieurs places.

Le projet est développé avec Spring Boot, Spring Data JPA, PostgreSQL et une API REST documentée avec Swagger/OpenAPI.

## 2. Objectifs fonctionnels

- gérer les conducteurs et les passagers ;
- gérer les véhicules appartenant aux conducteurs ;
- publier des trajets avec plusieurs étapes ordonnées ;
- rechercher un trajet entre deux villes du même parcours ;
- calculer le prix d'un segment selon les points choisis ;
- vérifier la disponibilité des places sur le segment réservé ;
- créer et annuler des réservations ;
- gérer les statuts d'un trajet et d'une réservation.

## 3. Conception et architecture

L'application suit une architecture en couches :

```text
Controller  ->  Service  ->  Repository  ->  PostgreSQL
     |             |
    DTO         Entity / Mapper
```

- `controllers` : exposent les endpoints REST ;
- `services` : contiennent les règles métier ;
- `repositories` : communiquent avec la base de données ;
- `entities` : représentent les tables et les relations JPA ;
- `dtos/requests` : objets reçus par l'API ;
- `dtos/responses` : objets retournés par l'API ;
- `mappers` : convertissent les entities en DTO et inversement ;
- `exceptions` : centralisent la gestion des erreurs HTTP.

Le diagramme de classes est disponible dans [conception-uml/](./conception-uml/) avec une version image et une version modifiable sur Lucidchart.

![Diagramme de classes UML](./conception-uml/Covoiturage%20%E2%80%94%20UML%20-%20Diagramme%20de%20classes%20UML%20%284%29.png)


## 4. Modèle métier

- `Utilisateur` est la classe de base de `Conducteur` et `Passager`.
- Un `Conducteur` possède plusieurs `Vehicule`.
- Un `Vehicule` peut être utilisé dans plusieurs `Trajet`.
- Un `Trajet` contient au minimum deux `PointArret` ordonnés.
- Une `Reservation` appartient à un `Passager` et à un `Trajet`.
- Une réservation possède un point de montée et un point de descente.

### Règles métier principales

- l'e-mail, le téléphone, le numéro de permis et l'immatriculation sont uniques ;
- la capacité d'un véhicule est comprise entre 1 et 8 places passagers ;
- un trajet contient au moins deux points d'arrêt ;
- l'ordre des points commence à `0` et ne se répète pas ;
- une ville n'apparaît qu'une seule fois dans le parcours d'un trajet ;
- les heures de passage sont croissantes et futures ;
- le prix du premier point est `0` et les prix suivants sont croissants ;
- le nombre de places proposées doit être compris entre `1` et la capacité du véhicule ;
- une réservation doit respecter l'ordre : montée avant descente ;
- le prix d'une réservation est calculé ainsi :

```text
prix du segment = prix du point de descente - prix du point de montée
montant total = prix du segment × nombre de places
```

## 5. Statuts

### Trajet

`PUBLIE` → `COMPLET` ou `TERMINE`  
`PUBLIE` → `ANNULE`

Un trajet publié peut être annulé. Il peut être terminé une seule fois.

### Réservation

`CONFIRMEE` → `ANNULEE`

## 6. Principaux endpoints

L'API est accessible sous `/api/v1`.

| Méthode | Endpoint | Fonctionnalité |
|---|---|---|
| POST | `/auth/register/conducteur` | Inscrire un conducteur |
| GET | `/conducteurs` | Lister les conducteurs |
| GET | `/conducteurs/{id}` | Consulter un conducteur |
| PUT | `/conducteurs/{id}` | Modifier un profil conducteur |
| GET | `/conducteurs/search?email=...` | Rechercher par e-mail |
| POST | `/auth/register/passager` | Inscrire un passager |
| GET | `/passagers` | Lister les passagers |
| GET | `/passagers/{id}` | Consulter un passager |
| PUT | `/passagers/{id}` | Modifier un profil passager |
| GET | `/passagers/search?email=...` | Rechercher par e-mail |
| GET | `/passagers/{id}/reservations` | Consulter l'historique |
| POST | `/vehicules` | Ajouter un véhicule |
| GET | `/vehicules/{id}` | Consulter un véhicule |
| GET | `/vehicules?conducteurId={id}` | Lister les véhicules d'un conducteur |
| PUT | `/vehicules/{id}` | Modifier un véhicule |
| DELETE | `/vehicules/{id}` | Supprimer un véhicule |
| POST | `/trajets` | Publier un trajet multi-étapes |
| GET | `/trajets/{id}` | Consulter un trajet |
| GET | `/trajets/recherche` | Rechercher des trajets avec pagination |
| GET | `/trajets/{id}/points-arret` | Consulter les points d'arrêt |
| PATCH | `/trajets/{id}/terminer` | Terminer un trajet |
| PATCH | `/trajets/{id}/annuler` | Annuler un trajet |
| POST | `/reservations` | Réserver des places |
| GET | `/reservations/{id}` | Consulter une réservation |
| GET | `/reservations?passagerId={id}` | Lister les réservations d'un passager |
| PATCH | `/reservations/{id}/annuler` | Annuler une réservation |

Swagger UI : [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

## 7. Sécurité et authentification

L'application utilise Spring Security avec une authentification **HTTP Basic** et des sessions stateless.

- Les endpoints `/api/v1/auth/**` sont publics afin de permettre l'inscription des conducteurs et des passagers.
- Les endpoints Swagger/OpenAPI sont publics : `/v3/api-docs/**`, `/swagger-ui/**` et `/swagger-ui.html`.
- Tous les autres endpoints nécessitent une authentification HTTP Basic.
- L'identifiant utilisé est l'adresse e-mail de l'utilisateur.
- Le mot de passe est stocké sous forme de hash BCrypt et n'est jamais enregistré en clair.
- L'authentification ne passe pas par un endpoint `/login` JSON et aucun token JWT n'est généré actuellement.

Dans Postman, sélectionner `Authorization > Basic Auth`, puis renseigner l'e-mail et le mot de passe de l'utilisateur :

```text
Username: passager@example.com
Password: password123
```

Exemple d'inscription publique :

```http
POST http://localhost:8080/api/v1/auth/register/passager
Content-Type: application/json
```

```json
{
  "nom": "Hasani",
  "prenom": "Mouhssin",
  "email": "passager@example.com",
  "password": "password123",
  "telephone": "0612345678"
}
```

Après l'inscription, utiliser le même e-mail et le même mot de passe en Basic Auth pour appeler les endpoints protégés.

### Fondamentaux de la sécurité Web

La sécurité Web repose principalement sur les principes suivants :

- **Authentification** : vérifier l'identité de l'utilisateur.
- **Autorisation** : vérifier si l'utilisateur authentifié peut accéder à une ressource.
- **Confidentialité** : protéger les identifiants et les données pendant le transport avec HTTPS en production.
- **Intégrité** : empêcher la modification des données pendant leur transmission.
- **Gestion des mots de passe** : ne jamais stocker un mot de passe en clair ; utiliser un algorithme de hash adapté comme BCrypt.
- **Moindre privilège** : donner uniquement les permissions nécessaires à chaque rôle.
- **Protection des sessions** : utiliser des sessions stateless ou des tokens avec une durée de vie et une révocation maîtrisées.

HTTP Basic Auth encode les identifiants dans l'en-tête `Authorization`. Cet encodage n'est pas un chiffrement : HTTPS est donc obligatoire en production. Dans ce projet, les mots de passe sont protégés en base avec BCrypt et l'API fonctionne sans session serveur.

### Fonctionnement de Spring Security dans ce projet

La configuration de [SecurityConfig.java](src/main/java/ma/youcode/covoiturage/config/SecurityConfig.java) :

1. désactive CSRF pour cette API REST stateless ;
2. autorise `/api/v1/auth/**` et la documentation Swagger sans authentification ;
3. exige une authentification pour les autres endpoints ;
4. active HTTP Basic ;
5. utilise `CustomUserDetailsService` pour charger l'utilisateur par e-mail ;
6. utilise `BCryptPasswordEncoder` pour vérifier le mot de passe ;
7. exécute `RequestLoggingFilter` et `RoleCheckFilter` autour du filtre Basic Authentication.

`@EnableMethodSecurity` permet également d'utiliser, si nécessaire, des annotations comme `@PreAuthorize` au niveau des méthodes de service ou des contrôleurs.

### Architecture Spring Security

```mermaid
flowchart LR
    Client[Client ou Postman] --> Chain[SecurityFilterChain]
    Chain --> Basic[BasicAuthenticationFilter]
    Basic --> UDS[CustomUserDetailsService]
    UDS --> Repo[UtilisateurRepository]
    Repo --> DB[(PostgreSQL)]
    Basic --> Encoder[BCryptPasswordEncoder]
    Encoder --> Decision{Authentifié ?}
    Decision -->|Non| Reject[401 Unauthorized]
    Decision -->|Oui| Role[RoleCheckFilter / Method Security]
    Role --> Controller[Controller REST]
    Controller --> Service[Service métier]
```

### Flux d'authentification HTTP Basic

```mermaid
sequenceDiagram
    participant C as Client/Postman
    participant S as Spring Security
    participant U as UserDetailsService
    participant DB as PostgreSQL
    participant API as Controller REST

    C->>S: Requête + Authorization: Basic base64(email:password)
    S->>U: loadUserByUsername(email)
    U->>DB: Recherche par e-mail
    DB-->>U: Utilisateur + hash BCrypt + rôle
    U-->>S: UserDetails
    S->>S: Vérification BCrypt(password, hash)
    alt Identifiants invalides
        S-->>C: 401 Unauthorized
    else Identifiants valides
        S->>API: Requête authentifiée
        API-->>C: Réponse HTTP
    end
```

## 8. Exemple de publication d'un trajet

```json
{
  "vehiculeId": 1,
  "placesProposees": 3,
  "pointsArret": [
    {
      "ville": "Rabat",
      "ordre": 0,
      "heurePassage": "2026-11-25T17:00:00",
      "prixDepuisDepart": 0
    },
    {
      "ville": "Casablanca",
      "ordre": 1,
      "heurePassage": "2026-11-25T18:15:00",
      "prixDepuisDepart": 40
    },
    {
      "ville": "Marrakech",
      "ordre": 2,
      "heurePassage": "2026-11-25T21:30:00",
      "prixDepuisDepart": 120
    }
  ]
}
```

## 9. Installation et lancement

### Prérequis

- Java 17 ;
- Maven ;
- Docker et Docker Compose ;
- PostgreSQL 16 si Docker n'est pas utilisé.

### 9.1 Configuration

La configuration principale se trouve dans `src/main/resources/application.properties`. Avant le démarrage, vérifier :

- l'URL JDBC PostgreSQL ;
- le nom de la base ;
- l'utilisateur et le mot de passe PostgreSQL ;
- le port utilisé par l'application ;
- `spring.jpa.hibernate.ddl-auto` selon l'environnement.

Pour le développement local, les valeurs PostgreSQL utilisées par défaut sont :

```text
URL          : jdbc:postgresql://localhost:5433/covoiturage
Utilisateur  : postgres
Mot de passe : postgres
```

Ne pas utiliser ces identifiants par défaut en production. Les secrets doivent être fournis par des variables d'environnement ou un gestionnaire de secrets.

### 9.2 Démarrer PostgreSQL

```bash
docker compose up -d postgres
```

### 9.3 Installer les dépendances et lancer l'application

Le wrapper Maven télécharge et utilise la version Maven attendue par le projet :

```bash
./mvnw clean install -DskipTests
```

Lancer ensuite l'application :

```bash
./mvnw spring-boot:run
```

Sous Windows :

```powershell
.\mvnw.cmd spring-boot:run
```

La base de données de développement utilise actuellement :

```text
URL          : jdbc:postgresql://localhost:5433/covoiturage
Utilisateur  : postgres
Mot de passe : postgres
```

### 9.4 Vérifier l'application

Une fois l'application démarrée :

- Swagger UI : [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- OpenAPI JSON : [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- API : `http://localhost:8080/api/v1`

## 10. Vérification

Compiler le projet sans exécuter les tests :

```bash
./mvnw clean compile -DskipTests
```

Tester les endpoints avec Swagger UI ou un client HTTP. Les erreurs de validation et les exceptions métier sont transformées en réponses HTTP par `GlobalExceptionHandler`.

## 11. Tests et validation

### 11.1 Tests unitaires JUnit 5 et Mockito

Les services d'inscription sont testés sans base de données avec JUnit 5 et Mockito :

- inscription valide d'un conducteur ;
- inscription valide d'un passager ;
- refus d'une adresse e-mail déjà utilisée avec `ConflictException` ;
- vérification que le mot de passe est haché avant l'appel au repository ;
- vérification que le rôle est défini correctement ;
- vérification que le mot de passe n'est pas présent dans le DTO de réponse.

Lancer uniquement les tests unitaires d'inscription :

```powershell
$env:JAVA_HOME = "C:\Users\<utilisateur>\.jdks\ms-17.0.21.0.2"
.\mvnw.cmd '-Dtest=ConducteurServiceImplTest,PassagerServiceImplTest' test
```

Résultat attendu : **4 tests exécutés, 0 échec, 0 erreur**.

Le test global `contextLoads` démarre toute l'application et nécessite PostgreSQL disponible sur le port configuré (`5433` en développement).

### 11.2 Tests Postman / cURL avec Basic Auth

Après avoir démarré l'application, les inscriptions sont publiques :

```bash
curl -i -X POST http://localhost:8080/api/v1/auth/register/conducteur \
  -H "Content-Type: application/json" \
  -d '{"nom":"El Amrani","prenom":"Yassine","email":"conducteur@example.com","password":"password123","telephone":"0612345678","numeroPermis":"PERMIS-123"}'
```

```bash
curl -i -X POST http://localhost:8080/api/v1/auth/register/passager \
  -H "Content-Type: application/json" \
  -d '{"nom":"Hasani","prenom":"Mouhssin","email":"passager@example.com","password":"password123","telephone":"0698765432"}'
```

Pour appeler un endpoint protégé avec HTTP Basic :

```bash
curl -i -u passager@example.com:password123 \
  http://localhost:8080/api/v1/passagers
```

### 11.3 Scénarios de validation

| # | Scénario | Résultat attendu |
|---:|---|---|
| 1 | Inscription d'un conducteur valide | `201 Created`, sans mot de passe dans la réponse |
| 2 | Inscription d'un passager valide | `201 Created` |
| 3 | Inscription avec un e-mail déjà utilisé | `409 Conflict` |
| 4 | Inscription avec des données obligatoires manquantes | `400 Bad Request` |
| 5 | Vérification en base de données | Mot de passe stocké sous forme de hash BCrypt |
| 6 | Endpoint protégé avec des identifiants valides | `200 OK` |
| 7 | Endpoint protégé sans authentification | `401 Unauthorized` |
| 8 | Endpoint protégé avec un mauvais mot de passe | `401 Unauthorized` |
