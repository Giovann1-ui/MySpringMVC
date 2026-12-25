# Implementation de Sprint 8
## Framework
#### Pourquoi ?
On veut envoyer des fichiers au serveur depuis un formulaire (upload).
#### MAJ
- Ajout de `core.mapping.FileMapping` : represente un fichier recu (nom, type et contenu en `byte[]`). `persistFile()` l'enregistre sur le disque
- `ClassParamScanner` : un parametre de type `FileMapping` est rempli avec le fichier du formulaire (`request.getPart(nom)`)
- `AppInitializer` lit `upload_directory` au demarrage : le dossier ou les fichiers sont enregistres
- `MainController` porte `@MultipartConfig`. Sans cette annotation, Tomcat refuse de lire les formulaires avec fichier

#### Correction
- `@MultipartConfig` manquait : le fichier recu etait toujours `null`, et les autres champs du formulaire etaient perdus
- Les erreurs etaient cachees par des `catch` vides. Une lecture ou un enregistrement qui echoue donne maintenant une erreur 500
- Le nom du fichier vient du client : `../../x.jsp` permettait d'ecrire hors du dossier d'upload. Les dossiers et les caracteres speciaux sont maintenant retires du nom
- Un champ fichier laisse vide donne `null`, au lieu d'un fichier sans nom

## Developpeur
- Le formulaire doit avoir `method="post"` et `enctype="multipart/form-data"`
- Si aucun fichier n'est choisi, le parametre vaut `null` : a verifier avant `persistFile()`
- `persistFile()` ajoute un identifiant unique au nom : `photo.png` devient `photo_<uuid>.png`. `getFilename()` donne ensuite ce nouveau nom
- `setTargetDirectory("avatars")` range le fichier dans un sous-dossier de `upload_directory`
- On peut changer le dossier des uploads dans le web.xml
#### Web.xml
```xml
<!-- optionnel, /tmp/uploads par defaut -->
<context-param>
    <param-name>upload_directory</param-name>
    <param-value>/var/www/my-app/uploads</param-value>
</context-param>
```
Tomcat doit avoir le droit d'ecrire dans ce dossier. `/tmp` peut etre vide au redemarrage de l'ordinateur : choisir un autre dossier pour garder les fichiers.
#### Controller
```java
    @MapUrl(path = "/upload", method = HTTPMethode.POST)
    public ModelView upload(@RequestParam("fichier") FileMapping fichier) {
        ModelView modelView = new ModelView("test/upload");
        if (fichier == null) {
            modelView.addItem("message", "Aucun fichier choisi");
            return modelView;
        }

        fichier.persistFile();
        modelView.addItem("message", "Fichier enregistre : " + fichier.getFilename());
        return modelView;
    }
```
#### View
`WEB-INF/pages/test/upload.jsp`
```html
<form action="${pageContext.request.contextPath}/upload" method="post" enctype="multipart/form-data">
    <input type="file" name="fichier">
    <button type="submit">Envoyer</button>
</form>
<p>${message}</p>
```
#### Limites
- Un seul fichier par parametre : `List<FileMapping>` et `FileMapping[]` ne sont pas supportes
- Un `FileMapping` ne peut pas etre le champ d'un objet (`car.photo`)
- La taille des fichiers n'est pas limitee, et chaque fichier est charge entierement en memoire
