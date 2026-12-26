# Implementation de Sprint 5
## Framework
#### Pourquoi ?
Jusqu'ici, le controller ne peut afficher que du texte. On veut qu'il puisse afficher une page JSP avec des donnees.
Le but est de gerer les pages avec une classe a part, `ModelView`, en utilisant le _dispatcher_ natif des servlets (`RequestDispatcher.forward`).
#### MAJ
- Ajout de `web.ModelView` : le nom de la vue et les donnees a lui envoyer (`addItem`)
- Ajout de `web.ViewDispatch` : construit le chemin de la vue (`view_prefix` + nom + `view_suffix`), met les donnees dans la requete et fait le forward vers la page
- Changement du fonctionnement de `AppInitializer` : il construit aussi la Map des routes et le `ViewDispatch` au demarrage, au lieu de le faire a chaque requete
- `MainController.init()` recupere ces objets dans le `ServletContext`
- Ajout du mode debug (`debug_mode`) : au lieu de la page, affiche en texte la methode trouvee, son resultat et la liste des controllers
#### Flux
```
controller -> new ModelView("index") + addItem("message", "Bonjour")
  -> ViewDispatch.render()
       donnees -> attributs de la requete : ${message} dans la JSP
       chemin  -> /WEB-INF/pages/ + index + .jsp
       forward -> Tomcat affiche la page
```
#### Correction
- `debug_mode` etait toujours `false` : `MainController` le lisait avec le `getInitParameter()` de la servlet, qui ne voit que les `<init-param>`, pas les `<context-param>`. Il est maintenant lu dans le `ServletContext`
- Sans `debug_mode` dans le web.xml, l'application ne demarrait pas. Il est maintenant optionnel (`false` par defaut)
- Hors debug, `MainController` cherchait toujours la route en GET. Il utilise maintenant la methode HTTP de la requete (GET ou POST)

## Developpeur
- Une methode du controller peut retourner un `ModelView` pour afficher une page
- Nouveaux parametres dans le web.xml :
  - `view_prefix` : le repertoire ou se trouvent les vues (optionnel depuis le sprint 9, `/WEB-INF/pages/` par defaut). Il doit commencer par `/`, sinon une route a plusieurs niveaux (`/a/b`) donne une erreur 404. On l'ecrit une seule fois ici : les controllers donnent seulement le nom de la vue (`index`, ou `test/index` pour un sous-dossier)
  - `view_suffix` : l'extension des fichiers de vue, dans notre cas `.jsp` (optionnel depuis le sprint 9, `.jsp` par defaut)
  - `debug_mode` : `true` pour le mode debug, `false` pour afficher les pages (optionnel)
#### Web.xml
```xml
    <!-- debug mode : true pour le texte de debug, false pour afficher les pages -->
    <context-param>
        <param-name>debug_mode</param-name>
        <param-value>false</param-value>
    </context-param>
    <!-- prefix and suffix for view resolution -->
    <context-param>
        <param-name>view_prefix</param-name>
        <param-value>/WEB-INF/pages/</param-value>
    </context-param>
    <context-param>
        <param-name>view_suffix</param-name>
        <param-value>.jsp</param-value>
    </context-param>
```
#### Controller
```java
    @MapUrl(path = "/", method = HTTPMethode.GET)
    public ModelView home() {
        ModelView modelView = new ModelView("index");
        modelView.addItem("title", "Home Page");
        modelView.addItem("message", "Welcome to the Home Page");
        return modelView;
    }
```
#### View
`WEB-INF/pages/index.jsp`
```html
<h1>Welcome to the ${title}</h1>
<h2>${message}</h2>
```
