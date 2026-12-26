package controller;

import mg.myspringmvc.annotation.Auth;
import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.annotation.MapUrl;
import mg.myspringmvc.annotation.enums.HTTPMethode;

// @Auth sur la classe : toutes les routes demandent le role ADMIN, sauf si la methode a sa propre @Auth
@Auth(roles = "ADMIN")
@Controller
public class AdminController {
    @MapUrl(path = "/admin", method = HTTPMethode.GET)
    public String adminPage() {
        return "test/admin";
    }

    // plusieurs roles : il suffit d'en avoir un
    @Auth(roles = {"ADMIN", "RH"})
    @MapUrl(path = "/rh", method = HTTPMethode.GET)
    public String rhPage() {
        return "test/rh";
    }

    // @Auth seul = USER uniquement, meme un ADMIN serait refuse : on liste donc tous les roles
    @Auth(roles = {"ADMIN", "RH", "USER"})
    @MapUrl(path = "/membre", method = HTTPMethode.GET)
    public String memberPage() {
        return "test/membre";
    }
}
