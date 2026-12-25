# Implementation de Sprint 6
## Framework
#### Pourquoi ?
Comme dans chaque framework, on veut recuperer des informations via des API. On doit donc convertir les objets en `JSON` pour faciliter la communication REST.
#### MAJ
- Ajout de l'annotation `@ResponseBody`, a mettre sur une methode qui a deja `@MapUrl`, pour sortir les donnees en JSON
- Ajout de Jackson (`jackson-databind`) dans le `pom.xml` pour la conversion en JSON, et de `jackson-datatype-jsr310` pour les dates (`LocalDate` donne `"2026-12-25"`)
- `AppInitializer` cree l'`ObjectWriter` de Jackson une seule fois au demarrage et le range dans le `ServletContext`. `MainController.init()` le recupere
- `RouteMapping` note dans `MethodMapping.isJson` si la methode porte `@ResponseBody`
- `MainController` choisit la reponse selon ce que retourne la methode :

| Retour de la methode | Reponse |
|---|---|
| N'importe quelle valeur, avec `@ResponseBody` | La valeur en JSON |
| `ModelView` | La page, avec ses donnees |
| `String` | La page qui porte ce nom, sans donnees |
| Autre objet | Du texte |

- Le mode debug affiche `REST method: YES` ou `NO`, mais pas le JSON
#### Correction
- Une methode `@ResponseBody` etait executee deux fois a chaque requete. `MainController` utilise maintenant le resultat deja obtenu
- Le JSON est envoye en UTF-8 : les accents et les caracteres comme `€` ou `œ` s'affichent correctement
- `@ResponseBody` est verifie en premier : une methode qui retourne un `String` avec cette annotation sort du JSON, au lieu de chercher une page
- L'annotation s'appelait `@RequestBody`. Elle est renommee `@ResponseBody`, comme dans Spring : elle concerne la reponse, pas la requete

## Developpeur
- Nouvelle annotation `@ResponseBody`, utilisable sur une methode. Les attributs de l'objet retourne doivent avoir un getter `public`, sinon ils n'apparaissent pas dans le JSON
- Une methode qui retourne un `String` affiche directement la page de ce nom, sans passer par `ModelView`. Le `String` n'est donc plus affiche en texte (avec `@ResponseBody`, il sort en JSON)
#### ResponseBody
```java
@Controller
public class DataController {
    @ResponseBody
    @MapUrl(path = "/api/data", method = HTTPMethode.GET)
    public Car getDataREST() {
        return new Car("Audi", "2525TCE");
    }
}
```
```json
{
  "model" : "Audi",
  "matricule" : "2525TCE"
}
```
#### String
```java
    @MapUrl(path = "/accueil", method = HTTPMethode.GET)
    public String accueil() {
        return "index"; // affiche /WEB-INF/pages/index.jsp
    }
```
