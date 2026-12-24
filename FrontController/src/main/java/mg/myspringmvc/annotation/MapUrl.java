package mg.myspringmvc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import mg.myspringmvc.annotation.enums.HTTPMethode;

import java.lang.annotation.RetentionPolicy;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention (RetentionPolicy.RUNTIME)
public @interface MapUrl {
    String path() default "/";
    HTTPMethode method() default HTTPMethode.GET;
}