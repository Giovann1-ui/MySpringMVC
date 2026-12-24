package mg.myspringmvc.core;

import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.utils.ClassPathScanner;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

public class AppInitializer implements ServletContextListener {
    public static final String PACKAGE_LIST_PARAM = "package_list";
    public static final String LIST_SEPARATOR_PARAM = "list_separator";
    public static final String LIST_CLASS = "list_class";

    //? EXCUTE AU DEMARRAGE DE TOMCAT | range la liste des controller dans le context
    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        context.setAttribute(LIST_CLASS, getControllerClassList(context));
    }

    public List<Class<?>> getControllerClassList() {
        return getControllerClassList(null);
    }

    public List<Class<?>> getControllerClassList(ServletContext context) {
        // data preview : mg.myspringmvc.controller,mg.myspringmvc.annotation,mg.myspringmvc.core,mg.myspringmvc.utils
        String configuredPackages = context != null
                ? context.getInitParameter(PACKAGE_LIST_PARAM)
                : System.getProperty(PACKAGE_LIST_PARAM);
        String configuredSeparator = context != null
                ? context.getInitParameter(LIST_SEPARATOR_PARAM)
                : System.getProperty(LIST_SEPARATOR_PARAM, ",");

        if (configuredPackages == null || configuredPackages.isBlank()) {
            return new ArrayList<>();
        }

        // useless
        String separator = configuredSeparator == null || configuredSeparator.isBlank() ? "," : configuredSeparator;
        return findClassAnnoted(separator, configuredPackages);
    }

    private List<Class<?>> findClassAnnoted(String separator, String configuredPackages) {
        // data preview : [mg.myspringmvc.controller, mg.myspringmvc.annotation, mg.myspringmvc.core, mg.myspringmvc.utils]
        String[] packageList = configuredPackages.split(separator);
        // we use a Set to avoid duplicates in case the same class is found in multiple packages
        Set<Class<?>> withAnnotation = new HashSet<>();
        ClassPathScanner clp = new ClassPathScanner();

        for (String pkg : packageList) {
            String packageName = pkg == null ? "" : pkg.trim();
            if (packageName.isEmpty()) {
                continue;
            }
            for (Class<?> cls : clp.getClasses(packageName)) {
                if (cls != null && cls.isAnnotationPresent(Controller.class)) {
                    withAnnotation.add(cls);
                }
            }
        }
        return new ArrayList<>(withAnnotation);

    }
}