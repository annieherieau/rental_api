# Chatop · Rental API

API REST de gestion d’annonces de location pour le projet Chatop d’OpenClassrooms. Elle permet de créer un compte, de se connecter, de consulter des profils et des annonces, de publier ou de modifier une annonce et d’envoyer un message à propos d’une annonce.

La création et la modification des annonces acceptent le JSON et le formulaire `multipart/form-data` envoyé par Angular. À la création en multipart, `picture` contient le fichier image. À la modification, seuls `name`, `surface`, `price` et `description` sont utilisés et l’image existante est conservée.

## Prérequis

- JDK 25, accessible via `JAVA_HOME` ou le `PATH`.
- MySQL en cours d’exécution. La configuration par défaut cible `localhost:3306`.
- Un compte MySQL autorisé à accéder au schéma `chatop_db`.
- `mysql` pour importer le schéma depuis le terminal. Les exemples HTTP utilisent `curl`.

Le projet utilise Spring Boot 4.2.0, Spring MVC, Spring Security, Spring Data JPA, Bean Validation et MySQL Connector/J. MapStruct 1.6.3 convertit les données entre les entités et les DTO. Lombok génère une partie du code des modèles et JJWT 0.13.0 gère les jetons. Le wrapper fournit Gradle 9.9.2.

## Installer et lancer l’API

### 1. Initialiser MySQL

Depuis la racine du dépôt, exécuter le script avec un compte habilité à créer le schéma, les tables et leurs contraintes. Le client MySQL demande le mot de passe.

```bash
mysql --host=localhost --port=3306 --user=admin_local --password < sql/schema.sql
```

Remplacer `admin_local` par le compte d’administration local. Sur une base déjà initialisée, conserver le schéma existant. Le script crée les tables `USERS`, `RENTALS` et `MESSAGES`.

**Données de démonstration facultatives.** Le script [sql/data.sql](sql/data.sql) efface les lignes de ces trois tables, réinitialise leurs compteurs puis insère des données de démonstration. L’exécuter uniquement sur une base de développement jetable. Pour tester une connexion, le plus simple est de créer un compte via l’API. Le script indique comment fournir un hachage compatible si les comptes de démonstration doivent pouvoir se connecter.

### 2. Créer le fichier `.env`

Créer un fichier `.env` à la racine, au format Java Properties utilisé par Spring. Remplacer les valeurs d’exemple par les paramètres locaux.

```properties
DB_USERNAME=chatop_app
DB_PASSWORD=remplacer_par_le_mot_de_passe_mysql
JWT_SECRET=remplacer_par_la_cle_base64
```

| Clé | Utilisation |
| --- | --- |
| `DB_USERNAME` | Compte MySQL de l’application, avec les droits de lecture et d’écriture nécessaires sur `chatop_db`. |
| `DB_PASSWORD` | Mot de passe du compte MySQL. |
| `JWT_SECRET` | Clé de signature HS256, encodée en Base64, d’au moins 32 octets avant encodage. |

Pour générer une clé locale avec OpenSSL, exécuter `openssl rand -base64 32` et copier la valeur dans `JWT_SECRET`. Le fichier `.env` est ignoré par Git. La durée de validité par défaut des jetons est de 15 minutes (`PT15M`). Pour une instance MySQL distante ou un port différent, surcharger `spring.datasource.url`, par exemple via `SPRING_DATASOURCE_URL`.

### 3. Démarrer Spring Boot

```bash
./gradlew bootRun
```

Sous Windows, utiliser `gradlew.bat bootRun`. L’API écoute par défaut sur `http://localhost:8080`, avec des routes sous `/api`. Un appel à `GET /api/rentals` sans jeton doit renvoyer `401 Unauthorized`.

## Consulter la documentation avec Swagger UI

