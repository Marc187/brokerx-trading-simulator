> **Document de cours archivé.** Ce dossier conserve le rapport de phase 2. Pour les modes HTTP et Kafka actuels, consulter [la synthèse arc42](README.md).

# BrokerX - Documentation d’Architecture
Ce document, basé sur le modèle arc42, décrit l’architecture de la plateforme de courtage en ligne **BrokerX** dans le cadre du projet LOG430 (Phase 2).

# 1. Introduction et Objectifs

## Panorama des exigences

BrokerX est une **plateforme de courtage en ligne** destinée aux investisseurs particuliers.
Après une première phase centrée sur un **prototype monolithique hexagonal**, la **phase 2** étend le périmètre fonctionnel et technologique pour transformer le système en une **architecture distribuée basée sur des services (microservices)**, exposant une **API RESTful sécurisée** et mesurable via une **infrastructure d’observabilité complète**.

### Cas d’utilisation couverts
- **Phase 1 (déjà implémentés)**
  - **UC01** : Inscription & Vérification d’identité
  - **UC02** : Authentification & MFA
  - **UC03** : Approvisionnement du portefeuille (dépôt virtuel)
- **Phase 2 (nouveaux cas ajoutés)**
  - **UC05** : Placement d’un ordre (marché/limite) avec contrôles pré-trade
  - **UC07** : Appariement interne & exécution

Ces deux nouveaux cas d’utilisation forment le **cœur transactionnel du système**, en introduisant la gestion des ordres et leur exécution automatique selon la priorité prix/temps.

### Objectifs de la phase 2
- Exposer une **API RESTful** versionnée et documentée (Swagger/OpenAPI).
- Introduire une **architecture microservices** orchestrée par une **API Gateway** (Spring Cloud Gateway).
- Mettre en place une **infrastructure d’observabilité** complète : logs structurés, métriques Prometheus, dashboards Grafana (4 Golden Signals).
- Ajouter du **load balancing** et du **caching** pour améliorer la performance et la résilience.
- Garantir la **traçabilité des transactions** via un **journal d’audit immuable** et une gestion stricte de l’idempotence.
- Démontrer des **gains mesurés** sur la latence (P95), le throughput et la disponibilité.

---

## Objectifs qualité

| Priorité | Objectif qualité | Scénario illustratif |
|-----------|------------------|----------------------|
| 1 | **Performance** | Traitement d’un ordre en < 250 ms (P95) sur architecture microservices avec load balancing |
| 2 | **Disponibilité** | Tolérance aux pannes via redondance d’instances ; 95,5 % de disponibilité cible |
| 3 | **Sécurité** | Authentification JWT, validation d’entrée, MFA, contrôle d’accès au niveau Gateway |
| 4 | **Observabilité** | Mesure continue des 4 Golden Signals (latence, trafic, erreurs, saturation) |
| 5 | **Maintenabilité** | Architecture hexagonale maintenue par service ; CI/CD automatisé |
| 6 | **Conformité** | Contrôles pré-trade, audit immuable, gestion idempotente des ordres |

---

## Évolution depuis la phase 1

| Aspect | Phase 1 (Monolithique) | Phase 2 (Microservices) |
|--------|------------------------|--------------------------|
| **Architecture** | Monolithe Spring Boot hexagonal | Microservices isolés (Auth, Ordres, Portefeuille, Matching) orchestrés via Gateway |
| **Communication** | Appels internes Java | REST API + HTTP JSON  |
| **Sécurité** | Authentification locale (JWT) | Auth via Gateway + CORS + tokens signés |
| **Observabilité** | Logs applicatifs simples | Logs structurés + Prometheus + Grafana |
| **Performance** | Latence P95 ≤ 500 ms (UC03) | Latence P95 ≤ 250 ms, scaling horizontal |
| **Tests** | Unitaires / intégration / CI Docker | Tests de charge (k6) + comparatifs avant/après |



# 2. Contraintes d’architecture

