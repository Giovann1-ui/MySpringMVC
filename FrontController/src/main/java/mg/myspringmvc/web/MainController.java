package mg.myspringmvc.web;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.myspringmvc.annotation.enums.HTTPMethode;
import mg.myspringmvc.core.AppInitializer;
import mg.myspringmvc.core.ControllerRegistry;
import mg.myspringmvc.core.mapping.MethodMapping;
import mg.myspringmvc.core.mapping.UrlInfo;
import mg.myspringmvc.exception.AuthException;
import mg.myspringmvc.exception.BadRequestException;
import mg.myspringmvc.utils.JsonConvertor;
import mg.myspringmvc.utils.UrlUtils;

//! CHAQUE REQUETTE HTTP ENTRE ICI AVANT D'ETRE TRAITEE | elle est declaree dans le web.xml
//! OBLIGATOIRE POUR L'UPLOAD | sans elle, les formulaires multipart/form-data ne sont pas lus
@MultipartConfig
public class MainController extends HttpServlet {
    private Map<UrlInfo, MethodMapping> routesMapping;
    private ViewDispatch viewDispatcher;
    private boolean debugMode;
    private JsonConvertor jsonConvertor;
    private String sessionStringAttr = AppInitializer.SESSION_ATTRIBUTE;
    private ControllerRegistry controllerRegistry;

