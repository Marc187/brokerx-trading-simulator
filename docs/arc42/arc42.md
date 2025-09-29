# BrokerX - Documentation d’Architecture
Ce document, basé sur le modèle arc42, décrit l’architecture de la plateforme de courtage en ligne **BrokerX** dans le cadre du projet LOG430 (Phase 1).

## 1. Introduction et Objectifs

### Panorama des exigences
BrokerX est une plateforme de courtage en ligne destinée aux investisseurs particuliers.  
Dans cette première phase, l’application se concentre sur trois cas d’utilisation essentiels :
- [**UC01** : Inscription & Vérification d’identité](../ddd/UC/UC01.md)
- [**UC02** : Authentification & MFA](../ddd/UC/UC02.md)
- [**UC03** : Approvisionnement du portefeuille (dépôt virtuel)](../ddd/UC/UC03.md)

La sélection de ces cas d’utilisation a été effectuée à l’aide de la [priorisation MoSCoW](../ddd/UC/MoSCoW.md).

### Objectifs qualité
| Priorité | Objectif qualité | Scénario |
|----------|------------------|----------|
| 1 | **Sécurité** | Authentification robuste (MFA, gestion des sessions, mots de passe hachés) |
| 2 | **Disponibilité** | Prototype monolithique fonctionnel, accessible et stable |
| 3 | **Maintenabilité** | Architecture hexagonale, séparation claire domaine ↔ infrastructure |
| 4 | **Observabilité** | Journalisation structurée des événements (login, dépôts, erreurs) |

### Parties prenantes
- **Clients** : utilisateurs particuliers via interface web (front simple avec Thymeleaf).
- **Back-Office** : simulation de règlements.
- **Conformité/Risque** : respect KYC/AML (simulé en phase 1).
- **DevOps** : CI/CD rudimentaire, conteneurisation (Docker).

---

## 2. Contraintes d’architecture

| Contrainte | Description |
|------------|-------------|
| **Technologies imposées** | Java 17+, Spring Boot, PostgreSQL, Thymeleaf |
| **Style** | Architecture monolithique hexagonale |
| **Sécurité** | MFA optionnelle, mots de passe hachés (BCrypt), tokens JWT |
| **Observabilité** | Logs structurés, suivi des cas d’utilisation |
| **Évolution** | Préparer la transition vers microservices et event-driven (phases ultérieures) |

## 3. Portée et contexte du système

### Contexte métier

#### UC01 – Diagramme d’activité
<img src="../4plus1/process-view/activity-diagrams/uc01-activity-diagram.png" alt="UC01 Activity Diagram" width="600" style="margin-bottom:20px;">

#### UC02 – Diagramme d’activité
<img src="../4plus1/process-view/activity-diagrams/uc02-activity-diagram.png" alt="UC02 Activity Diagram" width="600" style="margin-bottom:20px;">

#### UC03 – Diagramme d’activité
<img src="../4plus1/process-view/activity-diagrams/uc03-activity-diagram.png" alt="UC03 Activity Diagram" width="600" style="margin-bottom:20px;">

BrokerX permet aux clients :
- de s’inscrire et vérifier leur identité,
- de s’authentifier et sécuriser l’accès (MFA),
- d’approvisionner leur portefeuille virtuel.

### Contexte technique
- **Application** : monolithe Java Spring Boot (hexagonal).
- **Base de données** : PostgreSQL avec migrations Flyway.
- **UI** : Thymeleaf + contrôleurs web Spring MVC.
- **Persistance** : JPA (Spring Data).
- **CI/CD** : GitHub Actions (lint, build, tests, déploiement Docker).

---

## 4. Stratégie de solution

| Problème | Approche de solution |
|----------|---------------------|
| **Séparation des responsabilités** | Architecture hexagonale (domain, ports, adapters) |
| **Persistance fiable** | PostgreSQL + JPA + Flyway |
| **Sécurité de base** | BCrypt + JWT + filtre Spring Security |
| **Évolutivité** | Préparation au découpage ultérieur en microservices |
| **Observabilité minimale** | Logs applicatifs (succès/échecs des UC) |

---

## 5. Vue des blocs de construction

#### Diagramme UML (Logique)
<img src="../4plus1/logical-view/uml-diagram.png" alt="UML Diagram" width="650" style="margin-bottom:25px;">

#### Diagramme des Packages (Développement)
<img src="../4plus1/development-view/package-diagram.png" alt="Packages Diagram" width="650" style="margin-bottom:25px;">

---

## 6. Vue d’exécution

#### Diagramme de cas d’utilisation
<img src="../4plus1/scenarios/use-case-diagram.png" alt="UseCase Diagram" width="600" style="margin-bottom:25px;">

#### UC01 – Diagramme de séquence
<img src="../4plus1/process-view/sequence-diagrams/uc01-sequence-diagram.png" alt="UC01 Sequence Diagram" width="600" style="margin-bottom:20px;">

#### UC02 – Diagramme de séquence
<img src="../4plus1/process-view/sequence-diagrams/uc02-sequence-diagram.png" alt="UC02 Sequence Diagram" width="600" style="margin-bottom:20px;">

