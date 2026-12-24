package mg.myspringmvc.core.mapping;

import mg.myspringmvc.annotation.MapUrl;
import mg.myspringmvc.utils.UrlUtils;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RouteMapping {
    private RouteMapping() {
    }

    //! BUILD A MAPPING OF Url(path) AND MethodMapping(class, path, method) | url, method
    public static Map<UrlInfo, MethodMapping> scanAndBuildMapping(List<Class<?>> controllerList) {
        Map<UrlInfo, MethodMapping> methodMap = new HashMap<>();
        for (Class<?> controller : controllerList) {
            Method[] methods = controller.getDeclaredMethods();
            for (Method method : methods) {
                if (method.isAnnotationPresent(MapUrl.class)) {
                    MapUrl urlAn = method.getAnnotation(MapUrl.class);
                    String path = UrlUtils.normalize(urlAn.path());
                    methodMap.put(new UrlInfo(path), buildMapping(method, controller, path));
                }
            }
        }
        return methodMap;
    }

    public static MethodMapping buildMapping(Method method, Class<?> controller, String path) {
        MethodMapping methodMap = new MethodMapping();
        methodMap.setControllerClass(controller);
        methodMap.setPathToFile(path);
        methodMap.setMethod(method);
        return methodMap;
    }
}