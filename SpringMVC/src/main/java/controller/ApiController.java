package controller;

import java.util.List;

import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.annotation.MapUrl;
import mg.myspringmvc.annotation.ResponseBody;
import mg.myspringmvc.annotation.enums.HTTPMethode;
import model.Personne;

@Controller
public class ApiController {
    @ResponseBody
    @MapUrl(path = "/api/test", method = HTTPMethode.GET)
    public Personne getApiData() {
        return new Personne("John", "Doe");
    }

    @ResponseBody
    @MapUrl(path = "/api/test/list", method = HTTPMethode.GET)
    public List<String> getApiDataList() {
        return List.of("John", "Doe", "Jane", "Smith");
    }
}
