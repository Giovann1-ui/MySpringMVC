package mg.myspringmvc.web;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import mg.myspringmvc.core.AppInitializer;

// on aurai juste pu extends HttpSession mais ok
public class Session {
    private final HttpServletRequest request;

    public Session(HttpServletRequest request) {
        this.request = Objects.requireNonNull(request, "request");
    }

    //? A APPELER AU LOGIN | role vide -> USER
    public void setRole(String role) {
        setAttribute(roleAttribute(), role == null || role.isBlank() ? "USER" : role.trim());
    }

    //! NULL SI PERSONNE N'EST CONNECTE | un role par defaut ici ouvrirait les routes @Auth a tous
    public String getRole() {
        Object role = getAttribute(roleAttribute());
        return role == null ? null : role.toString();
    }

    private String roleAttribute() {
        return (String) request.getServletContext().getAttribute(AppInitializer.AUTH_ROLE_ATTRIBUTE_PARAM);
    }

    // null si le visiteur n'a pas encore de session
    private HttpSession existing() {
        return request.getSession(false);
    }

    public Object getAttribute(String key) {
        HttpSession session = existing();
        return session == null ? null : session.getAttribute(key);
    }

    // READ ONLY
    public <T> T getAttribute(String key, Class<T> type) {
        Object value = getAttribute(key);
        if (value == null) {
            return null;
        }
        if (!type.isInstance(value)) {
            throw new IllegalStateException("Session attribute '" + key + "' is a "
                    + value.getClass().getName() + ", not a " + type.getName());
        }
        return type.cast(value);
    }

    public boolean hasAttribute(String key) {
        return getAttribute(key) != null;
    }

    // READ ONLY
    public Map<String, Object> getAttributes() {
        HttpSession session = existing();
        if (session == null) {
            return Collections.emptyMap();
        }
        Map<String, Object> copy = new LinkedHashMap<>();
        for (String name : Collections.list(session.getAttributeNames())) {
            copy.put(name, session.getAttribute(name));
        }
        return Collections.unmodifiableMap(copy);
    }

    // null si pas de session
    public String getSessionId() {
        HttpSession session = existing();
        return session == null ? null : session.getId();
    }

    // -1 si pas de session
    public long getCreationTime() {
        HttpSession session = existing();
        return session == null ? -1 : session.getCreationTime();
    }

    // -1 si pas de session
    public long getLastAccessedTime() {
        HttpSession session = existing();
        return session == null ? -1 : session.getLastAccessedTime();
    }

    // valeur null = supprime l'attribut
    public void setAttribute(String key, Object value) {
        request.getSession(true).setAttribute(key, value);
    }

    public void removeAttribute(String key) {
        HttpSession session = existing();
        if (session != null) {
            session.removeAttribute(key);
        }
    }

    // logout : detruit toute la session
    public void invalidate() {
        HttpSession session = existing();
        if (session != null) {
            session.invalidate();
        }
    }
}