| Type | Contrainte | Description |
|------|-------------|-------------|
| **Technique** | Langage & Framework | Java 17+, Spring Boot 3.x pour tous les services (Auth, Ordres, Portefeuille, Marché). |
| **Technique** | Base de données | PostgreSQL conteneurisé, migrations Flyway, schéma séparé par service. |
| **Technique** | Conteneurisation | Docker Compose (ou Swarm) : chaque service possède un Dockerfile multi-stage et un healthcheck `/actuator/health`. |
| **Architecture** | Passerelle d’API | Spring Cloud Gateway centralise la sécurité (JWT, CORS), le routage et les logs. |
| **Architecture** | Communication | API REST JSON entre microservices ; aucune base partagée. |
| **Performance** | Cibles NFR | Latence P95 ≤ 250 ms, ≥ 800 ordres/s, disponibilité ≥ 95,5 %. |
| **Performance** | Load balancing & cache | NGINX ou Traefik pour l’équilibrage ; cache mémoire/Redis pour les endpoints coûteux. |
| **Sécurité** | Authentification | JWT signé ; MFA possible ; secrets via variables d’environnement. |
| **Observabilité** | Monitoring | Prometheus + Grafana ; métriques (latence, trafic, erreurs, saturation) ; logs structurés JSON. |
| **CI/CD** | Pipeline | GitHub Actions : lint → build → tests → image → déploiement (< 10 min). |
| **Organisationnelle** | Déploiement | Tout le système doit fonctionner avec un simple `docker compose up`. |
| **Évolution** | Scalabilité | Services stateless, réplicables horizontalement ; préparation à une future architecture event-driven. |
| **Conformité** | Audit & intégrité | Journal d’audit immuable ; contrôles pré-trade ; opérations idempotentes. |


# 3. Portée et contexte du système

### Contexte métier

#### UC01 – Diagramme d’activité
<img src="../4plus1/process-view/activity-diagrams/activity-diagram-uc01.png" alt="UC01 Activity Diagram" width="600" style="margin-bottom:20px;">

#### UC02 – Diagramme d’activité
<img src="../4plus1/process-view/activity-diagrams/activity-diagram-uc02.png" alt="UC02 Activity Diagram" width="600" style="margin-bottom:20px;">

#### UC03 – Diagramme d’activité
<img src="../4plus1/process-view/activity-diagrams/activity-diagram-uc03.png" alt="UC03 Activity Diagram" width="600" style="margin-bottom:20px;">

#### UC05 – Diagramme d’activité
<img src="../4plus1/process-view/activity-diagrams/activity-diagram-uc05.png" alt="UC03 Activity Diagram" width="600" style="margin-bottom:20px;">

#### UC07 – Diagramme d’activité
<img src="../4plus1/process-view/activity-diagrams/activity-diagram-uc07.png" alt="UC03 Activity Diagram" width="600" style="margin-bottom:20px;">

BrokerX (Phase 2) permet aux **investisseurs particuliers** :
- de **créer un compte** et vérifier leur identité (UC01),
- de **s’authentifier** et sécuriser leur accès (UC02),
- d’**approvisionner leur portefeuille** (UC03),
- de **placer des ordres d’achat ou de vente** avec contrôles pré-trade (UC05),
- et d’assurer **l’appariement automatique** des ordres selon la priorité prix/temps (UC07).

## Contexte technique

L’architecture de la phase 2 repose sur une **approche microservices** déployée via **Docker Compose**, avec communication REST et supervision centralisée.

### Composants clés :
- **API Gateway** (Spring Cloud Gateway) : routage, authentification JWT, CORS.
- **Auth Service** : gestion des comptes, MFA, tokens.
- **Order Service** : placement, validation et suivi des ordres (UC05).
- **Matching Service** : moteur d’appariement interne et génération des exécutions (UC07).
- **Wallet Service** : gestion des soldes et positions.
- **Prometheus + Grafana** : observabilité et tableaux de bord (latence, erreurs, trafic, saturation).
- **PostgreSQL** : base de données séparée par domaine.
---

## 4. Stratégie de solution
La stratégie de solution de la phase 2 consiste à **faire évoluer BrokerX d’un prototype monolithique vers une architecture microservices distribuée**, tout en améliorant la performance, la sécurité et l’observabilité.

---

### Objectifs principaux

1. **Découplage du monolithe** en services indépendants (Auth, Order, Matching, Wallet).
2. **Exposition d’une API RESTful** versionnée, documentée et sécurisée (Swagger + JWT).
3. **Mise en place d’une Gateway centralisée** (Spring Cloud Gateway) pour le routage, l’authentification et la gestion des erreurs.
4. **Amélioration des performances** grâce au **load balancing** (NGINX) et au **caching** (Redis ou mémoire).
5. **Observabilité complète** : intégration de Prometheus et Grafana pour les métriques et les tableaux de bord.
6. **CI/CD automatisé** : pipeline GitHub Actions avec lint, build, test et déploiement Docker.

---

## Problèmes clés et solutions retenues

