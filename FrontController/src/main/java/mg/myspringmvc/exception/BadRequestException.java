package mg.myspringmvc.exception;

//? LA REQUETE DU CLIENT EST INVALIDE | MainController renvoie un code 400 au lieu de 500
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
