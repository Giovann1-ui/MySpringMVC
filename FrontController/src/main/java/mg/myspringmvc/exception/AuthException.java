package mg.myspringmvc.exception;

/*
 * Acces refuse a une route @Auth : 401 si personne n'est connecte, 403 si le role ne suffit pas
 */
public class AuthException extends RuntimeException {
    private static final int UNAUTHORIZED = 401;
    private static final int FORBIDDEN = 403;

    private final int status;

    private AuthException(int status, String message) {
        super(message);
        this.status = status;
    }

    public static AuthException unauthorized() {
        return new AuthException(UNAUTHORIZED, "Unauthorized, login required");
    }

    public static AuthException forbidden() {
        return new AuthException(FORBIDDEN, "Forbidden, insufficient role");
    }

    public int getStatus() {
        return status;
    }
}
