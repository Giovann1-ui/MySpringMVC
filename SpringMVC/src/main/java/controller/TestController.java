package controller;

import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.annotation.MapUrl;

@Controller
public class TestController {
    @MapUrl(path = "/home")
    public void home() {
        System.out.println("home method executed.");
    }
}
