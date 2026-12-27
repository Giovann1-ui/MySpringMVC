package mg.myspringmvc.core;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

//? GARDE UNE SEULE INSTANCE DE CHAQUE CONTROLLER (singleton) | creees au demarrage par AppInitializer
//! L'INSTANCE EST PARTAGEE PAR TOUS LES VISITEURS | jamais de donnee d'utilisateur dans un attribut de controller
public final class ControllerRegistry {

    private final Map<Class<?>, Object> instances;

    //! UN CONTROLLER IMPOSSIBLE A CREER BLOQUE LE DEMARRAGE
    public ControllerRegistry(Collection<Class<?>> controllerClasses) {
        Map<Class<?>, Object> created = new HashMap<>();
        for (Class<?> controller : controllerClasses) {
            created.put(controller, instantiate(controller));
        }
        this.instances = Map.copyOf(created); // lecture seule
    }

    public Object get(Class<?> controllerClass) {
        // Class<?> controller look like : mg.myspringmvc.controller.UserController
        Object instance = instances.get(controllerClass);
        if (instance == null) {
            throw new IllegalStateException(controllerClass.getName() + " is not a registered controller");
        }
        return instance;
    }

    public int size() {
        return instances.size();
    }

    private static Object instantiate(Class<?> controller) {
        try {
            Constructor<?> constructor = controller.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Controller " + controller.getName()
                    + " needs a no-arg constructor", e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("The constructor of " + controller.getName()
                    + " threw " + e.getCause(), e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create controller " + controller.getName()
                    + " : " + e, e);
        }
    }
}
