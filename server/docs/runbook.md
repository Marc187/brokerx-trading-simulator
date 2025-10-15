# BrokerX – Phase 1 Runbook (Lancement & Opérations)

> **Stack** : Java 17 • Spring Boot • Thymeleaf • PostgreSQL • Architecture hexagonale
> **Exemple racine du dépôt** : `Dockerfile`, `docker-compose.yml`, `pom.xml`, `.env`, `src/main/resources/application.yaml`

---

## 0) Récupérer le code (Fork & Clone)

1) **Forker le dépôt d’origine** : [marc187-organization/log430-brokerx](https://github.com/marc187-organization/log430-brokerx)
2) **Cloner VOTRE fork**:

```bash
# Cloner votre fork
* git clone https://github.com/<votre-compte>/log430-brokerx.git
* cd log430-brokerx

git checkout main
git pull --rebase upstream main
```

## 1) Prérequis

* **Docker** & **Docker Compose** (dernière version stable)
* **Java 21 JDK** (pour les exécutions locales sans Docker)
* **Maven 3.9+** (pour la compilation en local)

> **Ports** (par défaut) : App `:8080`, Postgres `:5432`
> Assurez-vous qu’ils sont libres ou ajustez-les dans `.env` / `docker-compose.yml`.

---

## 2) Configuration

Créer un fichier **`.env`** à la racine du dépôt (ne jamais committer les secrets) :

```bash
# ---- Application ----
SPRING_PROFILES_ACTIVE=local
APP_PORT=8080

# ---- JWT ----
JWT_SECRET=REDACTED
JWT_EXPIRATION_MINUTES=60

# ---- Base de données ----
POSTGRES_DB=brokerx
POSTGRES_USER=brokerx
POSTGRES_PASSWORD=brokerx
POSTGRES_PORT=5432
```

Les migrations Flyway se trouvent sous `src/main/resources/db/migration/` (par ex. `V1__init.sql`) et s’exécutent automatiquement au démarrage.

---

## 3) Démarrage en une commande (Recommandé)

### A. Construire & exécuter avec Docker Compose

```bash
# depuis la racine du dépôt
docker compose --env-file .env up --build -d
```

* **Services** : `app` (Spring Boot), `db` (Postgres)
* **Migrations** : Flyway s’exécute au lancement de l’app, créant schéma/tables.

Vérifier l’état et les logs :

```bash
docker compose ps
docker compose logs -f app
```

Ouvrir l’application : [http://localhost:8080](http://localhost:8080)

Arrêter & supprimer les conteneurs :

```bash
docker compose down
# supprimer aussi les volumes (⚠️ efface les données de la BD)
docker compose down -v
```

### B. Reconstruire après des changements de code

```bash
docker compose build app && docker compose up -d app
# ou forcer une reconstruction complète
docker compose up -d --build
```
