# Note de contribution – Donjon Marchand

Équipe : **Théo** et **Steeven**

On a travaillé avec des tickets GitHub sous forme d'US, chacunes différentes par tâches, une branche par fonctionnalité et une pr avant merge vers la branche main.
Les commit suivent la convention (feat, fix, test etc).

---

## Taches de Théo

| Tâche | Ticket | PR |
|---|---|---|
| Retirer le `.env` et les fichiers d'IDE du suivi Git | – | #13 |
| API Objet : créer et lister des objets (`/api/objets`) | #1 | #15 |
| Sécurité pour le front : CORS, connexion JSON, CSRF | #8 | #18 |
| Front : page de connexion et catalogue branchés sur l'API | #11, #12 | #19 |
| Front : message de chargement, bouton de déconnexion | #12 | #24 |
| API Objet : CRUD (GET par id, PUT, DELETE) | #1 | #28 |
| Gestionnaire d'erreurs global et validation des objets | #6 | #28 |
| Tests unitaires Mockito sur `ObjetService` | #7 | #33 |

## Taches de Steeven

| Tâche | Ticket | PR |
|---|---|---|
| Entité Commande, DTO, repository et service | #2 | #16 |
| API Commande : création, consultation, statut | #4 | #10, #25 |
| Validation des objets | #6 | #25 |
| Nettoyage du code Commande et Objet | #4, #6 | #26 |
| Front : création d'objet | #5, #14 | #27 |
| Connexion de Dragan, rôle MARCHAND, BCrypt | #29 | #30 |
| Seul le marchand peut créer un objet | #29 | #31 |
| Retrait de MariaDB et du panier | #5 | #32 |
| Tests unitaires Mockito sur `CommandeService` | #7 | #34 |



## Les décisions techniques qu'on a prises

**Back**
- Code rangé en 3 couches : Controller → Service → Repository 
- Base H2 : pas besion d'installer une bdd pour lancer le projet.
- Prix figé : c'est le serveur qui met le prix de l'objet dans la ligne de commande, le client ne peut pas le changer.
- Une seule classe pour toutes les erreurs (GestionnaireErreurs) : même format JSON pour gérer les erreurs 400 si données invalides, 404 si introuvable, 409 si on supprime un objet déjà commandé.


**Sécurité**
- Connexion par le cookie de session
- Protection CSRF : un jeton envoyé par le back et renvoyé par le front à chaque modification.
- CORS : seul le front peut appeler l'API
- Mots de passe hachés en bcrypt, seul le marchand peut créer un objet.

**Front**
- Si on n'est pas connecté, retour à la page de connexion.
- CSS en BEM
