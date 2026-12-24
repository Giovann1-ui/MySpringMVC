package mg.myspringmvc.core.mapping;

import mg.myspringmvc.annotation.enums.HTTPMethode;

public class UrlInfo {
    String route;
    HTTPMethode httpMethode;

    public UrlInfo(String route, HTTPMethode httpMethode) {
        this.route = route;
        this.httpMethode = httpMethode == null ? HTTPMethode.GET : httpMethode;
    }

    public String getRoute() {
        return route;
    }

    public void setRoute(String route) {
        this.route = route;
    }

    public HTTPMethode getHttpMethode() {
        return httpMethode;
    }

    public void setHttpMethode(HTTPMethode httpMethode) {
        this.httpMethode = httpMethode;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        UrlInfo url = (UrlInfo) obj;
        return url.getRoute().equals(getRoute()) && url.getHttpMethode().equals(getHttpMethode());
    }
    
    @Override
    public int hashCode() {
        return route.hashCode() * 31 + httpMethode.hashCode();
    }

}