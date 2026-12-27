# Implementation de Sprint 3 bis

## Framework
#### Pourquoi ?
Jusqu'au sprint 3, la methode qui correspond a la requete etait seulement affichee. On veut maintenant l'executer dans le controller.
#### MAJ
- `MethodMapping` obtient une nouvelle methode `executeMethod()` : elle cree une instance du controller, appelle la methode par reflexion et retourne le resultat (`Object`)
- `Url` appelle `executeMethod()` et affiche le resultat apres la ligne `[EXECUTE]`
- `Url` : nouvelle methode `handleError()`. Si la methode echoue, la reponse a le code 500 et la vraie cause est ecrite dans les logs de Tomcat

#### Flux
```
MethodMapping.executeMethod()
  controllerClass.getDeclaredConstructor().newInstance()   -> cree un TestController
  method.invoke(instance)                                  -> appelle homeMethod()
  retourne le resultat
```
- Un nouveau controller est cree a chaque requete : ses attributs repartent de zero (jusqu'au sprint 11, ou l'objet devient partage)
- La methode est executee **avant** d'ecrire la reponse : une fois la reponse envoyee, on ne peut plus changer le code en 500

## Developper
- La valeur retournee par la methode est affichee dans la reponse (une methode `void` affiche `null`)
- La methode doit etre `public` et sans parametre (les parametres arrivent au sprint 7)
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
#### Tester
`curl 'http://localhost:8080/myspringmvc/home'` affiche `home method executed.` apres la ligne `[EXECUTE]`.

Si la methode lance une exception, la reponse a le code 500. La vraie cause est dans les logs de Tomcat (`catalina.out`), a la ligne `Caused by`.
