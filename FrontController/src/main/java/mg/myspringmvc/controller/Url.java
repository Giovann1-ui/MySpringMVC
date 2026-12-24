package mg.myspringmvc.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.myspringmvc.core.AppInitializer;
import mg.myspringmvc.core.mapping.MethodMapping;
import mg.myspringmvc.core.mapping.RouteMapping;
import mg.myspringmvc.core.mapping.UrlInfo;
import mg.myspringmvc.utils.UrlUtils;

public class Url extends HttpServlet {
    //? GESTION DES REQUETES HTTP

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

    //? EN CAS D'ERREUR | log la vraie cause et renvoie un code 500
    private void handleError(HttpServletResponse response, Exception e) throws IOException {
        System.err.println("Error occurred while processing request: " + e.getMessage());
        e.printStackTrace();

        // impossible de changer le code si la reponse est deja partie
        if (response.isCommitted()) {
            return;
        }
        response.reset();
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        response.setContentType("text/plain;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("Error 500 : " + e.getMessage());
        }
    }

    //? EXECUTE A CHAQUE REQUETE HTTP | affiche les methodes mappées pour le path demandé
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain;charset=UTF-8");

        // data preview : /myspringmvc/home/ -> /home
        String path = UrlUtils.normalize(request.getRequestURI().substring(request.getContextPath().length()));
        // get tout les controller
        List<Class<?>> listClass = (List<Class<?>>) getServletContext().getAttribute(AppInitializer.LIST_CLASS);

        if (listClass == null) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            try (PrintWriter out = response.getWriter()) {
                out.println("Framework not initialized: InitializerContextListener missing in web.xml");
            }
            return;
        }

        Map<UrlInfo, MethodMapping> mappings = RouteMapping.scanAndBuildMapping(listClass);
        MethodMapping matched = null;
        for (Map.Entry<UrlInfo, MethodMapping> entry : mappings.entrySet()) {
            UrlInfo urlInfo = entry.getKey();
            if (urlInfo.getRoute().equals(path)
                && request.getMethod().equalsIgnoreCase(urlInfo.getHttpMethode().name())
                ) {
                matched = entry.getValue();
            }
        }

        // execute avant d'ecrire la reponse, pour pouvoir encore renvoyer un code 500
        String result = matched == null ? null : String.valueOf(matched.executeMethod());

        // print the mapped method for debugging
        try (PrintWriter out = response.getWriter()) {
            out.println("\nThe called url : " + request.getRequestURI() );

            out.println("\nRequested Path: " + path);
            out.println("Mapped Methods:");
            if (matched != null) {
                out.println(matched.toString());
                out.println("---------------[EXECUTE]---------------");
                out.println(result);
            }

            out.println("\nListe des controllers :");
            for (Class<?> clazz : listClass) {
                out.println(" - " + clazz.getName());
            }
        }
    }
}