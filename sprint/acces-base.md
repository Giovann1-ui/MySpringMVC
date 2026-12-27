# Accès à la base (PostgreSQL / MySQL)

Exemple côté développeur : **le framework n'est pas modifié**, tout est dans `SpringMVC/`.

## Idée

Le controller est le serveur, le repository est le cuisinier : le controller prend la commande, le repository fait le SQL.

```
Navigateur -> PersonneController -> PersonneRepository -> Database -> base
                    |
                    +-> ModelView -> personnes.jsp
```

| Fichier | Rôle |
|---|---|
| `sql/personne.sql` | crée la table et 2 personnes (même script pour les deux bases) |
| `resources/database.properties` | driver, URL, utilisateur, mot de passe (ignoré par git) |
| `resources/database.properties.example` | modèle à copier, sans vrai mot de passe |
| `utils/Database.java` | ouvre une connexion |
| `repository/PersonneRepository.java` | `findAll()`, `findById()`, `save()` |
| `controller/PersonneController.java` | les routes |
| `pages/test/personnes.jsp` | formulaire et liste |

## Mise en route

1. Créer la base : `CREATE DATABASE myspringmvc;`
2. Créer la table :
   - PostgreSQL : `psql -h localhost -U postgres -d myspringmvc -f sql/personne.sql`
   - MySQL : `mysql -u root -p myspringmvc < sql/personne.sql`
3. Mettre ses identifiants dans `database.properties`.
4. `mvn clean package cargo:redeploy` dans `SpringMVC/`.

**Changer de base** : commenter un bloc de `database.properties`, décommenter l'autre, redéployer. Le code Java ne change pas.

## Routes

| URL | Méthode | Résultat |
|---|---|---|
| `/personnes` | GET | la liste |
| `/personnes` | POST | ajoute `personne.nom` et `personne.prenom`, puis affiche la liste |
| `/api/personnes?id=1` | GET | la personne en JSON, `null` si elle n'existe pas |

## À retenir

- **Jamais de `Connection` en attribut** : controller et repository sont partagés par tous les visiteurs (sprint 11).
- **try-with-resources** ferme la connexion même en cas d'erreur. Sans lui, la base finit par refuser les connexions.
- **Toujours des `?`** pour les valeurs du client, sinon injection SQL.
- **`Class.forName(driver)` est obligatoire dans Tomcat**, sinon « No suitable driver ».
- `<c:out>` affiche le texte tel quel : un nom contenant du HTML n'est pas exécuté par le navigateur.
- Base arrêtée ou mal configurée : 500 sur ces routes, cause dans `catalina.out`. Les autres pages marchent.

## Limites

- F5 après un ajout renvoie le formulaire, donc ajoute la personne une deuxième fois.
- Une connexion est ouverte à chaque appel : suffisant ici, un vrai site utiliserait un pool de connexions.
