<div align="center">

# 📝 Blog Platform — Version Entreprise



> Application de blog moderne développée avec **Spring Boot** dans une architecture modulaire monolithique, sécurisée avec **Keycloak**, et conçue selon les bonnes pratiques entreprise.

</div>


  <img width="900" height="976" alt="image" src="https://github.com/user-attachments/assets/c0dc4e50-d1c8-4a21-836d-4a3fa63269db" />
  <img width="900" height="976" alt="image" src="https://github.com/user-attachments/assets/e522b3c8-3bda-405c-a7b5-78e3f51f0c17" />

<img width="900" height="976" alt="image" src="https://github.com/user-attachments/assets/9448da4c-faab-4dda-8dc1-899ad7ebe89b" />
  <img width="900" height="976" alt="image" src="https://github.com/user-attachments/assets/447992d4-fb5a-4e73-af25-49071e3a94bf" />
<img width="900" height="976" alt="image" src="https://github.com/user-attachments/assets/d1e3aa9b-d4fd-4dbc-9246-bf3d04ab0fa6" />



---

## 📌 Fonctionnalités

| Fonctionnalité | Description |
|---|---|
|  **Articles** | Création, modification et suppression |
|  **Commentaires** | Gestion complète par l'auteur |
|  **Likes** | Système de likes avec contrainte d'unicité |
|  **Profil** | Gestion du profil utilisateur |
|  **Recherche** | Recherche dynamique avec filtres (QueryDSL) |
|  **Dashboard** | API orientée UX avec statistiques par article |

---

## 🧰 Stack Technique

<div >

| Catégorie | Technologie |
|---|---|
| Langage | Java 21 |
| Framework | Spring Boot 4 |
| Persistance | Spring Data JPA · PostgreSQL |
| Sécurité | Spring Security · OAuth2 · Keycloak |
| Mapping | MapStruct |
| Requêtes dynamiques | QueryDSL |
| Migrations BDD | Liquibase |
| Utilitaires | Lombok · Problem Details (RFC 7807) |

</div>

---

## 🏗 Architecture

Architecture **monolithe modulaire** avec séparation claire des responsabilités :

```
blog-platform/
│
├── common/
│   ├── config/
│   ├── exception/
│   └── security/
│
├── user/
├── article/
├── comment/
└── like/
```

**Principes appliqués :**
- Séparation par module métier
- DTO layer → Mapper layer → Service layer → Repository layer
- Aucun accès direct `Entity → Controller`
- Entités JPA propres et auditables

---

## 🔐 Sécurité

Authentification gérée par **Keycloak** via **JWT**.

```
Client → JWT Token → Spring Security (OAuth2 Resource Server) → Keycloak Validation
```

- ✅ OAuth2 Resource Server
- ✅ Validation JWT automatique
- ✅ Extraction automatique de l'utilisateur connecté
- ✅ Synchronisation automatique Keycloak → base locale
- ✅ Gestion des rôles avec `@PreAuthorize`
- ✅ Permissions métier (seul l'auteur peut modifier/supprimer son contenu)

---

## 👤 Gestion des Utilisateurs

- Synchronisation automatique à la **première connexion**
- Identifiant technique : `keycloakId` (sub du token JWT)
- **Aucun mot de passe** stocké localement (délégué à Keycloak)

**Profil modifiable :**

| Champ | Description |
|---|---|
| `firstName` | Prénom |
| `lastName` | Nom |
| `bio` | Biographie |
| `avatarUrl` | URL de l'avatar |

---

## 📝 Gestion des Articles

```
POST   /api/articles         → Créer un article
GET    /api/articles         → Lister (paginé)
GET    /api/articles/{slug}  → Détail par slug
PUT    /api/articles/{id}    → Modifier (owner only)
DELETE /api/articles/{id}    → Supprimer (owner only)
GET    /api/articles/me      → Mes articles
```

---

## 💬 Gestion des Commentaires

```
POST   /api/articles/{id}/comments  → Ajouter un commentaire
PUT    /api/comments/{id}           → Modifier (owner only)
DELETE /api/comments/{id}           → Supprimer (owner only)
```

---

## ❤️ Système de Likes

> Implémenté avec une **entité métier dédiée** (pas de `@ManyToMany`).

```
POST   /api/articles/{id}/like  → Liker un article
DELETE /api/articles/{id}/like  → Unliker un article
```

- 🔒 Un seul like par utilisateur et par article (contrainte unique)
- 📊 Nombre de likes exposé dans l'API
- 👁️ `likedByCurrentUser` dans les réponses

---

## 📊 API Orientée UX

Les réponses sont enrichies pour optimiser l'expérience frontend :

**Liste des articles :**
```json
{
  "likeCount": 42,
  "commentCount": 8,
  "likedByCurrentUser": true
}
```

**Dashboard auteur :**
```json
{
  "contentPreview": "...",
  "likeCount": 42,
  "commentCount": 8
}
```

---

## 🔎 Recherche Avancée

Recherche dynamique avec **QueryDSL** :

| Filtre | Description |
|---|---|
| `keyword` | Mot-clé dans le titre / contenu |
| `author` | Filtrer par auteur |
| `dateFrom` / `dateTo` | Intervalle de dates |

Avec support de la **pagination**.

---

## ⚙️ Pagination Standardisée

Toutes les listes sont paginées via un objet `PageResponse<T>` :

```json
{
  "content": [...],
  "page": 0,
  "size": 10,
  "totalElements": 100,
  "totalPages": 10,
  "last": false
}
```

---

## 🧠 Bonnes Pratiques

| Domaine | Pratique |
|---|---|
| Architecture | Monolithe modulaire, séparation des responsabilités |
| Mapping | MapStruct — aucun mapping manuel dans les controllers |
| Transactions | `@Transactional(readOnly = true)` pour les lectures |
| Exceptions | `@RestControllerAdvice` · `ResourceNotFoundException` · `BusinessException` |
| Format d'erreur | `ProblemDetail` (RFC 7807) |
| Base de données | Entités auditables (`createdAt`, `updatedAt`) |
| Sécurité | Aucune donnée sensible dans les DTOs |




---

## 📡 Endpoints — Récapitulatif

<details>
<summary><b>📄 Articles</b></summary>

```
GET     /api/articles
POST    /api/articles
GET     /api/articles/{slug}
PUT     /api/articles/{id}
DELETE  /api/articles/{id}
GET     /api/articles/me
```
</details>

<details>
<summary><b>❤️ Likes</b></summary>

```
POST   /api/articles/{id}/like
DELETE /api/articles/{id}/like
```
</details>

<details>
<summary><b>💬 Commentaires</b></summary>

```
POST   /api/articles/{slug}/comments
PUT    /api/articles/{slug}/comments/{id}
DELETE /api/articles/{slug}/comments/{id}
```
</details>

<details>
<summary><b>👤 Profil</b></summary>

```
GET /api/users/me
PUT /api/users/me
```
</details>

---

<div align="center">

Made with ❤️ using **Spring Boot** · **Keycloak** · **PostgreSQL**

</div>
