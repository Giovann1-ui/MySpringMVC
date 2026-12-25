# Comprendre ObjectHandler (sprint-7-bis)

## 1. Le but
La requete ne contient que du texte. Le controller veut un objet. `ObjectHandler` fabrique cet objet.

```
?personne.nom=Doe&personne.ville.nom=Tana      ->      Personne { nom = "Doe", ville = Ville { nom = "Tana" } }
```

**Analogie** : un employe remplit un formulaire vierge.
1. Il prend un formulaire vide : `new Personne()`
2. Il lit chaque case du formulaire : les champs de la classe
3. Pour chaque case, il cherche la reponse dans le dossier du client : la requete
4. Pas de reponse ? Il laisse la case comme elle est
5. Une case demande un autre formulaire (`ville`) ? Il le remplit de la meme facon, puis l'agrafe au premier

## 2. L'exemple
```java
public class Personne {
    private String nom;
    private int age = 18;
    private List<String> loisirs;
    private Ville ville;
    // constructeur vide + setters
}

public class Ville {
    private String nom;
    // constructeur vide + setter
}
```
```java
@MapUrl(path = "/inscription", method = HTTPMethode.GET)
public ModelView inscrire(@RequestParam("personne") Personne personne) { ... }
```
```
/inscription?personne.nom=Doe&personne.loisirs=foot&personne.loisirs=lecture&personne.ville.nom=Tana
```
Tomcat a deja range la requete comme ceci :

| Nom | Valeurs |
|---|---|
| `personne.nom` | `["Doe"]` |
| `personne.loisirs` | `["foot", "lecture"]` |
| `personne.ville.nom` | `["Tana"]` |

## 3. Les deux methodes principales

| Methode | Question a laquelle elle repond |
|---|---|
| `read(nom, type)` | Quelle est la valeur pour ce nom ? |
| `bind(nom, type)` | Comment creer cet objet et remplir ses champs ? |

Elles s'appellent l'une l'autre : `bind` appelle `read` pour chaque champ, et `read` appelle `bind` si le champ est un objet. C'est la **recursion**.

## 4. Le deroule complet
```
read("personne", Personne)                    pas un type simple, pas une liste -> bind
  bind("personne", Personne)
    un nom commence par "personne." ? oui     -> new Personne()

    champ nom      read("personne.nom", String)          -> "Doe"             -> setNom("Doe")
    champ age      read("personne.age", int)             -> NOT_SET           -> on ne touche a rien, age reste 18
    champ loisirs  read("personne.loisirs", List)        -> [foot, lecture]   -> setLoisirs(...)
    champ ville    read("personne.ville", Ville)         un objet -> bind
                     bind("personne.ville", Ville)
                       un nom commence par "personne.ville." ? oui  -> new Ville()
                       champ nom   read("personne.ville.nom", String) -> "Tana" -> setNom("Tana")
                     retourne la Ville                                        -> setVille(ville)

  retourne la Personne : Doe, 18, [foot, lecture], Tana
```
A chaque niveau, le nom s'allonge : `personne` -> `personne.ville` -> `personne.ville.nom`.
La recursion s'arrete quand on arrive a un type simple, ou quand la requete n'a plus rien pour ce nom.

## 5. Le code, morceau par morceau

### `read` : trois cas
```java
if (ClassParamScanner.isSimpleType(type))         // 1. String, int, LocalDate, enum, tableau...
if (type == List.class || type == Set.class ...)  // 2. liste de types simples
Object nested = bind(key, type, request);         // 3. tout le reste : un objet a construire
```

### `NOT_SET` : "rien dans la requete"
```java
static final Object NOT_SET = new Object();
```
C'est un simple marqueur. Pourquoi ne pas utiliser `null` ? Parce que `bind` ecrirait alors `null` dans `age`, qui est un `int` : erreur. Avec `NOT_SET`, il sait qu'il ne doit pas toucher au champ, et `age` garde `18`.

### `bind` : verifier qu'il y a quelque chose a remplir
```java
String prefix = name + ".";
boolean present = request.getParameterMap().keySet().stream().anyMatch(k -> k.startsWith(prefix));
```
En francais : "parmi tous les noms de la requete, y en a-t-il un qui commence par `personne.` ?"
Si non, `bind` retourne `null` : on ne cree pas un objet vide pour rien.

### `bind` : creer l'objet
```java
Constructor<?> constructor = type.getDeclaredConstructor();
constructor.setAccessible(true);
Object instance = constructor.newInstance();
```
C'est `new Personne()`, mais ecrit sans connaitre la classe a l'avance. `getDeclaredConstructor()` sans argument cherche le constructeur **sans parametre** : c'est pour cela qu'il est obligatoire.
`setAccessible(true)` autorise l'acces meme s'il est `private`.

### `bind` : parcourir les champs
```java
for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass())
    for (Field field : c.getDeclaredFields())
```
`getDeclaredFields()` ne donne que les champs de la classe elle-meme. La premiere boucle remonte donc vers les classes parentes, pour ne pas oublier les champs herites.
Les champs `static` et `final` sont ignores : ils ne se remplissent pas.

### `setValue` : ecrire la valeur
```java
String setter = "set" + Character.toUpperCase(name.charAt(0)) + name.substring(1);   // nom -> setNom
```
Si le setter existe, il est appele. Sinon, la valeur est ecrite directement dans le champ.

### `elementType` : le type dans les chevrons
`List<Integer>` -> `Integer`. Sans cela, on saurait que c'est une liste, mais pas en quoi convertir chaque valeur.
C'est la raison du parametre `genericType` : `type` dit seulement `List`, `genericType` dit `List<Integer>`.

## 6. Et si... ?

| Requete | Resultat |
|---|---|
| `personne.age=abc` | Erreur 400 : `Parameter 'personne.age' : 'abc' is not a valid int` |
| `personne.nom=Doe` seulement | `ville` vaut `null`, `age` vaut `18` |
| `nom=Doe` (sans le prefixe) | Aucun `personne.` trouve : l'objet recu est `null` |
| Classe sans constructeur vide | Erreur 500 : c'est au developpeur de l'ajouter |
| `List<Ville>` (liste d'objets) | Non supporte : erreur 500 si une valeur est envoyee |

## 7. Qui appelle ObjectHandler ?
```
MainController -> MethodMapping.executeMethod() -> ClassParamScanner.resolveParameter()
                                                     type simple -> parseParameter()
                                                     sinon       -> ObjectHandler.read()
```
`ClassParamScanner` decide **quand** il faut un objet, `ObjectHandler` sait **comment** le construire.


# L'idée en bref
ObjectHandler remplit un formulaire vierge : il crée un objet vide, cherche chaque champ dans la requête, et laisse la case comme elle est s'il ne trouve rien.

```

?personne.nom=Doe&personne.ville.nom=Tana

read("personne", Personne)
  bind("personne")                 -> new Personne()
    read("personne.nom")           -> "Doe"    -> setNom("Doe")
    read("personne.age")           -> rien     -> age garde sa valeur
    read("personne.ville")         -> c'est un objet
      bind("personne.ville")       -> new Ville()
        read("personne.ville.nom") -> "Tana"   -> setNom("Tana")
                                               -> setVille(ville)
```

# Les 3 choses à retenir
- read cherche une valeur, bind construit un objet. Ils s'appellent l'un l'autre : c'est la récursion, et c'est ce qui permet d'avoir un objet dans un objet.
- NOT_SET veut dire « rien dans la requête ». Avec null à la place, le framework essaierait de mettre null dans un int, et ça planterait.
- Le constructeur vide est obligatoire, car le framework crée l'objet avant de connaître ses valeurs.