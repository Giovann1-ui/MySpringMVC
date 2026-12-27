package mg.myspringmvc.utils;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import mg.myspringmvc.exception.BadRequestException;

//? CREE UN OBJET A PARTIR DES PARAMETRES DE LA REQUETE | ClassParamScanner l'appelle pour les types non simples
// data preview : personne.nom=Doe&personne.adresse.ville=Paris -> Personne(nom, adresse(ville))
public final class ObjectHandler {

    // rien dans la requete, different de null
    static final Object NOT_SET = new Object();

    private ObjectHandler() {
        // utility class
    }

    //? LIT UNE VALEUR DANS LA REQUETE | pour un parametre de methode ou un champ d'objet, NOT_SET si absente
    static Object read(String key, Class<?> type, Type genericType, HttpServletRequest request) {
        // 1) type simple, ou tableau de types simples
        if (ClassParamScanner.isSimpleType(type)) {
            String[] values = request.getParameterValues(key);
            if (values == null || values.length == 0
                    || (values.length == 1 && values[0].trim().isEmpty() && type != String.class)) {
                return NOT_SET; // champ vide = non envoye
            }
            try {
                return ClassParamScanner.parseParameter(values, type);
            } catch (IllegalArgumentException | DateTimeException e) {
                // faute du client : code 400
                throw invalidValue(key, values, type, e);
            }
        }

        // 2) List / Set / Collection de types simples
        if (type == List.class || type == Set.class || type == Collection.class) {
            String[] values = request.getParameterValues(key);
            if (values == null || values.length == 0 || (values.length == 1 && values[0].trim().isEmpty())) {
                return NOT_SET;
            }
            Class<?> element = elementType(genericType);
            if (!ClassParamScanner.isSimpleType(element)) {
                throw new IllegalArgumentException("Unsupported element type " + element.getName()
                        + " for '" + key + "'");
            }
            List<Object> list = new ArrayList<>();
            try {
                // data preview : ids=1&ids=2 ou ids=1,2
                Object array = ClassParamScanner.parseParameter(values, element.arrayType());
                for (int i = 0; i < Array.getLength(array); i++) {
                    list.add(Array.get(array, i));
                }
            } catch (IllegalArgumentException | DateTimeException e) {
                throw invalidValue(key, values, element, e);
            }
            return type == Set.class ? new LinkedHashSet<>(list) : list;
        }

        // 3) toute autre classe : un objet
        Object nested = bind(key, type, request);
        return nested == null ? NOT_SET : nested;
    }

    //? CREE L'OBJET ET REMPLIT SES CHAMPS | null si aucun parametre ne commence par "nom."
    public static Object bind(String name, Class<?> type, HttpServletRequest request) {
        if (type.isInterface() || type.isArray() || Modifier.isAbstract(type.getModifiers())) {
            throw new IllegalArgumentException("Cannot build an object of type " + type.getName());
        }

        String prefix = name + ".";
        boolean present = request.getParameterMap().keySet().stream().anyMatch(k -> k.startsWith(prefix));
        if (!present) {
            return null;
        }

        try {
            Constructor<?> constructor = type.getDeclaredConstructor(); // constructeur vide obligatoire
            constructor.setAccessible(true);
            Object instance = constructor.newInstance();

            // la classe et ses parents
            for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field field : c.getDeclaredFields()) {
                    int modifiers = field.getModifiers();
                    if (Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers) || field.isSynthetic()) {
                        continue;
                    }
                    // recursion si le champ est lui-meme un objet
                    Object value = read(prefix + field.getName(), field.getType(), field.getGenericType(), request);
                    if (value != NOT_SET) {
                        setValue(instance, field, value);
                    }
                }
            }
            return instance;
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Cannot build " + type.getName()
                    + " (does it have a no-arg constructor?) : " + e.getMessage(), e);
        }
    }

    // setter s'il existe, sinon ecriture directe dans le champ
    private static void setValue(Object instance, Field field, Object value) throws ReflectiveOperationException {
        String name = field.getName();
        String setter = "set" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        try {
            Method method = instance.getClass().getMethod(setter, field.getType());
            method.invoke(instance, value);
        } catch (NoSuchMethodException e) {
            field.setAccessible(true);
            field.set(instance, value);
        }
    }

    private static BadRequestException invalidValue(String key, String[] values, Class<?> expected, Exception cause) {
        return new BadRequestException("Parameter '" + key + "' : '" + String.join(", ", values)
                + "' is not a valid " + expected.getSimpleName(), cause);
    }

    // List<Integer> -> Integer | List sans type -> String
    private static Class<?> elementType(Type genericType) {
        if (genericType instanceof ParameterizedType parameterized
                && parameterized.getActualTypeArguments()[0] instanceof Class<?> element) {
            return element;
        }
        return String.class;
    }
}