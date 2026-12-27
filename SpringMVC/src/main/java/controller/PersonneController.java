package controller;

import java.sql.SQLException;

import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.annotation.MapUrl;
import mg.myspringmvc.annotation.RequestParam;
import mg.myspringmvc.annotation.ResponseBody;
import mg.myspringmvc.annotation.enums.HTTPMethode;
import mg.myspringmvc.web.ModelView;
import model.Personne;
import repository.PersonneRepository;

// exemple avec base de donnees | une SQLException donne un 500, cause dans catalina.out
@Controller
public class PersonneController {
    private final PersonneRepository repository = new PersonneRepository();

    @MapUrl(path = "/personnes", method = HTTPMethode.GET)
    public ModelView list() throws SQLException {
        ModelView modelView = new ModelView("test/personnes");
        modelView.addItem("personnes", repository.findAll());
        return modelView;
    }

    // champs du formulaire : personne.nom, personne.prenom
    @MapUrl(path = "/personnes", method = HTTPMethode.POST)
    public ModelView save(@RequestParam("personne") Personne personne) throws SQLException {
        if (personne == null || personne.getNom() == null || personne.getNom().isBlank()) {
            ModelView modelView = list();
            modelView.addItem("message", "Le nom est obligatoire");
            return modelView;
        }

        repository.save(personne);
        return list();
    }

    // /api/personnes?id=1 | JSON null si l'id n'existe pas
    @ResponseBody
    @MapUrl(path = "/api/personnes", method = HTTPMethode.GET)
    public Personne findById(@RequestParam("id") int id) throws SQLException {
        return repository.findById(id);
    }
}
