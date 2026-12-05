# Atelier 6 : application Spring orientée service et sécurisée

Gestion des **profils (rôles)** et de leurs **droits (permissions)**, avec :

- un **backend** Spring Boot 3 : JPA/MySQL, Spring Security, JWT, **Jersey** (JAX-RS) et **GraphQL** ;
- un **frontend** React (Vite).

| Élément | Choix |
|---|---|
| Authentification | Formulaire de connexion, puis jeton **JWT** (HS256, valable 24 h) |
| Autorisation | Spring Security : rôles (`ROLE_ADMIN`…) et droits (`USERS_READ`…) |
| Mots de passe | Cryptés avec **BCrypt** |
| Web services | Contrôleurs **Jersey** sous `/api/*` |
| Gestion des utilisateurs | **GraphQL** sur `/graphql` |
| Sessions / CORS | API *stateless*, sans session HTTP ; CORS autorisé pour `http://localhost:5173` |

---

## Étape 1 : diagramme de classes

```mermaid
classDiagram
    direction LR
    class User {
        -Long id
        -String username
        -String email
        -String password  (BCrypt)
        -String firstName
        -String lastName
        -boolean enabled
        -LocalDateTime createdAt
    }
    class Role {
        -Long id
        -String name
        -String description
    }
    class Permission {
        -Long id
        -String name
        -String description
    }
    User "*" --> "*" Role : user_roles
    Role "*" --> "*" Permission : role_permissions
```

Un **utilisateur** possède un ou plusieurs **profils** (rôles). Chaque profil regroupe des **droits** (permissions).
Les autorités Spring Security d'un utilisateur sont `ROLE_<profil>`, plus le nom de chacun de ses droits.

Architecture en couches :

```mermaid
flowchart LR
    R[React] -- "REST + JWT" --> J[Jersey Resources /api]
    R -- "GraphQL + JWT" --> G[GraphQL Controller /graphql]
    J --> S[Services]
    G --> S
    S --> Repo[Repositories JPA]
    Repo --> DB[(MySQL)]
    F[JwtAuthenticationFilter + SecurityConfig] -.protège.-> J
    F -.protège.-> G
```

## Correspondance avec les étapes de l'atelier

| Étape | Emplacement |
|---|---|
| 1. Diagramme de classes | ce fichier |
| 2. Entités JPA | `backend/src/main/java/ma/fstt/atelier6/entities` (`User`, `Role`, `Permission`) |
| 3. Repositories | `.../repositories` |
| 4. Services (interfaces + implémentations, `@Autowired`) | `.../services`, `.../services/impl` |
| 5. Spring Security (classe annotée) | `.../config/SecurityConfig.java`, `.../security/*` (JWT, filtre, `UserDetailsService`) |
| 6. Contrôleurs Jersey | `.../web/rest` (`AuthResource`, `RoleResource`, `PermissionResource`, `StatsResource`), `.../config/JerseyConfig.java` |
| 7. Gestion des utilisateurs avec GraphQL | `src/main/resources/graphql/schema.graphqls`, `.../web/graphql/UserGraphQLController.java` |
| 8. Frontend React | `frontend/` |
| NB : sessions / CORS | `SessionCreationPolicy.STATELESS` et `corsConfigurationSource()` dans `SecurityConfig` |

## Profils et droits créés au démarrage

| Compte | Mot de passe | Profil | Droits |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | tous |
| `manager` | `manager123` | MANAGER | USERS_READ, USERS_WRITE, ROLES_READ, PERMISSIONS_READ, PROFILE_READ |
| `user` | `user123` | USER | PROFILE_READ |

Un compte créé avec le formulaire d'inscription reçoit le profil `USER`.

## API

### Web services Jersey (`/api`)

| Méthode | URL | Accès |
|---|---|---|
| POST | `/api/auth/login` | public : renvoie `{ token, user }` |
| POST | `/api/auth/register` | public |
| GET | `/api/auth/me` | authentifié |
| GET | `/api/roles`, `/api/roles/{id}` | `ROLES_READ` |
| POST / PUT / DELETE | `/api/roles`, `/api/roles/{id}`, `/api/roles/{id}/permissions` | `ROLES_WRITE` |
| GET | `/api/permissions`, `/api/permissions/{id}` | `PERMISSIONS_READ` |
| POST / PUT / DELETE | `/api/permissions`, `/api/permissions/{id}` | `PERMISSIONS_WRITE` |
| GET | `/api/stats` | rôle ADMIN ou MANAGER |

Chaque requête protégée doit envoyer l'en-tête `Authorization: Bearer <token>`.

### GraphQL (`POST /graphql`)

```graphql
query  { users(search: "adm") { id username email enabled roles { name } permissions } }
query  { me { username permissions } }
mutation { createUser(input: { username: "ali", email: "ali@x.ma", password: "secret1", roleIds: [3] }) { id } }
mutation { updateUser(id: 4, input: { enabled: false }) { id enabled } }
mutation { assignRoles(userId: 4, roleIds: [2, 3]) { roles { name } } }
mutation { deleteUser(id: 4) }
mutation { changePassword(oldPassword: "user123", newPassword: "nouveau1") }
```

Les droits requis sont `USERS_READ`, `USERS_WRITE` et `USERS_DELETE`. Ils sont vérifiés par `@PreAuthorize`.
GraphiQL est disponible sur `http://localhost:8080/graphiql`. Ajoutez l'en-tête `Authorization` dans l'onglet *Headers*.

## Lancement

Prérequis : JDK 21, Node 18 ou plus récent et MySQL. Maven n'est pas nécessaire, le wrapper `mvnw` est fourni.

### Backend

```bash
cd backend
# MySQL (la base atelier6_db est créée automatiquement, utilisateur root sans mot de passe par défaut)
./mvnw spring-boot:run
# Identifiants différents :
DB_USERNAME=root DB_PASSWORD=secret ./mvnw spring-boot:run

# Sans MySQL : base H2 en mémoire
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Sous Windows, utilisez `mvnw.cmd` à la place de `./mvnw`.

Variables d'environnement facultatives : `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (clé Base64 d'au moins 256 bits), `CORS_ORIGINS`.

Tests d'intégration (connexion, 401/403, Jersey, GraphQL, CORS) :

```bash
./mvnw test
```

### Frontend

```bash
cd frontend
npm install
npm run dev      # http://localhost:5173
```

L'URL du backend se configure avec `VITE_API_URL`. Voir `.env.example`. Valeur par défaut : `http://localhost:8080`.