    @Override
    public void init() throws ServletException {
        routesMapping = (Map<UrlInfo, MethodMapping>) getServletContext().getAttribute(AppInitializer.ROUTE_MAPPER);
        viewDispatcher = (ViewDispatch) getServletContext().getAttribute(AppInitializer.VIEW_DISPATCHER);
        debugMode = Boolean.TRUE.equals(getServletContext().getAttribute(AppInitializer.DEBUG_MODE_PARAM));
        jsonConvertor = (JsonConvertor) getServletContext().getAttribute(AppInitializer.JSON_CONVERTOR);
        controllerRegistry = (ControllerRegistry) getServletContext().getAttribute(AppInitializer.CONTROLLER_REGISTRY);

        System.out.println("[FRAMEWORK] MainController initialized with debugMode = " + debugMode);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // GET
        try {
            processRequest(req, resp);
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // POST
        try {
            processRequest(req, resp);
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    // ? EN CAS D'ERREUR | 400 faute du client, 401/403 acces refuse, 500 erreur du serveur
    private void handleError(HttpServletResponse response, Exception e) throws IOException {
        int status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
        if (e instanceof BadRequestException) {
            status = HttpServletResponse.SC_BAD_REQUEST;
        } else if (e instanceof AuthException authException) {
            status = authException.getStatus();
        }

        System.err.println("Error " + status + " while processing request: " + e.getMessage());
        // trace complete seulement pour une erreur du serveur
        if (status == HttpServletResponse.SC_INTERNAL_SERVER_ERROR) {
            e.printStackTrace();
        }

        // reponse deja partie : trop tard pour changer le code
        if (response.isCommitted()) {
            return;
        }
        response.reset();
        writeError(response, status, e.getMessage());
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("text/plain;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("Error " + status + " : " + message);
        }
    }

    // ? AUCUNE ROUTE TROUVEE | 405 si l'URL existe avec l'autre methode HTTP, sinon 404
    private void routeNotFound(String path, HTTPMethode called, HttpServletResponse response) throws IOException {
        HTTPMethode other = called == HTTPMethode.GET ? HTTPMethode.POST : HTTPMethode.GET;
        if (routesMapping.containsKey(new UrlInfo(path, other))) {
            response.setHeader("Allow", other.name());
            writeError(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED, called + " not allowed on " + path + ", use " + other);
        } else {
            writeError(response, HttpServletResponse.SC_NOT_FOUND, "No route for " + path);
        }
    }

    // ! VERIFIE L'ACCES A UNE ROUTE @Auth | toujours AVANT d'executer un controller
    private void checkAuth(MethodMapping methodMapping, HttpServletRequest request) {
        if (!methodMapping.isAuthRequired()) {
            return;
        }
        String role = new Session(request).getRole();
        if (role == null) {
            throw AuthException.unauthorized();
        }
        if (!methodMapping.getRoles().contains(role)) {
            throw AuthException.forbidden();
        }
    }

    // ? EXECUTE A CHAQUE REQUETE HTTP | affiche les methodes mappées pour le path demandé
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        // data preview : /myspringmvc/home/ -> /home
        String path = UrlUtils.normalize(request.getRequestURI().substring(request.getContextPath().length()));

        if (debugMode) {
            response.setContentType("text/plain;charset=UTF-8");
            debug(path, request, response);
        } else {
            HTTPMethode httpMethode = request.getMethod().equalsIgnoreCase(HTTPMethode.POST.name()) ? HTTPMethode.POST : HTTPMethode.GET;
            UrlInfo urlInfo = new UrlInfo(path, httpMethode);
            if (routesMapping.containsKey(urlInfo)) {
                MethodMapping methodMapping = routesMapping.get(urlInfo);

                checkAuth(methodMapping, request);

                // ! C'EST ICI QUE LE CONTROLLER EST EXECUTE | ...
                // ! ---------------[EXECUTE CONTROLLER]---------------
                Object controllerExistingInstance = controllerRegistry.get(methodMapping.getControllerClass());
                Object objectResult = methodMapping.executeMethod(request, response, controllerExistingInstance);
                if (methodMapping.isJson()) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().println(jsonConvertor.toJson(objectResult));
                } else if (objectResult instanceof ModelView m) {
                    viewDispatcher.render(m, request, response);
                } else if (objectResult instanceof String s) {
                    viewDispatcher.render(new ModelView(s), request, response);
                } else {
                    response.setContentType("text/plain;charset=UTF-8");
                    try (PrintWriter out = response.getWriter()) {
                        out.println("Controller method did not return a ModelView instance.");
                        out.println("Returned value: " + objectResult);
                    }
                }
            } else {
                routeNotFound(path, httpMethode, response);
            }
        }
    }

    private void debug(String path, HttpServletRequest request, HttpServletResponse response) throws IOException {
        MethodMapping matched = null;
        for (Map.Entry<UrlInfo, MethodMapping> entry : routesMapping.entrySet()) {
            UrlInfo urlInfo = entry.getKey();
            if (urlInfo.getRoute().equals(path)
                    && request.getMethod().equalsIgnoreCase(urlInfo.getHttpMethode().name())) {
                matched = entry.getValue();
            }
        }

        // le debug execute aussi le controller
        if (matched != null) {
            checkAuth(matched, request);
        }

        // avant d'ecrire la reponse, sinon plus de code 500 possible
        String result = matched == null ? null : String.valueOf(
                matched.executeMethod(request, response, controllerRegistry.get(matched.getControllerClass())));

        // print the mapped method for debugging
        try (PrintWriter out = response.getWriter()) {
            out.println("\nThe called url : " + request.getRequestURI());

            out.println("\nRequested Path: " + path);
            out.println("Mapped Methods:");
            out.println("---------------[SESSION]---------------");
            out.println("Session attribute name: " + sessionStringAttr);
            out.println("Session ID: " + new Session(request).getSessionId());
            if (matched != null) {
                out.println(matched.toString());
                out.println("---------------[PARAMETERS]---------------");
                request.getParameterMap().forEach((name, values) ->
                    out.println(name + " = " + String.join(", ", values)));
                out.println("---------------[EXECUTE]---------------");
                out.println(result);
            }

            out.println("\nListe des controllers :");
            for (Class<?> clazz : (List<Class<?>>) getServletContext().getAttribute(AppInitializer.LIST_CLASS)) {
                out.println(" - " + clazz.getName());
            }
        }
    }
}