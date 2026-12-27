package mg.myspringmvc.utils;

//? UNE SEULE FACON D'ECRIRE UNE URL | utilise au demarrage et a chaque requete
public final class UrlUtils {

    private UrlUtils() {
    }

    // data preview : product/list/ -> /product/list
   public static String normalize(String url) {
        if (url == null) {
            return "/";
        }
        String result = url.trim();
        if (!result.startsWith("/")) {
            result = "/" + result;
        }
        if (result.length() > 1 && result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }
}