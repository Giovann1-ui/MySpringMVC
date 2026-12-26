# Implementation de Sprint 0
## Framework
#### Pourquoi ?
Dans une application Java web classique, on ecrit une servlet par URL. Un framework MVC fait l'inverse : **une seule servlet recoit toutes les requetes**, puis decide quoi en faire. C'est le _front controller_, la base de tous les sprints suivants.
#### MAJ
- Creation du projet `FrontController` : le framework, compile en `.jar`
- Creation du projet `SpringMVC` : l'application web de test (`.war`), qui utilise ce `.jar`
- Ajout de la servlet `controller.Url` : `doGet` et `doPost` appellent la meme methode, `processRequest`, qui affiche l'URL demandee

#### Flux
```
navigateur -> Tomcat -> web.xml : "/" = httpwall -> Url.doGet() ou doPost()
                                                      -> processRequest() -> affiche l'URL
```

## Developpeur
On declare la servlet du framework dans le `web.xml` :
```xml
    <!-- request handler -->
    <servlet>
        <servlet-name>httpwall</servlet-name>
        <servlet-class>mg.myspringmvc.controller.Url</servlet-class>
    </servlet>
    <servlet-mapping>
        <servlet-name>httpwall</servlet-name>
        <url-pattern>/</url-pattern>
    </servlet-mapping>
```
- `servlet-class` : la classe du framework qui recoit les requetes (renommee `web.MainController` au sprint 4)
- `url-pattern` = `/` : toutes les URL qui n'ont pas une autre servlet

#### Tester
```bash
curl 'http://localhost:8080/myspringmvc/nimporte/quoi'
```
```
The called url : http://localhost:8080/myspringmvc/nimporte/quoi
```
#### Attention
- `/` intercepte aussi les fichiers statiques (`.html`, `.css`, images) : ils ne sont plus servis par Tomcat
- Les `.jsp` ne passent pas par `Url` : Tomcat a deja une servlet pour elles. C'est ce qui permettra d'afficher les vues au sprint 5
