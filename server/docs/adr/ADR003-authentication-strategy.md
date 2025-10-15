# ADR 003 – Stratégie d’authentification (BCrypt + JWT + MFA optionnelle)

## Statut
Acceptée

## Contexte
Pour la phase 1 de **BrokerX**, les UC Must (UC01 – Inscription & Vérification d’identité, UC02 – Authentification & MFA, UC03 – Dépôt) exigent :
- une **authentification sécurisée**,
- une **gestion de session** compatible avec un monolithe Spring Boot,
- une **traçabilité** (audit) et des **mesures anti-abus** (verrouillage temporaire, rate limiting).

Contraintes/choix existants :
- Pile : **Java + Spring Boot + Thymeleaf + PostgreSQL**.
- Architecture **hexagonale** : ports applicatifs + adapters (web, persistance, sécurité).
- Code présent : `BCryptPasswordHasher`, `JwtTokenProvider`, `JwtAuthenticationFilter`, `AccountUserDetailsService`, `SecurityConfig`, `JwtProperties` (adapteurs out/security).

## Décision
Adopter une **authentification par identifiant/mot de passe haché avec BCrypt**, des **jetons JWT** pour l’accès, et une **MFA optionnelle** (TOTP) activable par l’utilisateur.

### Détails opérationnels
1. **Stockage des identifiants**
    - Mot de passe haché avec **BCrypt** (cost 10–12 au départ, ajustable).
    - Unicité email, statut compte (`Pending` → `Active`).
    - Politique de mots de passe minimale (longueur/complexité) côté domaine.

2. **Émission & vérification des jetons**
    - **Access Token** : **JWT signé** (algorithme symétrique), durée courte (≈ **15 minutes**).
    - **Refresh Token** : opaque **ou** JWT longue durée (≈ **7–30 jours**), **stocké en HttpOnly+Secure** (cookie) ou en base, avec **rotation** et invalidation à chaque ré-émission.
    - En-tête `Authorization: Bearer <access-token>` traité par `JwtAuthenticationFilter`.
    - Clés/secrets fournis via variables d’environnement (`.env`/`application.yaml`) et **jamais** commités.

3. **Contrôles de sécurité**
    - **Verrouillage temporaire** après N échecs + backoff.
    - **Rate limiting** au niveau des endpoints d’auth (ex. IP + compte).
    - Journalisation d’audit : succès/échecs, IP, user-agent, date/heure.
    - **CSRF** :
        - si tokens strictement en **Authorization header** → endpoints REST stateless (CSRF moins pertinent) ;
        - si **cookies** utilisés (refresh) → activer protection CSRF côté formulaires, `SameSite=Lax/Strict`, `Secure`, `HttpOnly`.

4. **Intégration hexagonale**
    - Port **`TokenProvider`** côté application.
    - Adapters de sécurité (`JwtTokenProvider`, `JwtAuthenticationFilter`) dans `adapters/out/security` ; **aucune logique métier** dans les filtres.
    - Use cases UC02 orchestrent : validation credentials → (option MFA) → issue tokens.

5. **Expiration & révocation**
    - Accès court (15 min), refresh rotatif (7–30 j).
    - **Liste de révocation / versionnement** (champ `tokenVersion` sur l’utilisateur) pour invalider refresh en cas de compromis/changement mot de passe.
    - **Logout** : suppression/invalidation du refresh (en base/cookie), côté client purge du bearer.

## Conséquences
- ✅ **Sécurité standard et éprouvée** (BCrypt + JWT), bonne compatibilité Spring.
- ✅ **UX** fluide (access court + refresh silencieux), **MFA** activable sans sur-ingénierie.
- ✅ **Aligné hexagonal** : le domaine reste indépendant des frameworks via `TokenProvider`.
- ✅ **Évolutif** : la même stratégie peut passer en gateway/API plus tard (microservices).

- ⚠️ **Gestion des refresh** (rotation, stockage, révocation) ajoute de la complexité.
- ⚠️ **JWT stateless** : la révocation fine nécessite versionnement ou blacklist gérée côté serveur.
- ⚠️ **MFA** demande du cycle de vie de secrets TOTP (enrôlement, récupération).

## Alternatives considérées
- **Sessions serveur (Spring Session)** : plus simple pour la révocation, mais moins compatible avec un futur découplage/API publique.
- **OAuth2/OIDC (Keycloak/Auth0)** : très robuste et future-proof, mais surdimensionné pour la phase 1 (coût d’intégration, opérations).
- **Argon2id** pour le hachage : plus moderne que BCrypt, mais **BCrypt** reste largement supporté par Spring et suffisant pour la phase 1.

## Impacts sur l’implémentation (phase 1)
- **Controllers Thymeleaf** : login/register → délèguent aux use cases (aucune logique sécurité).
- **SecurityConfig** : filtre `JwtAuthenticationFilter` avant la chaîne d’autorisation ; règles par endpoint (public `/login`, `/register`, protégé `/deposit`, etc.).
- **Propriétés** (`JwtProperties`) : secret, issuer, TTL access/refresh, audience, clock skew.
- **Tests** :
    - Unitaires : `JwtTokenProvider`, `BCryptPasswordHasher`.
    - Intégration : flux UC02 (succès/échec, MFA on/off), verrouillage, rotation refresh.
- **Ops/DevSec** :
    - Secrets en variables d’environnement ; **clé JWT** forte (>256 bits).
    - Logs d’accès structurés (IP, subject, succès/échec, corrélation).

## Critères d’acceptation
- UC02 couvert : login → (MFA si activée) → **JWT access** émis, **refresh** opérationnel.
- Verrouillage après N échecs, logs d’audit visibles.
- Rotation du refresh vérifiée en test d’intégration.
- Secrets non commités, configuration via env/`application.yaml`.

---
