# Implementation de Sprint 7
## Framework
#### Pourquoi ?
On veut que les methodes du controller puissent recevoir des parametres, remplis avec les donnees de la requete HTTP (GET ou POST).
Exemple :
```bash
curl 'http://localhost:8080/myspringmvc/home?id_test=1'
```
- `/home` est la route de la requete (`/myspringmvc` est le nom de l'application)
- `?id_test=1` est la partie ou transitent les donnees en GET (en POST, elles sont dans le corps de la requete)

Avec une servlet classique, on doit lire chaque parametre a la main et le convertir, car il arrive toujours en `String` :
```java
int id = Integer.parseInt(request.getParameter("id_test"));
```
Or, avant ce sprint, le controller du developpeur n'avait pas acces au `HttpServletRequest`. Le framework remplit donc directement les parametres de la methode, grace a l'annotation `@RequestParam`.
#### MAJ
- Ajout de l'annotation `@RequestParam`, qui se place sur un parametre de la methode
- Ajout de `utils.ClassParamScanner` : pour chaque parametre de la methode, il cherche la valeur dans la requete, la convertit dans le bon type et prepare le tableau d'arguments
- `MethodMapping.executeMethod()` recoit la requete et la reponse, et appelle la methode avec ces arguments
- Ajout de `exception.BadRequestException` : si la valeur envoyee ne peut pas etre convertie (`?id=abc` pour un `int`), `MainController` renvoie un code 400 au lieu de 500
- La conversion en JSON est deplacee dans une classe a part, `utils.JsonConvertor`
- Le mode debug affiche aussi les parametres de la requete

#### Codes d'erreur
| Cas | Code |
|---|---|
| Valeur impossible a convertir (faute du client) | 400 |
| Type de parametre non supporte (faute du developpeur) | 500 |
| Exception dans la methode du controller | 500 |

## Developpeur
#### Controller
```java
    @ResponseBody
    @MapUrl(path = "/api/data", method = HTTPMethode.GET)
    public Car getDataREST(@RequestParam int id) {
        return id == 1 ? new Car("Audi", "2525TCE") : null;
    }
```
- Sans valeur, `@RequestParam` cherche le nom du parametre Java (`id`). On peut donner un autre nom : `@RequestParam("id_car") int id`
- L'annotation est facultative : un parametre sans `@RequestParam` est aussi cherche par son nom
- `HttpServletRequest`, `HttpServletResponse` et `HttpSession` peuvent etre demandes directement en parametre (pour la session, preferer la classe `Session` du sprint 9)
#### Types acceptes
- `String`, nombres (`int`, `long`, `double`, `float`, `short`, `byte`, leurs classes et `BigDecimal`), `boolean`, `char`
- `LocalDate` et `Date` (`2026-12-25`), `LocalDateTime` (`2026-12-25T10:30`)
- Les tableaux de ces types : `?ids=1&ids=2` ou `?ids=1,2`
#### Parametre absent
| Type | Valeur recue |
|---|---|
| Type primitif (`int`, `boolean`...) | `0`, `false`... |
| Objet (`Integer`, `String`...) | `null` |
| Tableau | Tableau vide |