Après le démarrage de l’application, ouvrir [Swagger UI](http://localhost:8080/swagger-ui.html). Springdoc génère la documentation de l’API au démarrage. Swagger UI et la [description OpenAPI au format JSON](http://localhost:8080/v3/api-docs) sont accessibles sans authentification.

Pour tester une route protégée, créer un compte de test avec `POST /api/auth/register` ou se connecter avec `POST /api/auth/login` si un compte de test existe déjà. Copier la valeur du champ `token` de la réponse dans **Authorize**, sans le préfixe `Bearer`. Exécuter ensuite une route protégée, par exemple `GET /api/rentals`.

## Tester l’API avec Postman

Importer la [collection Postman](postman/P3_rental_api.postman_collection.json) avec **Import**. Dans l’onglet **Variables** de la collection, vérifier que `base_url` pointe vers `http://localhost:8080` pour une exécution locale. Avant d’envoyer une requête, renseigner les variables qu’elle utilise et que les scripts de la collection ne renseignent pas automatiquement.

 Pour tester une route protégée, créer un compte de test avec `POST /api/auth/register` si nécessaire, puis exécuter `POST /api/auth/login` avec les identifiants de ce compte. Le script de connexion enregistre le jeton dans la variable `rental_jwt`, utilisée par les requêtes protégées.

## Authentification et routes

L’inscription et la connexion renvoient un objet JSON avec un champ `token`. Envoyer ce jeton dans l’en-tête `Authorization: Bearer <token>` pour les routes protégées. Les mots de passe sont hachés avec BCrypt. L’API fonctionne sans session HTTP.

| Méthode et route | Accès | Corps JSON | Réponse en cas de succès |
| --- | --- | --- | --- |
| `POST /api/auth/register` | Public | `name`, `email`, `password` | `201`, jeton et en-tête `Location` vers `/api/auth/me` |
| `POST /api/auth/login` | Public | `email`, `password` | `200`, jeton |
| `GET /api/auth/me` | Bearer | — | `200`, profil de l’utilisateur authentifié |
| `GET /api/user/{id}` | Bearer | — | `200`, profil demandé |
| `GET /api/rentals` | Bearer | — | `200`, objet contenant le tableau `rentals` |
| `GET /api/rentals/{id}` | Bearer | — | `200`, détail de l’annonce |
| `POST /api/rentals` | Bearer | `name`, `surface`, `price`, `description`, `picture` facultatif | `201`, message de confirmation et en-tête `Location` |
| `PUT /api/rentals/{id}` | Propriétaire de l’annonce | `name`, `surface`, `price`, `description` | `200`, message de confirmation |
| `POST /api/messages` | Bearer | `message`, `rental_id` | `201`, message de confirmation et en-tête `Location` |

### Champs et validation

- À l’inscription et à la connexion, les champs attendus sont des chaînes non vides de 255 caractères maximum.
- Pour une annonce, `name` et `description` sont obligatoires et limités respectivement à 255 et 2 000 caractères. `surface` et `price` sont des nombres strictement positifs, avec au plus huit chiffres avant la virgule et deux après.
- `picture` est une chaîne facultative de 255 caractères maximum destinée à contenir l’URL d’une image. La mise à jour d’une annonce porte sur les quatre champs obligatoires de l’annonce.
- Pour un message, `message` est obligatoire et limité à 2 000 caractères. `rental_id` est l’identifiant entier strictement positif d’une annonce existante.
- Le serveur détermine le propriétaire de l’annonce et l’auteur du message à partir du jeton. Pour les profils et les annonces, `created_at` et `updated_at` sont sérialisés au format `yyyy/MM/dd` en UTC. Les annonces exposent aussi le champ `owner_id`.

### Exemples avec `curl`

Créer un compte de test local.

```bash
curl -i http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  --data '{"name":"Camille","email":"camille@example.com","password":"mot-de-passe-de-test"}'
```

Copier le champ `token` de la réponse dans une variable du terminal, puis créer une annonce.

```bash
TOKEN='coller_le_jeton_ici'

curl -i http://localhost:8080/api/rentals \
  -H "Authorization: Bearer ${TOKEN}" \
  -H 'Content-Type: application/json' \
  --data '{"name":"Studio lumineux","surface":28.5,"price":90.00,"description":"Studio proche du centre."}'
```

L’en-tête `Location` de la réponse donne l’URI de l’annonce créée. Pour envoyer un message, remplacer `1` par l’identifiant obtenu.

```bash
curl -i http://localhost:8080/api/messages \
  -H "Authorization: Bearer ${TOKEN}" \
  -H 'Content-Type: application/json' \
  --data '{"rental_id":1,"message":"Bonjour, le logement est-il disponible ce week-end ?"}'
```

### Erreurs fréquentes

| Statut | Cas géré |
| --- | --- |
| `400 Bad Request` | Corps illisible, données invalides, fichier `picture` absent à la création en multipart ou propriétaire introuvable. |
| `401 Unauthorized` | Identifiants de connexion incorrects, jeton absent ou invalide sur une route protégée. |
| `403 Forbidden` | Mise à jour refusée lorsque l’utilisateur n’est pas propriétaire. |
| `404 Not Found` | Profil ou annonce introuvable. |
| `409 Conflict` | Adresse e-mail déjà utilisée lors de l’inscription. |
| `413 Content Too Large` | La taille d’un fichier ou de la requête multipart dépasse la limite configurée. |
| `500 Internal Server Error` | Erreur d’accès à la base interceptée par le gestionnaire commun. |

Les gestionnaires d’exceptions de l’application renvoient un objet JSON de la forme `{"message":"…"}`. Un `401` émis directement par Spring Security sur une route protégée comporte l’en-tête `WWW-Authenticate: Bearer`.

## Structure du projet

| Emplacement | Rôle |
| --- | --- |
| `src/main/java/com/annie/p3/rental_api/controller/` | Routes REST et traduction des exceptions en réponses HTTP. |
| `src/main/java/com/annie/p3/rental_api/service/` | Règles métier, authentification, gestion des jetons et opérations sur les données. |
| `src/main/java/com/annie/p3/rental_api/config/` | Chaîne Spring Security et filtre d’authentification JWT. |
| `src/main/java/com/annie/p3/rental_api/dto/` et `mapper/` | Contrats d’entrée et de sortie, validation et conversions. |
| `src/main/java/com/annie/p3/rental_api/entity/` et `repository/` | Modèle JPA et accès à MySQL. |
| `src/main/resources/application.properties` | Configuration de l’application, de MySQL et des jetons. |
| `sql/` | Schéma et données de démonstration. |
| `src/test/` | Test de démarrage du contexte Spring. |

## Tests, compilation et Javadoc

Depuis la racine du dépôt, avec MySQL accessible et `.env` renseigné.

```bash
./gradlew test       # Lance les tests JUnit
./gradlew build      # Compile, exécute les tests et construit les artefacts
./gradlew javadoc    # Génère la documentation Java
```

Le test `contextLoads` vérifie le chargement du contexte Spring. L’artefact exécutable est produit dans `build/libs/` et la Javadoc s’ouvre depuis `build/docs/javadoc/index.html`.

## Dépannage local

- **Échec de connexion à MySQL** · Vérifier que le serveur écoute sur le bon port, que `chatop_db` a été initialisé et que le compte renseigné dans `.env` a accès à ce schéma.
- **Échec au démarrage lié à `.env` ou au JWT** · Lancer Gradle depuis la racine du dépôt et vérifier la présence des trois clés. La valeur de `JWT_SECRET` doit être du Base64 valide et décoder au moins 32 octets.
- **`401` sur une route protégée** · Vérifier l’en-tête `Authorization`. Si le jeton a expiré ou que la clé de signature a changé, récupérer un nouveau jeton via `POST /api/auth/login`.
- **`415` lors de la création ou de la modification d’une annonce** · Pour du JSON, utiliser `Content-Type: application/json`. Pour un `FormData` Angular, laisser le navigateur définir le `Content-Type` et son séparateur multipart.
