# Implementation de Sprint 4

## Framework
#### Pourquoi ?
L'initialisation du framework ne doit pas se faire dans la methode `init()` de la servlet : elle est delocalisee dans un context listener, `AppInitializer` (en place depuis le sprint 2). La servlet ne fait plus que gerer les requetes, donc on lui donne un nom et un package qui correspondent a ce role.
#### MAJ
- Changement de nom de la classe `controller.Url` en `web.MainController`. Son comportement ne change pas
- Le package `mg.myspringmvc.controller` n'existe plus

## Developper
- Dans le web.xml, la servlet passe de `mg.myspringmvc.controller.Url` a `mg.myspringmvc.web.MainController`. Avec l'ancien nom, toutes les requetes renvoient une erreur 500
```xml
    <!-- request handler -->
    <servlet>
        <servlet-name>httpwall</servlet-name>
        <servlet-class>mg.myspringmvc.web.MainController</servlet-class>
    </servlet>
    <servlet-mapping>
        <servlet-name>httpwall</servlet-name>
        <url-pattern>/</url-pattern>
    </servlet-mapping>
```