#### UC03 – Diagramme de séquence
<img src="../4plus1/process-view/sequence-diagrams/uc03-sequence-diagram.png" alt="UC03 Sequence Diagram" width="600" style="margin-bottom:20px;">

---

## 7. Vue de déploiement

#### Diagramme de déploiement
<img src="../4plus1/deployment-view/deployment-diagram.png" alt="Deployment Diagram" width="650" style="margin-bottom:25px;">

---


## 8. Concepts transversaux
- Architecture hexagonale (domain ↔ ports ↔ adapters)
- Sécurité (auth, MFA, JWT, hachage)
- Gestion des erreurs uniforme (codes, logs)
- CI/CD rudimentaire avec GitHub Actions et de Runners
- Conteneurisation (Docker)

---

## 9. Décisions d’architecture

Veuillez consulter les fichiers suivants:
- [ADR001 – Choix de l’architecture hexagonale vs MVC](../adr/ADR001-hexagonal-architechture.md)
- [ADR002 – Choix de la persistance (PostgreSQL + JPA)](../adr/ADR002-data-persistence.md)
- [ADR003 – Stratégie d’authentification (BCrypt + JWT + MFA optionnelle)](../adr/ADR003-authentication-strategy.md)
---

## 10. Exigences qualité

### Sécurité
- Authentification robuste avec MFA optionnelle
- JWT avec expiration configurable
- Secrets via variables d’environnement

### Disponibilité
- Prototype monolithique stable, conteneurisé
- CI/CD avec pipeline automatisé (lint → build → tests → image Docker)

### Maintenabilité
- Code structuré par couches hexagonales
- Tests unitaires et intégration couvrant UC01–UC03

### Observabilité
- Journaux pour les événements métier (inscription, login, dépôt)

---

## 11. Risques et dettes techniques
| Risque                                | Impact                                                                                            | Mitigation                                                                                                          |
| ------------------------------------- | ------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------- |
| **MFA minimale**                      | L’authentification multifacteur est basique et peut être insuffisante face à des attaques ciblées | Prévoir un renforcement avec d’autres facteurs (app mobile, notifications push) et une meilleure UX de sécurité     |
| **Transactions financières simulées** | Pas de contrôle précis de la cohérence ni de l’intégrité des dépôts/retraits                      | Implémenter une gestion transactionnelle complète (ACID) et ajouter des tests de cohérence métier                   |
| **Observabilité limitée**             | Seulement des logs applicatifs, absence de métriques et de traçage distribué                      | Intégrer un outil d’observabilité (Prometheus, Grafana, OpenTelemetry) pour améliorer le monitoring et le debugging |


---

## 12. Glossaire
| Terme                    | Définition                                                                                                                                                          |
| ------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **UC01**                 | *Use Case 01* : Inscription & Vérification d’identité                                                                                                               |
| **UC02**                 | *Use Case 02* : Authentification & MFA                                                                                                                              |
| **UC03**                 | *Use Case 03* : Approvisionnement du portefeuille (dépôt virtuel)                                                                                                   |
| **KYC/AML**              | *Know Your Customer / Anti-Money Laundering* : ensemble de procédures réglementaires visant à vérifier l’identité des clients et à prévenir le blanchiment d’argent |
| **Hexagonal Architecture** | Patron architectural (*Ports & Adapters*) qui sépare strictement le domaine métier des infrastructures et des interfaces                                            |
| **MFA**                  | *Multi-Factor Authentication* : authentification reposant sur au moins deux facteurs distincts (mot de passe, SMS, application mobile, etc.)                        |
| **JWT**                  | *JSON Web Token* : jeton sécurisé au format JSON, signé numériquement, utilisé pour l’authentification et l’autorisation                                            |
| **CI/CD**                | *Continuous Integration / Continuous Deployment* : pratiques visant à automatiser l’intégration, les tests et le déploiement d’une application                      |
| **DAO**                  | *Data Access Object* : couche d’abstraction pour accéder aux données en base                                                                                        |
| **ORM**                  | *Object-Relational Mapping* : technique permettant de manipuler une base relationnelle via des objets (ex. : JPA/Hibernate)                                         |
| **Flyway**               | Outil de migration de bases de données qui gère l’historique et l’évolution des schémas                                                                             |
| **MVC**                  | *Model-View-Controller* : patron architectural classique séparant les données, la logique et l’interface                                                            |
| **REST**                 | *Representational State Transfer* : style architectural pour concevoir des API web, basé sur HTTP et des ressources identifiées par URL                             |
| **API**                  | *Application Programming Interface* : interface exposant des fonctionnalités ou des données à d’autres applications                                                 |
| **SSH**                  | *Secure Shell* : protocole sécurisé pour l’administration et la communication à distance                                                                            |
| **BD (Base de données)** | Système de stockage structuré des données persistantes, ici PostgreSQL                                                                                              |
| **Container (Docker)**   | Unité logicielle standardisée qui regroupe le code et ses dépendances pour garantir un déploiement portable et reproductible                                        |


