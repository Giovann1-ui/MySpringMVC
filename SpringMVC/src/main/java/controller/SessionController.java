package controller;

import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.annotation.MapUrl;
import mg.myspringmvc.annotation.RequestParam;
import mg.myspringmvc.annotation.enums.HTTPMethode;
import mg.myspringmvc.web.ModelView;
import mg.myspringmvc.web.Session;

// Session en parametre : remplie par le framework avec la vraie session
@Controller
public class SessionController {
    @MapUrl(path = "/login", method = HTTPMethode.GET)
    public String form() {
        return "test/login";
    }

    @MapUrl(path = "/login", method = HTTPMethode.POST)
    public ModelView login(Session session, @RequestParam("name") String name) {
        if (name == null || name.isBlank()) {
            ModelView modelView = new ModelView("test/login");
            modelView.addItem("message", "Le nom est obligatoire");
            return modelView;
        }

        session.setAttribute("user", name);
        // role lu par le framework pour les routes @Auth | exemple sans mot de passe : le nom donne le role
        session.setRole(switch (name) {
            case "admin" -> "ADMIN";
            case "rh" -> "RH";
            default -> "USER";
        });
        session.setAttribute("visites", 0);
        return profile(session);
    }

    @MapUrl(path = "/profile", method = HTTPMethode.GET)
    public ModelView profile(Session session) {
        if (!session.hasAttribute("user")) {
            ModelView modelView = new ModelView("test/login");
            modelView.addItem("message", "Connecte-toi d'abord");
            return modelView;
        }

        session.setAttribute("visites", session.getAttribute("visites", Integer.class) + 1);
        ModelView modelView = new ModelView("test/profile");
        modelView.addItem("sessionId", session.getSessionId());
        return modelView;
    }

    @MapUrl(path = "/logout", method = HTTPMethode.GET)
    public ModelView logout(Session session) {
        session.invalidate();
        ModelView modelView = new ModelView("test/login");
        modelView.addItem("message", "Deconnecte");
        return modelView;
    }
}
