# Implementation de Sprint 1

## Framework
#### Pourquoi ?
pour savoir quelle classe est un controller, on doit creer une **annotation** qui se place sur la classe existante, puis chercher toutes les classes qui contiennent cette annotation pour leur attribuer des fonctions specifiques au controller (__ou a d'autres annotations__) dans le futur.
#### Ajout
- `annotation.Controller` permet de dire au framework que cette classe est un controller
- `utils.ClassPathScanner` permet de scanner les packages du projet utilisant le framework
#### Modif
- `controller.Url` : utilisation de la fonction `init()` de la servlet pour lire les context params
 
## Developper
#### Comment ?
pour que le developpeur beneficie des fonctionnalites du framework, le web.xml doit contenir les context parameters `package_list` et `list_separator` qui permettent au framework de situer toutes les classes du projet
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

# NOTE
BUT : Afficher les classes du cote dev annotees par `@Controller`

# COMMENT
On ajoute des parametres dans web.xml : package_list = liste de tous les packages java du cote dev (`/` = tout scanner), et separator = ,
Dans le cote framework, on cree l'annotation `@Controller`
Puis, dans Url.java, on override la fonction init, puis on y scanne les packages et on liste les classes avec l'annotation