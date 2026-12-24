package mg.myspringmvc.core.mapping;

public class UrlInfo {
    String route;

    public UrlInfo(String route) {
        this.route = route;
    }

    public String getRoute() {
        return route;
    }

    public void setRoute(String route) {
        this.route = route;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        UrlInfo url = (UrlInfo) obj;
        return url.getRoute().equals(getRoute());
    }
    
    @Override
    public int hashCode() {
        return route.hashCode();
    }

}