| Problème | Solution proposée |
|-----------|-------------------|
| **Couplage fort du monolithe** | Migration vers une architecture **hexagonale par microservice**, avec communication REST entre domaines. |
| **Routage centralisé et sécurité** | Utilisation de **Spring Cloud Gateway** pour regrouper les routes, valider les JWT et gérer les CORS. |
| **Performance sous charge** | Ajout d’un **load balancer (NGINX)** devant les instances critiques (Order et Matching). |
| **Temps de réponse et charge DB** | Implémentation d’un **cache en mémoire/Redis** pour les requêtes répétées. |
| **Manque de visibilité opérationnelle** | Instrumentation avec **Prometheus (métriques)** et **Grafana (dashboards)** couvrant les 4 Golden Signals. |
| **Suivi des erreurs et logs** | Adoption d’un **logging structuré JSON** corrélé par `traceId` pour le suivi interservices. |
| **Déploiement manuel** | **CI/CD** avec GitHub Actions pour build, test et déploiement automatiques sur Docker Compose. |
| **Gestion d’audit et d’intégrité** | Journal d’audit immuable et idempotence sur les opérations sensibles (dépôts, ordres, exécutions). |

---

## Architecture cible

L’architecture globale repose sur 4 microservices métier, chacun autonome, orchestrés via une Gateway :

- **Auth Service** : inscription, authentification, MFA, gestion des JWT.
- **Order Service** : réception et validation des ordres clients (UC05).
- **Matching Service** : appariement interne et génération d’exécutions (UC07).
- **Wallet Service** : mise à jour des positions et soldes.
- **API Gateway** : point d’entrée unique pour les clients (sécurité et routage).

---

## Technologies principales

| Domaine | Outils / Frameworks |
|----------|---------------------|
| **Backend** | Spring Boot, Spring Web, Spring Security, Spring Data JPA |
| **Gateway** | Spring Cloud Gateway |
| **Base de données** | PostgreSQL (1 par service) + Flyway |
| **Conteneurisation** | Docker Compose  |
| **CI/CD** | GitHub Actions |
| **Observabilité** | Prometheus, Grafana, Actuator |
| **Load balancing** | NGINX |
| **Tests de charge** | k6 |
| **Documentation API** | OpenAPI / Swagger UI |

---

## 5. Vue des blocs de construction

### Diagrammes UML (Logique)

#### Diagramme de classe du Auth Service
<img src="../4plus1/logical-view/class-diagram-auth-service.png" alt="UML Diagram" width="650">

#### Diagramme de classe du Wallet Service
<img src="../4plus1/logical-view/class-diagram-wallet-service.png" alt="UML Diagram" width="650">

#### Diagramme de classe du Order Service
<img src="../4plus1/logical-view/class-diagram-order-service.png" alt="UML Diagram" width="650">

#### Diagramme de classe du Matching Service
<img src="../4plus1/logical-view/class-diagram-matching-service.png" alt="UML Diagram" width="650">


### Diagrammes des Packages (Développement)

Pour tous les services, les diagrammes de packages sont très similaires, car ils suivent l’architecture hexagonale. Les adapters (entrants et sortants) utilisent/implementent les ports, tandis que le package application, qui contient les use cases est aussi un adapter utilise/implémente également les ports. Les ports et les adapters dépendent tous deux du domaine, cœur métier de l’application. Enfin, le package config n’est utilisé par aucun autre module puisqu’il contient uniquement les classes de configuration Spring Boot servant à la création des beans.

#### Diagramme de Package du Auth Service
<img src="../4plus1/development-view/package-diagram-auth-service.png" alt="Packages Diagram" width="650">

#### Diagramme de Package du Wallet Service
<img src="../4plus1/development-view/package-diagram-wallet-service.png" alt="Packages Diagram" width="650">

#### Diagramme de Package du Order Service
<img src="../4plus1/development-view/package-diagram-order-service.png" alt="Packages Diagram" width="650">

#### Diagramme de Package du Matching Service
<img src="../4plus1/development-view/package-diagram-matching-service.png" alt="Packages Diagram" width="650">


#### Diagramme ER
<img src="../persistence/database-er-diagram.png" alt="Packages Diagram" width="650">

---

## 6. Vue d’exécution

### Diagramme de cas d’utilisation
<img src="../4plus1/scenarios/use-case-diagram.png" alt="UseCase Diagram" width="600">

### UC01 – Diagramme de séquence
<img src="../4plus1/process-view/sequence-diagrams/uc01-sequence-diagram.png" alt="UC01 Sequence Diagram" width="600">

