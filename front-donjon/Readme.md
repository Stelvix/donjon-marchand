# Front du Donjon du Marchand

Le front de l'application, fait en **Vue 3** avec **TypeScript** et **Vite**. Il consomme l'API Spring Boot du dossier `back-donjon`.

## Prérequis

- **Node.js** 22.18+ ou 24.12+, avec npm
- l'API lancée sur le port `9003` (voir le README à la racine du projet)

## Installer et lancer

```bash
npm install
npm run dev
```

Le front démarre sur <http://localhost:5173>. Passez bien par `localhost` et pas par `127.0.0.1` : c'est la seule origine autorisée par le CORS de l'API.

## Les pages

| Page               | Rôle                                                 |
|--------------------|------------------------------------------------------|
| `/connexion`       | se connecter, redirige vers le catalogue si succès   |
| `/catalogue`       | afficher les objets, se déconnecter                  |
| `/creation-objet`  | ajouter un objet au catalogue (marchand uniquement)  |

Si on n'est pas connecté, le catalogue renvoie vers la page de connexion.

## Comment le front parle à l'API

Tous les appels passent par `src/api/client.ts` :

- **la session** : chaque requête envoie le cookie de session (`credentials: 'include'`), le front ne stocke aucun jeton ;
- **le CSRF** : avant de se connecter ou de créer un objet, le front demande un jeton à `/api/public/csrf`. Il le renvoie ensuite dans l'en-tête `X-XSRF-TOKEN` à chaque requête qui modifie une donnée.

L'adresse de l'API est définie dans ce même fichier (`http://localhost:9003`).

## Organisation du code

```
src/
├── api/client.ts      appels à l'API (session + CSRF)
├── components/        les pages : connexion, catalogue, création d'objet
├── composable/        composants réutilisables : bouton, carte d'objet
├── router/index.ts    les routes des pages
└── types/objet.ts     le type Objet renvoyé par l'API
```

Le CSS est écrit dans chaque composant (`<style scoped>`), en **BEM** : les styles d'une page ne débordent pas sur une autre.

## Commandes utiles

```bash
npm run dev       # lancer le front en développement
npm run build     # vérifier les types et construire la version finale
npm run lint      # vérifier le code (oxlint + ESLint)
npm run format    # formater le code avec Prettier
```
