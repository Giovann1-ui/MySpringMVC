# Implementation Sprint 10 bis
## Framework
#### Pourquoi ?
Precedemment, on a vu que `@Auth` bloque la methode sur laquelle elle est mise. On veut aussi gerer des roles plus complexes : `ADMIN`, `RH`, ...
#### MAJ
- `Session` : ajout de `setRole(role)` (`USER` si le role est vide) et `getRole()` (`null` si personne n'est connecte)
- `@Auth` : `ADMIN` n'est plus un role par defaut, il ne reste que `USER`
- Gestion d'erreur : il n'y a plus de page vide avec un code 200

| Cas | Avant | Maintenant |
|---|---|---|
| URL inconnue | 200 vide | 404 |
| Mauvaise methode HTTP (POST sur une route GET) | 200 vide | 405 |
| JSP qui plante | 200 vide | 500, vraie cause dans les logs |
| `AuthException` ou `BadRequestException` lancee par un controller | 500 | 401/403 ou 400 |

La trace complete n'est ecrite dans les logs que pour une erreur 500. En mode debug, une URL inconnue affiche toujours la liste des controllers.
## Developpeur
#### Login
`setRole` prend un seul role. Le developpeur n'a plus besoin de connaitre le nom de l'attribut (`auth_role_attribute`).
```java
session.setRole("RH");
```
#### Controller
Il suffit d'avoir **un** des roles :
```java
@Auth(roles = {"ADMIN", "RH"})
@MapUrl(path = "/rh", method = HTTPMethode.GET)
public String rhPage() {
    return "test/rh";
}
```
Pour une verification plus fine, le controller peut refuser lui-meme : `throw AuthException.forbidden();`
#### Tester
Dans `SessionController`, le nom donne le role (exemple sans mot de passe) : `admin` -> `ADMIN`, `rh` -> `RH`, les autres -> `USER`.

| Connecte | `/admin` | `/rh` | `/membre` |
|---|---|---|---|
| personne | 401 | 401 | 401 |
| `Doe` (USER) | 403 | 403 | 200 |
| `rh` (RH) | 403 | 200 | 200 |
| `admin` (ADMIN) | 200 | 200 | 200 |

#### Attention
- `@Auth` seul n'accepte que `USER` : meme un `ADMIN` recoit un 403. Lister tous les roles acceptes.
- Le `USER` par defaut s'applique seulement quand on appelle `setRole`. Un visiteur non connecte n'a aucun role (401).
