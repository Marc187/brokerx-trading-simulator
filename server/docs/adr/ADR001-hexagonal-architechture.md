# ADR 001 – Choix d’architecture pour BrokerX

## Statut
Acceptée

## Contexte
Le projet **BrokerX** vise à développer une plateforme de courtage en ligne destinée aux investisseurs particuliers.  
Dès la **phase 1**, le système doit permettre la gestion des comptes (UC01 – Inscription & Vérification d’identité, UC02 – Authentification & MFA), ainsi que l’approvisionnement des portefeuilles (UC03 – Dépôt virtuel).

Le système doit répondre à plusieurs exigences clés :
- **Sécurité** : authentification forte, gestion de sessions sécurisées.
- **Maintenabilité & évolutivité** : préparation à une transition progressive vers des microservices et une architecture orientée événements.
- **Respect des principes DDD** : séparation claire entre domaine métier, logique applicative et couches techniques.
- **Conformité réglementaire & traçabilité** : audit, idempotence, gestion des rejets.

Une architecture modulaire, faiblement couplée et facilement testable est donc requise.

## Décision
L’architecture choisie est une **architecture hexagonale (Ports & Adapters)** déployée dans un **monolithe évolutif**.

- Le **cœur du domaine** contient les entités et règles métier (ex. comptes, statuts, etc).
- Les **ports** définissent les interfaces métier (use cases, services applicatifs) ainsi que les contrats avec l’extérieur (persistance, notifications, paiements simulés).
- Les **adapters** implémentent ces ports pour les frameworks (Spring Boot, JPA/Postgres, Thymeleaf, sécurité JWT, service de paiement simulé).
- Le tout est encapsulé dans un seul artefact monolithique, mais structuré de façon à permettre une **future migration vers des microservices** en réutilisant les mêmes ports/domaine.

## Conséquences
- ✅ **Séparation claire** des responsabilités : aucune logique métier dans les contrôleurs ni dans la persistance.
- ✅ **Testabilité accrue** : les services métier peuvent être testés indépendamment des frameworks grâce aux ports.
- ✅ **Évolutivité** : passage ultérieur vers microservices ou événementiel facilité, car le domaine et les contrats restent indépendants des détails techniques.
- ⚠️ **Complexité initiale légèrement accrue** par rapport à un simple MVC monolithique, mais justifiée par la nécessité d’une base robuste et évolutive.
- ⚠️ **Discipline stricte** requise pour maintenir la séparation domain ↔ infra (risque d’intrusion de logique technique dans le métier).

## Alternatives considérées
- **Architecture monolithique MVC classique** : plus simple à mettre en place, mais entraîne un fort couplage aux frameworks (Spring MVC, JPA), limitant la testabilité et compliquant l’évolution future vers une architecture distribuée.
- **Architecture microservices dès la phase 1** : prématurée. Introduit une complexité opérationnelle inutile (réseau, orchestration, monitoring) pour un prototype initial.
- **Architecture orientée événements** : pertinente pour la scalabilité et la résilience, mais disproportionnée à ce stade du projet.

