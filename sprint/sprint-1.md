# Implementation de Sprint 1
## Framework
#### Pourquoi ?
Le framework ne connait pas les classes du developpeur. Pour savoir lesquelles sont des controllers, on cree une **annotation** que le developpeur met sur ses classes, puis le framework cherche toutes les classes qui la portent.

But du sprint : afficher la liste des classes annotees `@Controller`.
#### MAJ
- Ajout de `annotation.Controller` : marque une classe comme controller
  - `@Target(TYPE)` : elle se met sur une classe
  - `@Retention(RUNTIME)` : elle reste visible a l'execution. Sans cela, le framework ne la verrait pas
- Ajout de `utils.ClassPathScanner` : parcourt le dossier d'un package et de ses sous-packages, et charge chaque fichier `.class`
- `controller.Url` : la methode `init()` lit le web.xml, scanne les packages et garde les controllers. `processRequest` affiche leur liste

#### Flux
```
Url.init()                                     une seule fois, a la premiere requete
  package_list "controller,model" -> split(",") -> ["controller", "model"]
  pour chaque package : ClassPathScanner.getClasses(package)
      WEB-INF/classes/controller/TestController.class -> controller.TestController
  garde les classes ou isAnnotationPresent(Controller.class) est vrai

Url.processRequest()                           a chaque requete
  affiche l'URL et la liste des controllers
```

## Developpeur
#### Web.xml
```xml
    <context-param>
        <param-name>package_list</param-name>
        <param-value>controller,model</param-value>
    </context-param>
    <context-param>
        <param-name>list_separator</param-name>
        <param-value>,</param-value>
    </context-param>
```
| Parametre | Role |
|---|---|
| `package_list` | Les packages a scanner, sous-packages compris. `/` = tout scanner |
| `list_separator` | Le caractere qui separe les packages (optionnel depuis le sprint 2) |

#### Controller
```java
@Controller
public class TestController {
}
```
#### Tester
`curl 'http://localhost:8080/myspringmvc/test'` affiche, avec `package_list` = `/` :
```
The called url : http://localhost:8080/myspringmvc/test
Liste des controllers :
 - controller.TestController
 - model.Personne
```
`model.Personne` apparait car elle porte aussi `@Controller`, pour verifier que plusieurs packages sont scannes. L'ordre peut changer.
#### Attention
- Une classe sans `@Controller`, ou hors de `package_list`, est ignoree sans message
- Un package qui n'existe pas donne seulement une ligne d'erreur dans les logs
- Seuls les `.class` de `WEB-INF/classes` sont scannes, pas ceux qui sont dans un `.jar`
