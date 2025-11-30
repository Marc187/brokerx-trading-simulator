# Priorisation MoSCoW

## Méthode MoSCoW
La priorisation **MoSCoW** (Must, Should, Could, Won’t) permet de classer les fonctionnalités selon leur criticité pour le **MVP** (*Minimum Viable Product*).

- **Must** : Fonctionnalités essentielles, sans lesquelles le système n’a aucune valeur.
- **Should** : Fonctionnalités importantes, mais pas critiques.
- **Could** : Fonctionnalités intéressantes, mais optionnelles pour plus tard.
- **Won’t** : Fonctionnalités non retenues, à planifier pour le futur.

---

## Priorisation des cas d'utilisation

| Cas d’utilisation | Priorisation    | Justification |
|-------------------|-----------------|---------------|
| UC01 — Inscription & Vérification d’identité | **Must**        | Nécessaire pour créer un compte conforme (KYC/AML) et permettre à l’utilisateur d’exister dans le système. |
| UC02 — Authentification & MFA | **Must**        | L’utilisateur doit pouvoir se connecter de façon sécurisée avant toute action. |
| UC03 — Approvisionnement du portefeuille | **Must**        | Sans fonds dans le portefeuille, aucun ordre ne peut être placé ou simulé. |
| UC04 — Abonnement aux données de marché | **Could**       | Améliore l’expérience, mais la plateforme peut fonctionner sans données en temps réel. |
| UC05 — Placement d’un ordre (marché/limite) | **Must**      | Fonction centrale du courtage. Sans placement d’ordre, aucune étape future (matching, exécution, portefeuilles) n’a de sens. |
| UC06 — Modification/Annulation d’un ordre | **Should**       | Important pour donner flexibilité aux utilisateurs, mais le MVP peut s’en sortir sans gestion des modifications et annulations |
| UC07 — Appariement interne & Exécution | **Must**       | Essentiel pour démontrer la logique de courtage : les ordres doivent être exécutés pour avoir un système cohérent. |
| UC08 — Confirmation d’exécution & Notifications | **Could** | Utile pour une bonne expérience utilisateur, mais pas essentiel pour que la plateforme fonctionne |