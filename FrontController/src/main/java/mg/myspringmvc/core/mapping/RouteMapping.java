package mg.myspringmvc.core.mapping;

import mg.myspringmvc.annotation.MapUrl;
import mg.myspringmvc.annotation.ResponseBody;
import mg.myspringmvc.annotation.enums.HTTPMethode;
import mg.myspringmvc.utils.UrlUtils;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

public class RouteMapping {
    private RouteMapping() {
    }

    //! BUILD A MAPPING OF Url(path) AND MethodMapping(class, path, method) | url, method
    public static void scanAndBuildMapping(Map<UrlInfo, MethodMapping> routeMapping, List<Class<?>> controllerList) {
        for (Class<?> controller : controllerList) {
            Method[] methods = controller.getDeclaredMethods();
            for (Method method : methods) {
                if (method.isAnnotationPresent(MapUrl.class)) {
                    MapUrl urlAn = method.getAnnotation(MapUrl.class);
                    String path = UrlUtils.normalize(urlAn.path());
                    routeMapping.put(new UrlInfo(path, urlAn.method()), buildMapping(method, controller, path, urlAn.method(), method.isAnnotationPresent(ResponseBody.class)));
                }
            }
        }
    }

    public static MethodMapping buildMapping(Method method, Class<?> controller, String path, HTTPMethode httpMethode, boolean isJson) {
        MethodMapping methodMap = new MethodMapping();
        methodMap.setControllerClass(controller);
        methodMap.setPathToFile(path);
        methodMap.setMethod(method);
        methodMap.setHttpMethode(httpMethode);
        methodMap.setJson(isJson);
        return methodMap;
    }
}