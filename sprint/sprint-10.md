# Implementation Sprint 10
> Complete par le sprint 10 bis : `session.setRole(...)` remplace `setAttribute("role", ...)`, et `@Auth` seul n'accepte plus que `USER`.
## Framework
#### Pourquoi ?
On veut que les routes des controllers ayant l'annotation `@Auth` soient bloquees et interceptees directement par le servlet `MainController`.
#### MAJ
- Ajout de l'annotation `@Auth` : la route demande un utilisateur connecte avec un des roles donnes
- `@Auth` dispose de roles standard en `String[]`, par defaut `ADMIN` et `USER`
- Ajout de `AuthException` : 401 (personne n'est connecte) ou 403 (role insuffisant)
- `RouteMapping` / `MethodMapping` : enregistrent `isAuthRequired` et les roles de chaque route
- `MainController.checkAuth()` : verifie l'acces **avant** d'executer le controller, aussi en mode debug
- `AppInitializer` : lit `auth_role_attribute` (optionnel dans le web.xml, `role` par defaut)
#### Flux
```
requete -> MainController -> route trouvee -> checkAuth()
    pas de @Auth                   -> controller
    pas de role dans la session    -> 401
    role absent de @Auth(roles)    -> 403
    role accepte                   -> controller
```
## Developpeur
#### Login
> **A retenir :** le framework ne sait pas qui est connecte. C'est le login qui doit mettre le role dans la session.

```java
session.setAttribute("role", "ADMIN");
```
Pour utiliser un autre nom que `role` :
```xml
<context-param>
  <param-name>auth_role_attribute</param-name>
  <param-value>profil</param-value>
</context-param>
```
#### Controller
```java
@Auth(roles = "ADMIN")          // sur la classe : toutes les routes
@Controller
public class AdminController {
    @MapUrl(path = "/admin", method = HTTPMethode.GET)
    public String adminPage() {
        return "test/admin";
    }

    @Auth                       // sur la methode : remplace celle de la classe (ADMIN ou USER)
    @MapUrl(path = "/membre", method = HTTPMethode.GET)
    public String memberPage() {
        return "test/membre";
    }
}
```
#### Tester
Dans `SessionController`, le nom `admin` donne le role `ADMIN`, les autres `USER` (exemple sans mot de passe).

| Connecte | `/admin` | `/membre` |
|---|---|---|
| personne | 401 | 401 |
| `Doe` (USER) | 403 | 200 |
| `admin` (ADMIN) | 200 | 200 |

#### Attention
- Le role doit etre ecrit exactement pareil : `admin` n'est pas `ADMIN`.
- Un seul role par utilisateur.
- `@Auth` seul n'accepte que `ADMIN` et `USER` : un role `MANAGER` donne 403.