### UC02 – Diagramme de séquence
<img src="../4plus1/process-view/sequence-diagrams/uc02-sequence-diagram.png" alt="UC02 Sequence Diagram" width="600">

### UC03 – Diagramme de séquence
<img src="../4plus1/process-view/sequence-diagrams/uc03-sequence-diagram.png" alt="UC03 Sequence Diagram" width="600">

### UC05 – Diagramme de séquence
<img src="../4plus1/process-view/sequence-diagrams/uc05-sequence-diagram.png" alt="UC05 Sequence Diagram" width="600">

### UC07 – Diagramme de séquence
<img src="../4plus1/process-view/sequence-diagrams/uc07-sequence-diagram.png" alt="UC07 Sequence Diagram" width="600">

---

## 7. Vue de déploiement

### Diagramme de déploiement
Ce diagramme illustre le **déploiement complet de la plateforme BrokerX** dans un environnement **Docker Compose** hébergé sur une **machine virtuelle Ubuntu Linux**.
Chaque microservice (Auth, Order, Wallet, Matching) s’exécute dans son propre conteneur Spring Boot, connecté à une base PostgreSQL dédiée.
Un **Nginx reverse proxy** répartit le trafic interne entre les services, tandis qu’une **API Gateway** (Spring Cloud Gateway) agit comme point d’entrée central sécurisé depuis le frontend web React.
Les communications externes passent par Internet et un serveur SMTP, et le déploiement est automatisé via **GitHub Actions** exécuté sur un **runner auto-hébergé**.
Cette architecture conteneurisée favorise la **scalabilité horizontale** et la **haute disponibilité** grâce à la possibilité de répliquer les services critiques.

<img src="../4plus1/deployment-view/deployment-diagram.png" alt="Deployment Diagram" width="650">

---


## 8. Concepts transversaux
Les microservices de BrokerX partagent plusieurs concepts clés assurant cohérence, sécurité et performance du système distribué.

| Domaine | Concept principal |
|----------|-------------------|
| **Sécurité** | Authentification JWT validée par la Gateway, mots de passe hachés (BCrypt), secrets via variables d’environnement. |
| **Communication** | Appels REST JSON entre services, routage centralisé via Spring Cloud Gateway. |
| **Persistance** | Une base PostgreSQL par service, migrations Flyway, transactions ACID. |
| **Observabilité** | Prometheus + Grafana pour les métriques (latence, trafic, erreurs, saturation), logs structurés JSON. |
| **Performance** | Load balancing via Nginx, cache mémoire/Redis pour endpoints coûteux, services stateless. |
| **CI/CD** | Pipeline GitHub Actions automatisé (lint → build → test → déploiement Docker). |
| **Audit & erreurs** | Journal d’audit immuable, réponses d’erreur JSON normalisées, idempotence sur les ordres et exécutions. |

---

## 9. Décisions d’architecture de la Phase 2

### ADR004 — API Gateway & Versioning

#### Contexte
Phase 2 introduit une architecture microservices et l’exposition d’une API REST publique. Nous devons centraliser le routage, uniformiser la sécurité (JWT, CORS) et stabiliser les URLs publiques avec un versionnage clair.

#### Décision
  1) Utiliser **Spring Cloud Gateway** comme point d’entrée unique :
     - Routage vers `auth-service`, `order-service`, `matching-service`, `wallet-service`.
     - **Réécriture de chemins** (ex. `StripPrefix`) pour exposer `/api/v1/...`.
     - **Vérification JWT** à la Gateway (filtre de sécurité).
     - **CORS** configuré à la Gateway.
  2) **Versionnage d’API** : `/api/v1/**` (nouvelle version ⇒ `/api/v2/**`).
  3) **Contrat d’erreurs JSON** : `{ timestamp, path, status, error, message }` pour toutes les erreurs.
  4) **Swagger/OpenAPI** : un Swagger **par service**, accessible directement (pas d’agrégation à la phase 2).
#### Conséquences
  + Sécurité et routing centralisés, simplifie les services.
  + Versionnage stable et rétrocompatibilité plus simple.
  – Légère latence ajoutée par la Gateway.
  – Un composant critique supplémentaire à opérer/monitorer.
#### Alternatives considérées
  - **Kong / Traefik / KrakenD** : plus riche en plugins mais learning curve/ops plus lourds.
  - **Sans Gateway** : couplage client↔services, plus de complexité côté front et sécurité.
