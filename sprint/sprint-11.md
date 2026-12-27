# Implementation de Sprint 11
## Framework
#### Pourquoi ?
Jusqu'ici, un nouveau controller etait cree a chaque requete, puis jete. On veut un **singleton** : un seul objet par controller, cree au demarrage et reutilise par toutes les requetes.

Les classes et les routes etaient deja trouvees une seule fois au demarrage (sprint 5). Ce sprint evite de recreer l'**objet**. Le gain de vitesse est petit, mais l'erreur d'un controller impossible a creer se voit des le demarrage.
#### MAJ
- Ajout de `core.ControllerRegistry` : garde l'unique instance de chaque controller (Map : classe -> objet), en lecture seule apres le demarrage
- `AppInitializer` cree le registre et le range dans le `ServletContext`
- `MethodMapping.executeMethod()` recoit l'objet au lieu de le creer avec `newInstance()`
- `MainController` prend l'objet dans le registre, aussi en mode debug
- Ajout de `exception.FilePersistenceException`, lancee par `FileMapping.persistFile()` si le fichier n'a pas de contenu (code 500)
#### Flux
```
Demarrage : AppInitializer -> trouve les controllers -> new ControllerRegistry(liste)
                                TestController.class  -> un objet TestController
                                SessionController.class -> un objet SessionController
Requete   : MainController -> route trouvee -> checkAuth()
              -> controllerRegistry.get(TestController.class)   toujours le meme objet
              -> executeMethod(request, response, objet)
```
## Developpeur
> **A retenir :** le controller est partage par tous les visiteurs, en meme temps. Ne jamais mettre la donnee d'un utilisateur dans un attribut.

```java
@Controller
public class ProfilController {
    private String nom;              // NON : un visiteur peut voir le nom d'un autre

    @MapUrl(path = "/profil")
    public ModelView profil(Session session) {
        String user = session.getAttribute("user", String.class);   // OUI : variable locale ou Session
        ...
    }
}
```
- Un controller doit avoir un constructeur sans parametre. Sinon l'application **ne demarre pas** : toutes les URL donnent un 404, et la cause est dans les logs de Tomcat
- Le constructeur d'un controller s'execute une seule fois, au demarrage
#### Tester
Ajouter un `System.out.println` dans le constructeur d'un controller : il s'affiche une seule fois dans les logs, meme apres plusieurs requetes.
