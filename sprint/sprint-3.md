# Implementation de Sprint 3
## Framework

### Pourquoi ?
Grace au sprint 2, on peut associer une route URL a une methode. On veut maintenant que les methodes soient aussi choisies selon la requete HTTP standard : GET ou POST.
### MAJ
- Ajout de l'enum `annotation.enums.HTTPMethode` qui contient les valeurs GET et POST
- `MapUrl` : nouvel attribut `method` (GET par defaut)
- `UrlInfo` et `MethodMapping` : nouvel attribut `httpMethode`, rempli par `RouteMapping`
- `UrlInfo` : `equals` et `hashCode` comparent la route et la methode HTTP, donc un GET et un POST peuvent partager la meme route
- `Url` n'affiche que la methode dont la route ET la methode HTTP correspondent a la requete

## Developper
- `MapUrl` a maintenant un nouvel argument `method` de type `HTTPMethode`
#### MapUrl
```java
@MapUrl(path = "/", method = HTTPMethode.GET)
public String home() {
    return "Home page";
}
```
