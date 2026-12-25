package controller;

import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.annotation.MapUrl;
import mg.myspringmvc.annotation.RequestParam;
import mg.myspringmvc.annotation.enums.HTTPMethode;
import mg.myspringmvc.web.ModelView;

@Controller
public class TestController {
    @MapUrl(path = "/a/b", method = HTTPMethode.GET)
    public ModelView home() {
        ModelView modelView = new ModelView("index");
        modelView.addItem("title", "Home Page");
        modelView.addItem("message", "Welcome to the Home Page");
        return modelView;
    }
    
    @MapUrl(path = "/home", method = HTTPMethode.GET)
    public ModelView homeMethod(@RequestParam("id_test") int id, @RequestParam("name_test") String name, double age) {
        ModelView modelView = new ModelView("index");
        modelView.addItem("title", "Home Page");
        modelView.addItem("message", "Welcome to the Home Page");
        modelView.addItem("id", id);
        return modelView;
    }

    @MapUrl(path = "/home/v2", method =  HTTPMethode.POST)
    public String homeMethodPost() {
        System.out.println("homeMethodPost method executed.");
        return "index";
    }
}
