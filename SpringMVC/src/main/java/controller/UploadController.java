package controller;

import mg.myspringmvc.annotation.Controller;
import mg.myspringmvc.annotation.MapUrl;
import mg.myspringmvc.annotation.RequestParam;
import mg.myspringmvc.annotation.enums.HTTPMethode;
import mg.myspringmvc.core.mapping.FileMapping;
import mg.myspringmvc.web.ModelView;

@Controller
public class UploadController {
    @MapUrl(path = "/upload", method = HTTPMethode.GET)
    public String form() {
        return "test/upload";
    }

    @MapUrl(path = "/upload", method = HTTPMethode.POST)
    public ModelView upload(@RequestParam("fichier") FileMapping fichier) {
        ModelView modelView = new ModelView("test/upload");
        if (fichier == null) {
            modelView.addItem("message", "Aucun fichier choisi");
            return modelView;
        }

        fichier.persistFile();
        modelView.addItem("message", "Fichier enregistre : " + fichier.getFilename()
                + " (" + fichier.getData().length + " octets)");
        return modelView;
    }
}
