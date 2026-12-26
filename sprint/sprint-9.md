# Implementation de Sprint 9
## Framework 
#### Pourquoi ? 
HTTP oublie tout entre deux requetes : apres le login, la requete suivante ne sait plus qui est l'utilisateur. La session garde ces informations sur le serveur, et le navigateur la retrouve grace au cookie `JSESSIONID`.

On cree une classe `Session` qui enveloppe la vraie `HttpSession` (ce n'est ni une classe fille, ni une copie). Le developpeur n'a donc plus besoin de manipuler l'API des servlets.
#### MAJ
- Ajout de la classe `web.Session` : chaque appel agit directement sur la vraie `HttpSession`
- `ClassParamScanner` donne une `Session` aux parametres de type `Session`
- `MainController` : lit les formulaires en UTF-8 (accents), et le mode debug affiche l'id de la session (`null` s'il n'y en a pas)
- Amelioration du context listener : `view_prefix` et `view_suffix` sont optionnels dans le web.xml (`/WEB-INF/pages/` et `.jsp` par defaut)
## Developpeur
#### Session
> **A retenir :** il suffit de mettre `Session session` en parametre d'une methode de controller.
> Le framework le remplit avec la vraie session de l'utilisateur, et il se manipule comme une vraie session :
> tout ce qu'on y ecrit va directement dans `HttpSession` et reste disponible aux requetes suivantes.
> Pas de `@RequestParam`, pas de `new Session(...)`, rien a sauvegarder.

| Methode | Role |
|---|---|
| `setAttribute(cle, valeur)` | ajoute ou remplace (cree la session si besoin) |
| `getAttribute(cle)` / `getAttribute(cle, Type.class)` | lit, `null` si absent |
| `hasAttribute(cle)` | verifie si l'attribut existe |
| `removeAttribute(cle)` | supprime un attribut |
| `getAttributes()` | copie en **lecture seule** de tous les attributs |
| `invalidate()` | detruit la session (logout) |

Dans une JSP : `${sessionScope.user}`.

#### Exemple
`SessionController`, avec les pages `test/login.jsp` et `test/profile.jsp` :

| Route | Role |
|---|---|
| `GET /login` | formulaire |
| `POST /login` (`name`) | enregistre `user` dans la session et affiche le profil |
| `GET /profile` | affiche `user` et un compteur de visites ; formulaire si personne n'est connecte |
| `GET /logout` | detruit la session |

```java
@MapUrl(path = "/profile", method = HTTPMethode.GET)
public ModelView profile(Session session) {
    if (!session.hasAttribute("user")) {
        ...                                  // retour au formulaire
    }
    session.setAttribute("visites", session.getAttribute("visites", Integer.class) + 1);
    return new ModelView("test/profile");    // la JSP lit ${sessionScope.user}
}
```

#### Attention
- Un parametre `HttpSession` est `null` tant que le visiteur n'a pas de session. `Session` n'est jamais `null` : la preferer.
- `getAttribute(cle, Type.class)` avec un mauvais type, ou modifier `getAttributes()` : erreur 500.
- Avec curl, ajouter `-c cookies.txt -b cookies.txt`, sinon chaque requete est un nouveau visiteur.
