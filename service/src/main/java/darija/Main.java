package darija;

import java.nio.file.Files;
import java.util.Map;
import jakarta.security.auth.message.config.AuthConfigFactory;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.authenticator.jaspic.SimpleAuthConfigProvider;
import org.apache.tomcat.util.descriptor.web.*;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.servlet.ServletContainer;
import org.glassfish.jersey.jackson.JacksonFeature;

public class Main {
    static String required(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Set " + key + " first");
        return value;
    }

    public static void main(String[] args) throws Exception {
        String user = required("TRANSLATOR_USER");
        String password = required("TRANSLATOR_PASSWORD");
        Tomcat server = new Tomcat();
        server.setBaseDir(Files.createTempDirectory("translator").toString());
        server.setPort(Integer.parseInt(System.getenv().getOrDefault("PORT", "8080")));
        server.getConnector().setProperty("address", System.getenv().getOrDefault("BIND_ADDRESS", "127.0.0.1"));
        Context app = server.addContext("", Files.createTempDirectory("webroot").toString());
        server.addUser(user, password);
        server.addRole(user, "reader");
        app.addSecurityRole("reader");
        SecurityCollection routes = new SecurityCollection();
        routes.addPattern("/api/*");
        SecurityConstraint restricted = new SecurityConstraint();
        restricted.addCollection(routes);
        restricted.addAuthRole("reader");
        app.addConstraint(restricted);
        app.setLoginConfig(new LoginConfig("BASIC", "Darija", null, null));
        app.getPipeline().addValve(new org.apache.catalina.authenticator.BasicAuthenticator());
        Map<String,Object> config = Map.of("org.apache.catalina.authenticator.jaspic.ServerAuthModule.1", BasicModule.class.getName());
        AuthConfigFactory.getFactory().registerConfigProvider(new SimpleAuthConfigProvider(config, null),
            "HttpServlet", null, "Translator username and password");
        ResourceConfig api = new ResourceConfig(TranslatorResource.class, JacksonFeature.class);
        Tomcat.addServlet(app, "translator", new ServletContainer(api)).setLoadOnStartup(1);
        app.addServletMappingDecoded("/api/*", "translator");
        server.start();
        server.getServer().await();
    }
}
