# Implementation de Sprint 3
## Framework

### Pourquoi ?
Au sprint 2, une route est seulement une URL. Or la meme URL peut servir a deux choses : `GET /login` affiche le formulaire, `POST /login` l'envoie. On veut donc choisir la methode du controller selon **l'URL et la methode HTTP**.
### MAJ
- Ajout de l'enum `annotation.enums.HTTPMethode` qui contient les valeurs GET et POST
- `MapUrl` : nouvel attribut `method` (GET par defaut)
- `UrlInfo` et `MethodMapping` : nouvel attribut `httpMethode`, rempli par `RouteMapping`
- `UrlInfo` : `equals` et `hashCode` comparent la route et la methode HTTP, donc un GET et un POST peuvent partager la meme route
- `Url` n'affiche que la methode dont la route ET la methode HTTP correspondent a la requete

### Pourquoi `equals` et `hashCode` ?
`UrlInfo` est la cle de la Map des routes. C'est avec ces deux methodes que la Map decide si deux cles sont identiques :

| Cle 1 | Cle 2 | Resultat |
|---|---|---|
| `GET /login` | `POST /login` | Cles differentes : les deux routes existent |
| `GET /login` | `GET /login` | Meme cle : la deuxieme remplace la premiere, sans message |

## Developper
- `MapUrl` a maintenant un nouvel argument `method` de type `HTTPMethode`
#### MapUrl
```java
@MapUrl(path = "/login")                             // GET par defaut
public void form() { }

@MapUrl(path = "/login", method = HTTPMethode.POST)  // meme URL, autre methode
public void login() { }
```
#### Tester
Avec le `TestController` de ce sprint (`GET /home` et `POST /home/v2`) :

| Requete | Methode affichee |
|---|---|
| `curl .../home` | `homeMethod` |
| `curl -X POST .../home` | aucune |
| `curl -X POST .../home/v2` | `homeMethodVersion2` |

La methode n'est pas encore executee : c'est le but du sprint 3 bis.
#### Attention
- Seuls GET et POST sont geres. PUT, DELETE... donnent une erreur 405
