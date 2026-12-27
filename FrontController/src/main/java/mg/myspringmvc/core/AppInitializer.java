package mg.myspringmvc.core;

import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.core.mapping.FileMapping;
import mg.myspringmvc.core.mapping.MethodMapping;
import mg.myspringmvc.core.mapping.RouteMapping;
import mg.myspringmvc.core.mapping.UrlInfo;
import mg.myspringmvc.utils.ClassPathScanner;
import mg.myspringmvc.utils.JsonConvertor;
import mg.myspringmvc.web.ViewDispatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

public class AppInitializer implements ServletContextListener {
    public static final String PACKAGE_LIST_PARAM = "package_list";
    public static final String LIST_SEPARATOR_PARAM = "list_separator";
    public static final String LIST_CLASS = "list_class";
    public static final String DEBUG_MODE_PARAM = "debug_mode";
    public static final String ROUTE_MAPPER = "route_mapper";
    public static final String VIEW_DISPATCHER = "view_dispatcher";
    public static final String JSON_CONVERTOR = "json_convertor";
    public static final String UPLOAD_DIRECTORY_PARAM = "upload_directory";
    public static final String AUTH_ROLE_ATTRIBUTE_PARAM = "auth_role_attribute";
    public static final String SESSION_ATTRIBUTE = "attribute.session.name";
    public static final String CONTROLLER_REGISTRY = "controller_registry";

    //? EXCUTE AU DEMARRAGE DE TOMCAT | range la liste des controller dans le context et plein de trucs utiles
    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();

        FileMapping.configureUploadDirectory(context.getInitParameter(UPLOAD_DIRECTORY_PARAM));

        List<Class<?>> controlerList = getControllerClassList(context);
        Map<UrlInfo, MethodMapping> routesMapping = new HashMap<>();
        RouteMapping.scanAndBuildMapping(routesMapping, controlerList);
        String prefixe = context.getInitParameter("view_prefix");
        String suffixe = context.getInitParameter("view_suffix");
        ViewDispatch viewDispatch = new ViewDispatch(prefixe != null ? prefixe : "/WEB-INF/pages/" , suffixe != null ? suffixe : ".jsp");

        context.setAttribute(LIST_CLASS, controlerList);
        context.setAttribute(ROUTE_MAPPER, routesMapping);
        context.setAttribute(VIEW_DISPATCHER, viewDispatch);
        context.setAttribute(JSON_CONVERTOR, new JsonConvertor());
        context.setAttribute(SESSION_ATTRIBUTE, SESSION_ATTRIBUTE);
        context.setAttribute(CONTROLLER_REGISTRY, new ControllerRegistry(controlerList));

        // optionnel : attribut de session qui contient le role
        String roleAttribute = context.getInitParameter(AUTH_ROLE_ATTRIBUTE_PARAM);
        context.setAttribute(AUTH_ROLE_ATTRIBUTE_PARAM,
                roleAttribute == null || roleAttribute.isBlank() ? "role" : roleAttribute.trim());

        // optionnel : false par defaut
        String debugMode = context.getInitParameter(DEBUG_MODE_PARAM);
        context.setAttribute(DEBUG_MODE_PARAM, debugMode != null && Boolean.parseBoolean(debugMode.trim()));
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