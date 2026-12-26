package mg.myspringmvc.core.mapping;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.myspringmvc.annotation.enums.HTTPMethode;
import mg.myspringmvc.exception.AuthException;
import mg.myspringmvc.exception.BadRequestException;
import mg.myspringmvc.utils.ClassParamScanner;

/*
 * Mapping class that holds information about a controller method, including the controller class, the route, and the method itself.
 */
public class MethodMapping {
    private Class<?> controllerClass;
    private String pathToFile;
    private Method method;
    private HTTPMethode httpMethode;
    private boolean isJson;
    private boolean isAuthRequired;
    private Set<String> roles = Set.of();

    public Class<?> getControllerClass() {
        return controllerClass;
    }
    public void setControllerClass(Class<?> controllerClass) {
        this.controllerClass = controllerClass;
    }
    public String getPathToFile() {
        return pathToFile;
    }
    public void setPathToFile(String pathToFile) {
        this.pathToFile = pathToFile;
    }
    public Method getMethod() {
        return method;
    }
    public void setMethod(Method method) {
        this.method = method;
    }
    public HTTPMethode getHttpMethode() {
        return httpMethode;
    }
    public void setHttpMethode(HTTPMethode httpMethode) {
        this.httpMethode = httpMethode;
    }
    public boolean isJson() {
        return isJson;
    }
    public void setJson(boolean isJson) {
        this.isJson = isJson;
    }
    public boolean isAuthRequired() {
        return isAuthRequired;
    }
    public void setAuthRequired(boolean isAuthRequired) {
        this.isAuthRequired = isAuthRequired;
    }
    public Set<String> getRoles() {
        return roles;
    }
    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

    public Object executeMethod(HttpServletRequest request, HttpServletResponse response) {
        try {
            Object[] args = ClassParamScanner.getMethodArgs(method, request, response);
            return method.invoke(controllerClass.getDeclaredConstructor().newInstance(), args);
        } catch (BadRequestException e) {
            // parametre invalide envoye par le client : on ne l'enveloppe pas, pour garder le code 400
            throw e;
        } catch (InvocationTargetException e) {
            // l'erreur vient du controller : on garde la vraie cause, pas l'enveloppe de la reflexion
            // le controller peut refuser l'acces (401/403) ou la requete (400) lui-meme
            if (e.getCause() instanceof AuthException || e.getCause() instanceof BadRequestException) {
                throw (RuntimeException) e.getCause();
            }
            throw executionError(e.getCause());
        } catch (Exception e) {
            throw executionError(e);
        }
    }

    private RuntimeException executionError(Throwable cause) {
        return new RuntimeException("Failed to execute method: " + method.getName() + " in controller: " + controllerClass.getName(), cause);
    }

    private String debugLog() {
        String jsonState = isJson ? "YES" : "NO";
        StringBuilder sb = new StringBuilder();
        sb.append("Controller Class: ").append(controllerClass.getName()).append("\n");
        sb.append("Path to File: ").append(pathToFile).append("\n");
        sb.append("REST method: ").append(jsonState).append("\n");
        sb.append("Auth: ").append(isAuthRequired ? "YES " + roles : "NO").append("\n");
        sb.append("Method: ").append(method.getName()).append("\n");
        sb.append("HTTP Method: ").append(httpMethode).append("\n");

        // list all methods of the controller class
        sb.append("Methods in Controller Class: \n");
        for (Method m : controllerClass.getDeclaredMethods()) {
            sb.append(" - ").append(m.getName()).append("\n");
        }

        return sb.toString();
    }
 
    @Override
    public String toString() {
        return debugLog();
    }
}