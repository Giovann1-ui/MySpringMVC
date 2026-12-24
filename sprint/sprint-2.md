# Implementation de Sprint 2
## Framework

### Pourquoi ?
on veut que les methodes des classes annotees `@Controller` puissent etre mappees a une URL
### MAJ
- Refactorisation de la classe fille de HttpServlet (`Url`) en ajoutant `AppInitializer` : il recupere les context params du web.xml et scanne les controllers au demarrage (remplace `Url.init()`).
- Ajout de l'annotation `MapUrl` qui se place sur les methodes, avec un attribut `path` (string, `/` par defaut) qui definit la route de la methode.
- Ajout de `core.mapping` : `RouteMapping` lit les methodes `@MapUrl` et associe chaque route (`UrlInfo`) a sa methode (`MethodMapping`).
- Ajout de `UrlUtils`, classe de support qui normalise les URL (`home/` -> `/home`).
- `Url` affiche la methode qui correspond a l'URL demandee. Elle n'est pas encore executee.

## Developper

ce qui change chez le developpeur
- `list_separator` est optionnel avec une valeur par defaut `,`
- `AppInitializer` doit etre declare en tant que listener dans le web.xml

#### web.xml
```xml
    <context-param>
        <param-name>package_list</param-name>
        <param-value>controller,model</param-value>
    </context-param>
    <!-- optionnel -->
    <context-param>
        <param-name>list_separator</param-name>
        <param-value>,</param-value>
    </context-param>

    <!-- Runs at startup and does the scan -->
    <listener>
        <listener-class>mg.myspringmvc.core.AppInitializer</listener-class>
    </listener>
```

#### Controller & MapUrl
```java
@Controller
public class HomeController {

    @MapUrl(path = "/")
    public String home() {
        return "Home page";
    }
}
```