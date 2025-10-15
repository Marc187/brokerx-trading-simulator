# Priorisation des Cas d’Utilisation (Phase 1)

## Méthode MoSCoW
La priorisation **MoSCoW** (Must, Should, Could, Won’t) permet de classer les fonctionnalités selon leur criticité pour le **MVP** (*Minimum Viable Product*).

- **Must-Have** : Fonctionnalités essentielles, sans lesquelles le système n’a aucune valeur.
- **Should-Have** : Fonctionnalités importantes, mais pas critiques pour la première version.
- **Could-Have** : Fonctionnalités intéressantes, mais optionnelles pour plus tard.
- **Won’t-Have (this time)** : Fonctionnalités non retenues pour cette phase, à planifier pour le futur.

---

## Qu’est-ce qu’un MVP ?
Un **MVP (Minimum Viable Product)** est la **version minimale mais fonctionnelle** du produit.  
Il doit :
1. Fournir une valeur directe à l’utilisateur.
2. Être utilisable de bout en bout avec les fonctionnalités essentielles.
3. Servir de base technique pour les évolutions futures.

---

## Justification du choix UC01 à UC03

### **UC01 — Inscription & Vérification d’identité (Must)**
- Porte d’entrée indispensable : sans création de compte validé, aucun utilisateur ne peut accéder à la plateforme.
- Assure la **conformité réglementaire (KYC/AML)**.
- Établit la relation de confiance initiale.

### **UC02 — Authentification & MFA (Must)**
- Conditionne l’accès sécurisé au système.
- Protège les comptes contre les accès non autorisés.
- Prépare l’extension vers le MFA obligatoire ou optionnel.

### **UC03 — Approvisionnement du portefeuille (Must)**
- Permet aux utilisateurs de disposer de fonds pour simuler des transactions.
- Rend la plateforme crédible et exploitable même sans la partie « ordres » encore implémentée.

---

## Autres cas d’utilisation et priorisation

| Cas d’utilisation | Priorisation    | Justification |
|-------------------|-----------------|---------------|
| UC01 — Inscription & Vérification d’identité | **Must**        | Première étape essentielle, établit la conformité KYC/AML et initie la relation de confiance |
| UC02 — Authentification & MFA | **Must**        | Permet à l’utilisateur d’accéder à la plateforme de façon sécurisée et protégée |
| UC03 — Approvisionnement du portefeuille | **Must**        | Assure la disponibilité des fonds et rend possible toute interaction future |
| UC04 — Abonnement aux données de marché | **Could**       | Améliore la prise de décision, mais non vital pour démontrer le système |
| UC05 — Placement d’un ordre (marché/limite) | **Should**      | Fonctionnalité centrale du courtage, mais trop complexe pour un MVP |
| UC06 — Modification/Annulation d’un ordre | **Could**       | Ajoute de la flexibilité utilisateur mais dépend directement de UC05 |
| UC07 — Appariement interne & Exécution | **Could**       | Logique critique mais lourde, mieux adaptée à une phase ultérieure |
| UC08 — Confirmation d’exécution & Notifications | **Could/Won’t** | Améliore l’expérience et la transparence, mais non nécessaire au démarrage |


## Résumé
- **MVP (Phase 1)** : UC01 + UC02 + UC03
- **Phase suivante (Should/Could)** : UC04 à UC08
- Cette sélection répond à la consigne de livrer **au moins 3 UC Must** implémentés de bout en bout dès la Phase 1.
