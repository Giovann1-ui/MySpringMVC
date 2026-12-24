package controller;

import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.annotation.MapUrl;
import mg.myspringmvc.annotation.enums.HTTPMethode;

@Controller
public class TestController {
    @MapUrl(path = "/home", method = HTTPMethode.GET)
    public void homeMethod() {
        System.out.println("home method executed.");
    }

    @MapUrl(path = "/home/v2", method =  HTTPMethode.POST)
    public void homeMethodVersion2() {
        System.out.println("homeMethodVersion2 method executed.");
    }
}
