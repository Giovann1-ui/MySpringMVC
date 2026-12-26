package mg.myspringmvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;

// Route protegee | sur une methode, ou sur un controller (toutes ses routes) : la methode est prioritaire
@Target({ ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
public @interface Auth {
    // il suffit d'avoir un des roles
    String[] roles() default {"ADMIN", "USER"};
}
