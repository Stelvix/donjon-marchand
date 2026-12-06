# Le Donjon du Marchand

Dragan tient une échoppe d'objets enchantés au fond d'un donjon. Ce projet, c'est l'application qui lui permet de gérer son catalogue et les commandes des aventuriers de passage.

On l'a construit à deux dans le cadre du module *Environnement de développement* (B3, EPSI) : une API **Spring Boot** d'un côté, un front **Vue** séparé de l'autre, qui discutent en JSON et sont protégés par Spring Security (session, CSRF, CORS).

## Ce qu'il faut avoir installé

- **Java 25** (on utilise la version LTS, Temurin de notre côté)
- **Node.js** 22.18+ ou 24.12+, avec npm
- **Docker**, seulement si vous voulez lancer l'API en conteneur

Pas besoin d'installer Maven : le projet embarque son wrapper (`mvnw`).

## Installer le projet

```bash
git clone https://github.com/Stelvix/donjon-marchand.git
cd donjon-marchand/front-donjon/Donjon-Marchand
npm install
```

## Lancer le projet

Il faut deux terminaux, un pour l'API et un pour le front.

**L'API** démarre sur le port `9003` :

```bash
cd back-donjon
./mvnw spring-boot:run
```

**Le front** démarre sur le port `5173` :

```bash
cd front-donjon/Donjon-Marchand
npm run dev
```

Ouvrez ensuite <http://localhost:5173>. Passez bien par `localhost` et pas par `127.0.0.1` : c'est la seule origine autorisée par le CORS de l'API.

## Se connecter

Deux comptes existent, déclarés en mémoire avec des mots de passe hachés en BCrypt :

| Utilisateur  | Rôle       | Ce qu'il peut faire                                       |
|--------------|------------|-----------------------------------------------------------|
| `dragan`     | MARCHAND   | tout : catalogue, création d'objets, commandes            |
| `aventurier` | AVENTURIER | se connecter, mais l'API lui répond 403 (démo des droits) |

Les mots de passe ne sont pas écrits dans le dépôt, pour rester cohérent avec le hachage BCrypt : ils sont donnés dans le mail de rendu.

## Bon à savoir

- **La base est en mémoire (H2)** : elle repart vide à chaque redémarrage de l'API. Connectez-vous en `dragan` et créez quelques objets pour remplir le catalogue.
- **La documentation de l'API** est disponible sur Swagger : <http://localhost:9003/swagger-ui.html>.

Les routes principales :

| Méthode | Route                          | Rôle                                        |
|---------|--------------------------------|---------------------------------------------|
| GET     | `/api/objets`                  | lister le catalogue                         |
| POST    | `/api/objets`                  | ajouter un objet                            |
| GET     | `/api/objets/{id}`             | consulter un objet                          |
| PUT     | `/api/objets/{id}`             | modifier un objet                           |
| DELETE  | `/api/objets/{id}`             | supprimer un objet                          |
| POST    | `/api/commandes`               | passer une commande (lignes objet/quantité) |
| GET     | `/api/commandes`               | lister les commandes                        |
| GET     | `/api/commandes/{id}`          | consulter une commande et ses lignes        |
| PATCH   | `/api/commandes/{id}/statut`   | faire avancer le statut d'une commande      |

Les pages du front :

| Page               | Rôle                                                 |
|--------------------|------------------------------------------------------|
| `/connexion`       | se connecter, redirige vers le catalogue si succès   |
| `/catalogue`       | afficher les objets, se déconnecter                  |
| `/creation-objet`  | ajouter un objet au catalogue (marchand uniquement)  |

Le front appelle l'API sur `http://localhost:9003` (voir `src/api/client.ts`). Il récupère d'abord un jeton CSRF, puis le renvoie à chaque requête qui modifie une donnée.

## Lancer l'API avec Docker

```bash
cd back-donjon
./mvnw package -DskipTests
docker build -t donjon-marchand .
docker run -p 9003:9003 donjon-marchand
```

Le jar doit être construit **avant** l'image, sinon le `COPY` du Dockerfile ne trouve rien.

## Commandes utiles

Dans `back-donjon` :

```bash
./mvnw test                                    # lancer les tests du back
./mvnw org.owasp:dependency-check-maven:check  # audit des dépendances (OWASP)
```

L'audit a besoin d'une clé d'API NVD personnelle dans la variable d'environnement `NVD_API_KEY` (voir `back-donjon/.env.example`). Le fichier `.env` n'est jamais versionné.

Dans `front-donjon/Donjon-Marchand` :

```bash
npm run dev       # lancer le front en développement
npm run build     # vérifier les types et construire la version finale
npm run lint      # vérifier le code (oxlint + ESLint)
npm run format    # formater le code avec Prettier
```

## Comment on a travaillé

- **Un ticket GitHub par tâche**, suivi sur notre tableau GitHub Projects.
- **Une branche par fonctionnalité** (`feat/...`, `fix/...`, `chore/...`), fusionnée rapidement dans `main`.
- **Des commits au format Conventional Commits** (`feat:`, `fix:`, `chore:`…), avec le numéro du ticket.
- **Pas de fusion sans pull request** : chacun passe par une PR avant d'intégrer son travail à `main`.
