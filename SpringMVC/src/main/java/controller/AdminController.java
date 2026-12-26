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

    // roles par defaut : ADMIN et USER
    @Auth
    @MapUrl(path = "/membre", method = HTTPMethode.GET)
    public String memberPage() {
        return "test/membre";
    }
}
