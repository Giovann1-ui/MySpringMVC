## Implementation de SPRINT 0
### Cote dev
Implementation du controller qui intercepte toutes les requetes http. Pour implementer cela, on configure le `web.xml` en ajoutant la classe `mg.myspringmvc.controller.Url`
```xml
    <!-- request handler -->
    <servlet>
        <servlet-name>httpwall</servlet-name>
        <servlet-class>mg.myspringmvc.controller.Url</servlet-class>
    </servlet>
    <servlet-mapping>
        <servlet-name>httpwall</servlet-name>
        <url-pattern>/</url-pattern>
    </servlet-mapping>
```