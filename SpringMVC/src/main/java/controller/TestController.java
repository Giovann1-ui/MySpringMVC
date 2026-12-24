package controller;

import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.annotation.MapUrl;
import mg.myspringmvc.annotation.enums.HTTPMethode;

@Controller
public class TestController {
    @MapUrl(path = "/home", method = HTTPMethode.GET)
    public String homeMethod() {
        System.out.println("home method executed.");
        return "home method executed.";
    }

    @MapUrl(path = "/home/v2", method =  HTTPMethode.POST)
    public String homeMethodPost() {
        System.out.println("homeMethodPost method executed.");
        return "homeMethodPost method executed.";
    }
}
