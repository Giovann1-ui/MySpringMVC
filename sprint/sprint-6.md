# Implementation de Sprint 6
## Framework
#### Pourquoi ?
Comme dans chaque framework, on veut recuperer des informations via des API. On doit donc convertir les objets en `JSON` pour faciliter la communication REST.
#### MAJ
- Ajout de l'annotation `@RequestBody`, a mettre sur une methode qui a deja `@MapUrl`, pour sortir les donnees en JSON
- Ajout de Jackson (`jackson-databind`) dans le `pom.xml` pour la conversion en JSON, et de `jackson-datatype-jsr310` pour les dates (`LocalDate` donne `"2026-12-25"`)
- `AppInitializer` cree l'`ObjectWriter` de Jackson une seule fois au demarrage et le range dans le `ServletContext`. `MainController.init()` le recupere
- `RouteMapping` note dans `MethodMapping.isJson` si la methode porte `@RequestBody`
- `MainController` choisit la reponse selon ce que retourne la methode :

| Retour de la methode | Reponse |
|---|---|
| `ModelView` | La page, avec ses donnees |
| `String` | La page qui porte ce nom, sans donnees |
| Autre objet, avec `@RequestBody` | L'objet en JSON |
| Autre objet, sans `@RequestBody` | Du texte |

- Le mode debug affiche `REST method: YES` ou `NO`, mais pas le JSON
#### Reste a faire
- Une methode `@RequestBody` est executee deux fois a chaque requete : `MainController` rappelle `executeMethod()` au lieu d'utiliser le resultat deja obtenu
- Le JSON n'est pas envoye en UTF-8 : les accents sont illisibles, et un caractere comme `€` ou `œ` donne une erreur 500
- Une methode `@RequestBody` qui retourne un `String` cherche une page (erreur 404) au lieu de sortir du JSON

## Developpeur
- Nouvelle annotation `@RequestBody`, utilisable sur une methode. Les attributs de l'objet retourne doivent avoir un getter `public`, sinon ils n'apparaissent pas dans le JSON
- Une methode qui retourne un `String` affiche directement la page de ce nom, sans passer par `ModelView`. Le `String` n'est donc plus affiche en texte
#### RequestBody
```java
@Controller
public class DataController {
    @RequestBody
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
