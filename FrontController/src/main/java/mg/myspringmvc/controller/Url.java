package mg.myspringmvc.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.utils.ClassPathScanner;

public class Url extends HttpServlet {

    private List<Class<?>> classList;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // GET
        try {
            processRequest(req, resp);
        } catch (Exception e) {
            System.err.println("Error occurred while processing request: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // POST
        try {
            processRequest(req, resp);
        } catch (Exception e) {
            System.err.println("Error occurred while processing request: " + e.getMessage());
        }
    }

    @Override
    public void init() throws ServletException {
        System.out.println("Url servlet initialized.");
        String blockPackage = getServletContext().getInitParameter("package_list");
        String separator = getServletContext().getInitParameter("list_separator");
        
        // Get the list of classes with @Controller annotation

        // data preview : ["com.app.model", "com.app.controller"]
        String[] packageList = blockPackage.split(separator);
        Set<Class<?>> withAnnotation = new HashSet<>();
        ClassPathScanner clp = new ClassPathScanner();

        for (String pkg : packageList) {
            // data preview : [class com.app.model.Personne, class com.app.model.Produit] really ? -> yes
            classList = clp.getClasses(pkg);
            for (Class<?> cls : classList) {
                if (cls.isAnnotationPresent(Controller.class)) {
                    withAnnotation.add(cls);
                }
            }
        }

        classList = new ArrayList<>(withAnnotation);
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        PrintWriter out = response.getWriter();
        out.println("The called url : " + request.getRequestURL());
        out.println("Liste des controllers :");
        for (Class<?> cls : classList) {
            out.println(" - " + cls.getName());
        }
    }

}