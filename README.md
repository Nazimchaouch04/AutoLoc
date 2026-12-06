# 🚗 AutoLoc API — Étude de cas ASI 26-27

> **Plateforme de gestion de location de véhicules multi-agences**
> 🎓 ESPRIT — UP ASI (Architecture des Systèmes d'Information) — ASI 26-27

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-build-C71A36?logo=apachemaven&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL%20%2F%20H2-database-4479A1?logo=mysql&logoColor=white)
![OpenAPI](https://img.shields.io/badge/Swagger%20%2F%20OpenAPI-3.0.3-85EA2D?logo=swagger&logoColor=black)
![Lombok](https://img.shields.io/badge/Lombok-enabled-BC4521)
![Tests](https://img.shields.io/badge/Tests-15%20passing-brightgreen)

---

## 📑 Sommaire

1. [🎯 Présentation & État d'avancement](#-présentation--état-davancement)
2. [🧰 Stack technique](#-stack-technique)
3. [📋 Prérequis](#-prérequis)
4. [📂 Architecture & Structure du projet](#-architecture--structure-du-projet)
5. [⚙️ Configuration](#️-configuration)
6. [🗃️ Modèle de données & Associations JPA](#️-modèle-de-données--associations-jpa)
7. [🧩 Patrons de conception (GoF)](#-patrons-de-conception-gof)
8. [🔁 Affectations & Gestion transactionnelle (`@Transactional`)](#-affectations--gestion-transactionnelle-transactional)
9. [🌐 API REST, DTO, Validation & Swagger](#-api-rest-dto-validation--swagger)
10. [🔎 Requêtes JPQL, Statistiques & Scheduler](#-requêtes-jpql-statistiques--scheduler)
11. [🛡️ Couche transverse : Spring AOP](#️-couche-transverse--spring-aop)
12. [▶️ Lancer l'application et les tests](#️-lancer-lapplication-et-les-tests)
13. [👤 Auteur](#-auteur)

---

## 🎯 Présentation & État d'avancement

**AutoLoc** est une application back-end Spring Boot en architecture en couches (*Layered Architecture*) exposant une API REST pour la gestion multi-agences de location de véhicules : flotte, clients, réservations, contrats, paiements, maintenances, tarification, tâches planifiées et statistiques.

| Séance / Module | Thème | Statut |
|---|---|---|
| **Séances 1 & 2** | Init Spring Boot / Maven, MySQL, profil `dev`, `DataLoader`, 9 entités JPA + Lombok | ✅ Implémenté |
| **Séance 3** | Associations JPA (`@OneToOne`, `@OneToMany`, `@ManyToOne`, `@ManyToMany`), cascade & fetch | ✅ Implémenté |
| **Séance 4** | Patrons GoF : `Strategy`, `Factory`, `Observer`, `Singleton` | ✅ Implémenté |
| **Séances 5 & 6** | Couches `Repository` et `Service` (SOLID, injection par constructeur) | ✅ Implémenté |
| **Séances 7 & 9** | Contrôleurs REST, DTO (`record`), Bean Validation (`@Valid`), Mappers, `@RestControllerAdvice`, OpenAPI/Swagger | ✅ Implémenté |
| **Séance 8** | Affectations / désaffectations bidirectionnelles & `@Transactional` | ✅ Implémenté |
| **Séances 10 & 11** | Requêtes dérivées, JPQL, agrégations, pagination, statistiques & Spring Scheduler | ✅ Implémenté |
| **Séance 12** | Spring AOP : journalisation, mesure de performance, contrôle de rôle (`@RequireRole`) | ✅ Implémenté |
| **Séance 13** | Suite de tests (H2 en mémoire, intégration, `MockMvc`) & qualité | ✅ Implémenté (15 tests) |

---

## 🧰 Stack technique

| Technologie | Version / Détail | Rôle |
|---|---|---|
| ☕ **Java** | 17 | Langage |
| 🍃 **Spring Boot** | 4.1.1 | Framework applicatif (`webmvc`, `data-jpa`, `validation`, `aspectj`, `actuator`) |
| 📦 **Maven** | Wrapper (`mvnw`) | Gestion des dépendances et build |
| 🗄️ **MySQL / MariaDB** | Port `3306` (`autoloc_db`) | Base de données en développement |
| 🧪 **H2 Database** | En mémoire (`MODE=MySQL`) | Base de données pour les tests automatisés |
| 📖 **SpringDoc OpenAPI** | `3.0.3` | Documentation interactive Swagger UI |
| 🌶️ **Lombok** | Annotation processing | Réduction du code répétitif (`@Getter`, `@Setter`, `@Slf4j`, `@AllArgsConstructor`) |

---

## 📋 Prérequis

- ✅ **JDK 17+**
- ✅ **MySQL / MariaDB** démarré sur le port `3306` pour lancer l'application avec le profil `dev` (inutile pour `mvnw test`, qui utilise H2 en mémoire)
- ✅ Plugin **Lombok** installé et *Enable annotation processing* activé dans IntelliJ IDEA

---

## 📂 Architecture & Structure du projet

```
autoloc-api
├── 📁 docs
│   ├── 📄 index.html
│   └── 🖼️ modele-ea-autoloc.png
├── 📁 src
│   ├── 📁 main
│   │   ├── 📁 java/tn/esprit/autoloc
│   │   │   ├── 📄 AutolocApiApplication.java          (@EnableScheduling)
│   │   │   ├── 📁 aspect                              → LoggingAspect, PerformanceAspect, RoleCheckAspect, @RequireRole
│   │   │   ├── 📁 config                              → DataLoader (@Profile("dev")), OpenApiConfig
│   │   │   ├── 📁 domain                              → 9 entités JPA + 5 énumérations
│   │   │   ├── 📁 exception                           → GlobalExceptionHandler, ResourceNotFoundException, BusinessException, UnauthorizedRoleException
│   │   │   ├── 📁 repository                          → 9 interfaces JpaRepository (requêtes dérivées, JPQL, pagination)
│   │   │   ├── 📁 scheduler                           → ContratEcheanceScheduler
│   │   │   ├── 📁 service                             → 9 services CRUD/métier + StatistiqueService + TarificationService
│   │   │   │   ├── 📁 event                           → Pattern Observer (ReservationObserver, ReservationEventPublisher, Audit & Notification)
│   │   │   │   └── 📁 tarification                    → Patterns Strategy, Factory & Singleton
│   │   │   └── 📁 web
│   │   │       ├── 📁 controller                      → 11 contrôleurs REST (entités, tarification, statistiques)
│   │   │       └── 📁 dto                             → Request/Response DTOs (@Valid) + VehiculeMapper + AutoLocMapper
│   │   └── 📁 resources
│   │       ├── ⚙️ application.properties
│   │       └── ⚙️ application-dev.properties
│   └── 📁 test
│       ├── 📁 java/tn/esprit/autoloc                  → AssociationsCascadeTest, TarificationStrategyTest, AutoLocWorkflowIntegrationTest, AutoLocWebMvcTest
│       └── 📁 resources/application.properties        → Configuration H2 en mémoire
└── 📄 pom.xml
```

---

## ⚙️ Configuration

### `src/main/resources/application.properties`

- Port : `8081` (context-path : `/autoloc`)
- Base de données : `jdbc:mysql://localhost:3306/autoloc_db?createDatabaseIfNotExist=true`
- Profil actif : `dev`

### `src/main/resources/application-dev.properties`

- `spring.jpa.hibernate.ddl-auto=update`
- Logs SQL activés (`show-sql=true`, `format_sql=true`)
- `DataLoader` (`@Profile("dev")`) : insère 3 véhicules de démonstration au premier démarrage si la table est vide.

### `src/test/resources/application.properties`

- Base **H2 en mémoire** (`jdbc:h2:mem:autoloc_test;MODE=MySQL;DB_CLOSE_DELAY=-1`, `ddl-auto=create-drop`) pour exécuter les tests indépendamment de MySQL.

---

## 🗃️ Modèle de données & Associations JPA

![Modèle Entités/Associations - Étude de cas AutoLoc](docs/modele-ea-autoloc.png)

### Entités et relations (`tn.esprit.autoloc.domain`)

| Entité | Identifiant | Associations & Stratégies JPA |
|---|---|---|
| **Agence** | `idAgence` | `@OneToMany` vers `Employe` et `Vehicule` (sans cascade `REMOVE` pour préserver les véhicules) |
| **Vehicule** | `idVehicule` | `@ManyToOne(LAZY)` vers `Agence` · `@OneToMany(ALL, orphanRemoval = true)` vers `Maintenance` · `@OneToMany` vers `Reservation` · `@ManyToMany(PERSIST, MERGE)` vers `Equipement` (`vehicule_equipement`) |
| **Equipement** | `idEquipement` | `@ManyToMany(mappedBy = "equipements")` vers `Vehicule` |
| **Client** | `idClient` | `@OneToMany(mappedBy = "client")` vers `Reservation` |
| **Employe** | `idEmploye` | `@ManyToOne(LAZY, optional = false)` vers `Agence` |
| **Reservation** | `idReservation` | `@ManyToOne(LAZY, optional = false)` vers `Client` et `Vehicule` · `@OneToOne(mappedBy = "reservation")` vers `Contrat` |
| **Contrat** | `idContrat` | `@OneToOne(LAZY, optional = false)` vers `Reservation` · `@OneToMany(ALL, orphanRemoval = true)` vers `Paiement` |
| **Paiement** | `idPaiement` | `@ManyToOne(LAZY, optional = false)` vers `Contrat` |
| **Maintenance** | `idMaintenance` | `@ManyToOne(LAZY, optional = false)` vers `Vehicule` |

### Énumérations (`@Enumerated(EnumType.STRING)`)

`CategorieVehicule` (`CITADINE`, `BERLINE`, `SUV`, `UTILITAIRE`) · `StatutVehicule` (`DISPONIBLE`, `LOUE`, `MAINTENANCE`) · `RoleEmploye` (`AGENT`, `MANAGER`) · `StatutReservation` (`EN_ATTENTE`, `CONFIRMEE`, `ANNULEE`, `TERMINEE`) · `ModePaiement` (`CARTE`, `ESPECES`, `VIREMENT`)

---

## 🧩 Patrons de conception (GoF)

| Patron | Implémentation | Rôle dans AutoLoc |
|---|---|---|
| **Singleton** | `TarificationConfigSingleton` | Centralise les barèmes globaux (coût équipement/jour `10.00`, majoration week-end `1.15`, remise longue durée `0.85`, seuil `7` jours) |
| **Strategy** | `TarificationStrategy`, `TarifStandardStrategy`, `TarifWeekendStrategy`, `TarifLongueDureeStrategy` | Calcule le montant de la location selon la période (standard, week-end ≤ 3j, longue durée ≥ 7j) et les équipements |
| **Factory** | `TarificationStrategyFactory` | Sélectionne dynamiquement la stratégie de tarification adaptée |
| **Observer** | `ReservationObserver`, `ReservationEventPublisher`, `AuditReservationObserver`, `NotificationClientObserver` | Journalise les transitions d'état et déclenche les notifications client lors de la confirmation ou l'annulation d'une réservation |

---

## 🔁 Affectations & Gestion transactionnelle (`@Transactional`)

Les services utilisent `@Transactional(readOnly = true)` par défaut et `@Transactional` sur les mutations afin de garantir l'atomicité et la cohérence bidirectionnelle :

- **Véhicule ↔ Agence / Équipements** : `affecterVehiculeAgence`, `desaffecterVehiculeAgence`, `affecterEquipementVehicule`, `desaffecterEquipementVehicule`
- **Employé ↔ Agence** : `addEmployePourAgence`, `affecterAgenceEmploye`, `transfererEmployeAgence`
- **Maintenance ↔ Véhicule** : `planifierMaintenance` (passage en `MAINTENANCE`), `cloturerMaintenance` (retour à `DISPONIBLE`)
- **Réservation** : `creerReservation` (contrôle de chevauchement via JPQL), `confirmerReservation`, `annulerReservation`, `terminerReservation`
- **Contrat & Paiements** : `genererContratDepuisReservation` (calcul automatique via `ITarificationService`), `ajouterPaiement`, `retirerPaiement` (suppression via `orphanRemoval`), `resilierContrat`

---

## 🌐 API REST, DTO, Validation & Swagger

Base URL : `http://localhost:8081/autoloc`

- **Swagger UI** : `http://localhost:8081/autoloc/swagger-ui.html`
- **Spécification OpenAPI** : `http://localhost:8081/autoloc/v3/api-docs`

### Principaux groupes d'endpoints

| Contrôleur | Préfixe | Exemples d'endpoints |
|---|---|---|
| `AgenceRestController` | `/agence` | `GET /retrieve-all-agences`, `POST /add-agence`, `PUT /modify-agence/{id}`, `DELETE /remove-agence/{id}` |
| `EmployeRestController` | `/employe` | CRUD + `PUT /affecter-agence/{idAgence}/{idEmploye}` |
| `VehiculeRestController` | `/vehicule` | CRUD + `GET /par-statut`, `GET /disponibles`, `PUT /{id}/affecter-agence/{idAgence}`, `PUT /{id}/desaffecter-agence`, `PUT /{id}/affecter-equipement/{idEquipement}`, `DELETE /{id}/desaffecter-equipement/{idEquipement}` |
| `EquipementRestController` | `/equipement` | CRUD complet |
| `ClientRestController` | `/client` | CRUD complet |
| `MaintenanceRestController` | `/maintenance` | `POST /planifier/{vehicule-id}`, `PUT /cloturer/{maintenance-id}`, CRUD |
| `ReservationRestController` | `/reservation` | `POST /add-reservation`, `PUT /{id}/confirmer`, `PUT /{id}/annuler`, `PUT /{id}/terminer`, CRUD |
| `ContratRestController` | `/contrat` | `POST /generer/{reservation-id}`, `POST /{id}/paiements`, `DELETE /{id}/paiements/{paiement-id}`, `PUT /{id}/resilier`, CRUD |
| `PaiementRestController` | `/paiement` | Consultation, modification, suppression |
| `TarificationRestController` | `/tarification` | `GET /calculer?vehiculeId=...&dateDebut=...&dateFin=...` |
| `StatistiqueController` | `/statistiques` | `GET /agences`, `GET /global` |

Toutes les entrées sont validées par **Bean Validation** (`@Valid`) et les erreurs sont normalisées par `GlobalExceptionHandler` (`400 Bad Request`, `403 Forbidden`, `404 Not Found`).

---

## 🔎 Requêtes JPQL, Statistiques & Scheduler

- **Recherche avancée paginée (`VehiculeRepository`)** : recherche des véhicules disponibles par ville, catégorie et période en excluant les véhicules en maintenance ou déjà réservés (`Page<Vehicule>`).
- **Agrégations JPQL (`ContratRepository`, `PaiementRepository`)** : chiffre d'affaires par agence, chiffre d'affaires global, détection des contrats arrivant à échéance.
- **Statistiques (`StatistiqueController`)** : taux d'occupation et chiffre d'affaires par agence + totaux globaux.
- **Tâches planifiées (`ContratEcheanceScheduler`)** :
  - `libererVehiculesFinLocation()` (`0 0 1 * * *`) : clôture les réservations confirmées expirées et libère les véhicules (`DISPONIBLE`).
  - `alerterContratsProcheEcheance()` (`0 0 8 * * *`) : détecte et journalise les contrats arrivant à échéance dans les 48 heures.

---

## 🛡️ Couche transverse : Spring AOP

Implémentée dans `tn.esprit.autoloc.aspect` avec `spring-boot-starter-aspectj` :

- **`LoggingAspect`** : trace les entrées, sorties et exceptions des méthodes de la couche `service`.
- **`PerformanceAspect`** : mesure le temps d'exécution (`@Around`) des appels de services et signale les traitements lents (`> 500 ms`).
- **`RoleCheckAspect` + `@RequireRole`** : contrôle le rôle transmis via l'en-tête HTTP `X-User-Role` sur les opérations sensibles (`removeAgence`, `affecterAgenceEmploye`, `resilierContrat`), renvoyant `403 Forbidden` si le rôle est insuffisant.

---

## ▶️ Lancer l'application et les tests

### Démarrer l'API (profil `dev` avec MySQL)

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

### Exécuter la suite de tests (H2 en mémoire)

```bash
# Windows
mvnw.cmd test

# Linux / macOS
./mvnw test
```

Tests inclus (`15/15` passants) :
- `AutolocApiApplicationTests` : chargement du contexte Spring Boot
- `AssociationsCascadeTest` : vérification des cascades `PERSIST`, `REMOVE`, `orphanRemoval` et `@ManyToMany`
- `TarificationStrategyTest` : validation des stratégies de tarification, Factory et Singleton
- `AutoLocWorkflowIntegrationTest` : scénario bout-en-bout (affectations, réservations, anti-chevauchement, contrat, paiement, statistiques et scheduler)
- `AutoLocWebMvcTest` : validation DTO (`400`), endpoints REST, statistiques et contrôle d'accès AOP (`403` / `204`)

---

## 👤 Auteur

**Nazim Chaouch** — [@Nazimchaouch04](https://github.com/Nazimchaouch04)
🎓 ESPRIT — Honoris United Universities — *Se former autrement*
