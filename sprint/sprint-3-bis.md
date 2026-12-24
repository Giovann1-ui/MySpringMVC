# Implementation de Sprint 3 bis

## Framework
#### Pourquoi ?
Jusqu'au sprint 3, la methode qui correspond a la requete etait seulement affichee. On veut maintenant l'executer dans le controller.
#### MAJ
- `MethodMapping` obtient une nouvelle methode `executeMethod()` : elle cree une instance du controller, appelle la methode par reflexion et retourne le resultat (`Object`)
- `Url` appelle `executeMethod()` et affiche le resultat apres la ligne `[EXECUTE]`
- `Url` : nouvelle methode `handleError()`. Si la methode echoue, la reponse a le code 500 et la vraie cause est ecrite dans les logs de Tomcat

## Developper
- La valeur retournee par la methode est affichee dans la reponse (une methode `void` affiche `null`)
- La methode doit etre `public` et sans parametre
- Le controller doit etre `public` et avoir un constructeur `public` sans parametre
```java
@Controller
public class TestController {

    @MapUrl(path = "/home", method = HTTPMethode.GET)
    public String homeMethod() {
        return "home method executed.";
    }
}
```
