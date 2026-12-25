# Implementation de Sprint 7 bis
## Framework
#### Pourquoi ?
Au sprint 7, `@RequestParam` ne remplit que des types simples (`int`, `String`...). On veut maintenant recevoir directement un objet, au lieu de lister tous ses champs en parametre.

La requete utilise le format `nomDuParametre.champ` :
```
?car.model=Audi&car.matricule=2525TCE
```
#### MAJ
- Ajout de `utils.ObjectHandler` : cree un objet vide, puis remplit chaque champ avec le parametre `car.champ`, en passant par le setter s'il existe
- `ClassParamScanner` choisit : type simple -> il convertit lui-meme, sinon -> il appelle `ObjectHandler`
- Un champ peut etre lui-meme un objet, par recursion : `car.owner.nom=Doe`
- Ajout des enums, et des `List` / `Set` de types simples

#### Correction
- Une mauvaise valeur dans un champ (`car.year=abc`) donnait une erreur 500. Elle donne maintenant une erreur 400, comme pour un parametre simple
- `List` et `Set` suivent les memes regles que les tableaux : `?ids=1,2` est accepte, et la collection est vide si le parametre est absent
- `model.Personne` n'avait pas de constructeur sans parametre : le framework ne pouvait pas la creer (erreur 500)
- `/personne/v2` recevait encore `nom` et `prenom` separement. Elle recoit maintenant un objet `Personne`

## Developpeur
#### Controller
```java
@Controller
public class DataController {
    @MapUrl(path = "/data/object", method = HTTPMethode.GET)
    public ModelView getCar(@RequestParam("car") Car car) {
        ModelView modelView = new ModelView("data/object");
        modelView.addItem("car", car);
        return modelView;
    }
}
```
#### View
`WEB-INF/pages/data/object.jsp`
```html
<h2>Bound object</h2>
<p>Model: ${car.model}</p>
<p>Matricule: ${car.matricule}</p>
```
#### Regles
- La classe doit avoir un constructeur sans parametre
- Le debut du nom dans l'URL doit etre celui de `@RequestParam` : `?model=Audi` ne remplit pas `car`, il faut `?car.model=Audi`
- Un champ absent de la requete garde sa valeur par defaut
- Si la requete ne contient aucun `car.xxx`, l'objet recu est `null`
- Une liste d'objets (`List<Car>`) n'est pas supportee
#### Exemple dans le webapp
```bash
curl 'http://localhost:8080/myspringmvc/personne/v2?personne.nom=Doe&personne.prenom=John'
```