#### Suivi / To-do
  - Filtres Gateway : auth JWT, CORS, réécriture des paths, normalisation d’erreurs.
  - Pages Swagger par service : liens depuis le README racine.

---

### ADR005 — Observabilité (Prometheus + Grafana + Actuator)

#### Contexte
La phase 2 exige des mesures objectives (4 Golden Signals) sous charge. Nous devons instrumenter les microservices pour suivre la latence, le trafic, les erreurs et la saturation sans introduire de traçage distribué.

#### Décision
1) Activer **Spring Boot Actuator** dans chaque service.
2) Exposer l’endpoint `/actuator/prometheus` pour la collecte par **Prometheus**.
3) Créer des tableaux de bord **Grafana** pour visualiser :
   - Latence P95/P99, débit (RPS), erreurs 4xx/5xx, saturation CPU/RAM.
4) Produire des **logs structurés en JSON** pour une meilleure lisibilité, sans corrélation interservices à cette phase.
5) Configurer des **alertes Prometheus simples** (ex. latence > 400 ms, erreurs > 5 %).

#### Conséquences
  + Permet une surveillance complète des performances et de la santé des services.
  + Mise en place rapide et compatible avec Spring Boot.
  – Pas de traçage distribué entre services.
  – Nécessite la maintenance d’un stack Prometheus/Grafana supplémentaire.

#### Alternatives considérées
  - **OpenTelemetry / Jaeger** : aurait permis un suivi distribué complet mais trop complexe pour cette phase.
  - **Sans observabilité dédiée** : pas de métriques uniformes, rendant impossible la comparaison avant/après optimisation.

#### Suivi / To-do
  - Maintenir à jour les tableaux Grafana (export JSON).
  - Ajouter des métriques personnalisées si nécessaire (ex. taille du carnet, volume d’ordres exécutés).

---

### ADR006 — Performance : Load Balancer (NGINX) & Caching (Spring Cache)

#### Contexte
Les cas UC05 (placement d’ordre) et UC07 (appariement) nécessitent des gains mesurables en latence et débit.
Un **load balancer** permet la répartition du trafic entre plusieurs instances, tandis que le **caching** réduit les appels répétés aux bases de données.

#### Décision
1) Utiliser **NGINX** comme reverse proxy et load balancer :
   - Stratégie `least_conn`, healthchecks et timeouts adaptés.
2) Implémenter le **caching** avec **Spring Cache**  (in-memory)** :
   - Cibler uniquement les endpoints `GET` non sensibles (ex. données de marché, portefeuilles).
   - TTL courts (1–5 s pour données marché, jusqu’à 60 s pour données stables).
3) Mesurer les gains sur **latence (P95)**, **débit (RPS)** et **charge DB** avant/après dans Grafana.

#### Conséquences
  + Amélioration de la réactivité et du débit global.
  + Mise en œuvre simple avec Spring Cache et Caffeine, sans dépendance externe.
  – Risque de données périmées si TTL trop long.
  – Consistance best-effort entre instances (cache local par service).

#### Alternatives considérées
  - **Redis** : cache distribué plus cohérent mais nécessite une infrastructure supplémentaire.
  - **Aucun cache** : simplicité, mais latence et charge DB nettement supérieures.

#### Suivi / To-do
  - Configurer NGINX et valider la distribution sous charge (1–4 instances).
  - Ajuster les TTL et valider les gains sur les tableaux Grafana.



## 10. Exigences qualité


Cette section présente les principales mesures effectuées pour évaluer la performance et la stabilité de BrokerX à la phase 2.

---

## Objectifs de qualité

| Attribut | Objectif cible |
|-----------|----------------|
| **Latence (P95)** | ≤ 250 ms pour les endpoints critiques |
| **Débit (RPS)** | ≥ 800 requêtes/s sous charge |
| **Disponibilité** | ≥ 95,5 % |
| **Erreurs** | < 5 % de requêtes échouées |
| **Observabilité** | Suivi continu des 4 Golden Signals (latence, trafic, erreurs, saturation) |

---

## Résultats observés (Prometheus/Grafana)

Je ne peux pas comparer avec la Phase 1, car Prometheus et Grafana n’étaient pas encore implémentés à ce moment-là. Les mesures ci-dessous correspondent uniquement à la Phase 2.

> La capture originale est absente. Voir [la configuration du tableau de bord actuel](../../infrastructure/grafana/signals.json).

