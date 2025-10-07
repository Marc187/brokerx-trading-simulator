# ADR 002 – Choix de la persistance (PostgreSQL + JPA)

## Statut
Acceptée

## Contexte
La plateforme BrokerX doit gérer des données critiques et sensibles :
- Comptes utilisateurs (UC01, UC02) avec informations personnelles et statut réglementaire (KYC/AML).
- Portefeuilles et dépôts virtuels (UC03), avec des exigences fortes en matière de **cohérence transactionnelle**, de **traçabilité** (journal immuable), et de **sécurité**.

Les exigences non-fonctionnelles incluent :
- Fiabilité et robustesse des transactions (ACID).
- Intégrité des données (unicité, contraintes, idempotence).
- Persistance reproductible (migrations versionnées).
- Compatibilité avec un déploiement conteneurisé (Docker Compose).

Dans ce contexte, le choix du système de gestion de base de données (SGBD) et de la couche d’accès aux données est structurant.

## Décision
- Le SGBD retenu est **PostgreSQL** (relationnel, open source, robuste, compatible avec Docker).
- La couche d’accès aux données sera implémentée avec **Spring Data JPA (Hibernate)**.
- Les migrations de schéma seront gérées avec **Flyway**.

Raisons principales :
- PostgreSQL garantit des **transactions ACID**, indispensables pour les opérations critiques de courtage (dépôts, ordres, règlements).
- Spring Data JPA réduit le code boilerplate, tout en s’intégrant naturellement dans l’architecture hexagonale via des **adapters de persistance**.
- Flyway permet de versionner et d’automatiser les migrations de base de données, assurant la traçabilité et la reproductibilité des déploiements.

## Conséquences
- ✅ **Robustesse transactionnelle** : chaque dépôt ou mise à jour de portefeuille est garanti consistant.
- ✅ **Compatibilité conteneurisation** : PostgreSQL est supporté nativement dans Docker et bien adapté aux pipelines CI/CD.
- ✅ **Intégration fluide avec Spring Boot** : JPA + Spring Data permet un développement rapide et testable, tout en respectant l’isolation domaine ↔ infrastructure.
- ✅ **Évolutivité future** : le schéma relationnel peut être migré progressivement vers des services distribués (microservices avec leur propre DB).

- ⚠️ **Courbe d’apprentissage** : Hibernate/JPA impose une discipline stricte (gestion des entités, lazy loading, transactions).
- ⚠️ **Coût en performance** : certaines optimisations (batching, requêtes natives) devront être envisagées dans les phases ultérieures lorsque le débit augmentera.

## Alternatives considérées
- **Base NoSQL (MongoDB, Cassandra, etc.)** : adaptée aux systèmes massivement distribués, mais moins pertinente pour des transactions financières nécessitant ACID strict.
- **MySQL/MariaDB** : plus simple à gérer mais moins riche que PostgreSQL (types JSONB, index avancés, robustesse des transactions).
- **DAO JDBC pur** : plus flexible et performant mais trop verbeux et coûteux en maintenance comparé à JPA.


