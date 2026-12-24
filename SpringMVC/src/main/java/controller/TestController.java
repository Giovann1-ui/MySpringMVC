package controller;

import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.annotation.MapUrl;

@Controller
public class TestController {
    @MapUrl(path = "/home")
    public void homeMethod() {
        System.out.println("home method executed.");
    }

    @MapUrl(path = "/home/v2")
    public void homeMethodVersion2() {
        System.out.println("homeMethodVersion2 method executed.");
    }
}