Le tableau de bord agrège la latence P95 (s), le débit (RPS), le taux d’erreurs (non-2xx) et l’utilisation CPU par service et par route (Les quatre Golden Signals).
Sur la période observée, lors d’un trafic d’environ 250 ordres par seconde (POST /orders), la latence P95 mesurée pour /orders est d’environ 1,4 s. Ce résultat est très au-dessus de l’objectif de Phase 2 (≤ 250 ms) et n’est donc pas conforme aux attentes de performance.
Par ailleurs, l’utilisation CPU reste faible (< 20 %) sur les services observés, ce qui suggère que le goulet n’est probablement pas lié au CPU.

Enfin, aucune erreur (non-2xx) n’a été enregistrée pendant cette fenêtre d’observation. C’est assez étrange, et il est possible que la configuration de dashboard Grafana ait été incorrecte, ce qui expliquerait l’absence de courbe sur le panneau Error Rate.

| Indicateur | Observation | Attendu Phase 2 | Écart |
|-------------|--------------|-----------------|--------|
| **Latence P95 – POST /orders** | **~1,4 s** | **≤ 0,25 s** | **+1,15 s** |
| **Débit (POST /orders)** | **~250 ordres/s** | **Jusqu’à 800 ordres/s** | — |
| **Taux d’erreurs (non-2xx)** | **0 %** *(assez étrange, possiblement dû à une mauvaise configuration Grafana/PromQL)* | < 5 % | ✅ |
| **CPU usage (services)** | **< 20 %** | — | faible |

Conclusion : latence non conforme malgré un CPU bas et aucune erreur. Des optimisations sont requises (équilibrage, pool DB, timeouts, cache, payloads, n° de réplicas, etc.) avant de viser durablement l’objectif ≤ 250 ms à haut débit.

---

## Observabilité

- **Prometheus** a collecté les métriques de tous les services via `/actuator/prometheus`.
- **Grafana** a permis de visualiser les 4 Golden Signals et d’observer les gains après optimisation.
- Les tableaux de bord affichent clairement les information pour la latence, le débit, les erreurs, ainsi que l'utilisation CPU.


## 11. Risques et dettes techniques

### Principaux risques

| Risque | Impact | Mesure d’atténuation |
|---------|---------|----------------------|
| **Latence élevée (P95 ~1,4 s)** | Élevé | Optimiser le load balancing, le pool de connexions DB et les timeouts Gateway/NGINX. |
| **Mauvaise configuration Grafana/PromQL** | Moyen | Vérifier les requêtes, labels Prometheus et cibles de scrape pour corriger l’affichage du taux d’erreurs. |
| **Cache incohérent entre instances** | Moyen | Utiliser des TTL courts et invalider les caches lors des mises à jour critiques. |
| **Panne d’un service critique** | Élevé | Ajouter des réplicas et des healthchecks dans NGINX pour assurer la redondance. |
| **Faible observabilité des erreurs (0 % affiché)** | Moyen | Reconfigurer les dashboards et alertes Prometheus afin d’assurer la visibilité complète des erreurs. |

---

### Dettes techniques

| Domaine | Dette | Impact |
|----------|--------|--------|
| **Traçage distribué absent** | Diagnostic interservices limité | Moyen |
| **Tests de charge non intégrés au CI/CD** | Comparaisons manuelles entre exécutions | Faible |
| **Logs non centralisés** | Analyse plus difficile en cas d’incident | Moyen |
| **Cache local uniquement** | Cohérence non garantie entre réplicas | Faible |
| **Optimisation de performance incomplète** | Objectif de latence ≤ 250 ms non atteint | Élevé |

---

**Conclusion.**
Les risques les plus critiques concernent la **performance (latence élevée)** et l’**observabilité** (erreurs non visibles et traçage limité). Une attention particulière devra être portée à la **configuration de Grafana**, à l’**optimisation du routage et des bases de données**, ainsi qu’à l’**intégration des tests de charge** dans la CI/CD pour fiabiliser les mesures futures.


## 12. Glossaire
| Terme                    | Définition                                                                                                                                                          |
| ------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **UC01**                 | *Use Case 01* : Inscription & Vérification d’identité                                                                                                               |
| **UC02**                 | *Use Case 02* : Authentification & MFA                                                                                                                              |
| **UC03**                 | *Use Case 03* : Approvisionnement du portefeuille (dépôt virtuel)                                                                                                   |
| **UC05**                 | *Use Case 05* : Placement d’un ordre (marché/limite) avec contrôles pré-trade                                                                                                   |
| **UC07**                 | *Use Case 07* : Appariement interne & Exécution (matching)                                                                                                   |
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
