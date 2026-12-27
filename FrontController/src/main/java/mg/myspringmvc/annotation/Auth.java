package mg.myspringmvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;

//? ROUTE PROTEGEE | sur une methode ou un controller, la methode est prioritaire
@Target({ ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
public @interface Auth {
    // un seul des roles suffit
    String[] roles() default {"USER"};
}
