package controller;

import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.annotation.MapUrl;
import mg.myspringmvc.annotation.RequestParam;
import mg.myspringmvc.annotation.enums.HTTPMethode;
import mg.myspringmvc.web.ModelView;
import model.Personne;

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

    @MapUrl(path = "/personne", method = HTTPMethode.GET)
    public ModelView getPersonne(@RequestParam("nom") String nom, @RequestParam("prenom") String prenom) {
        ModelView modelView = new ModelView("test/personne");
        Personne personne = new Personne(nom, prenom);
        modelView.addItem("personne", personne);

        return modelView;
    }

    // /personne/v2?personne.nom=Doe&personne.prenom=John
    @MapUrl(path = "/personne/v2", method = HTTPMethode.GET)
    public ModelView getPersonneV2(@RequestParam("personne") Personne personne) {
        ModelView modelView = new ModelView("test/personne");
        modelView.addItem("personne", personne);

        return modelView;
    }
}
