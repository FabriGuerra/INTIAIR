package com.intiair.api;

import javax.ws.rs.ApplicationPath;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

@ApplicationPath("/api/v1")
public class ApiAplicacion extends ResourceConfig {
    public ApiAplicacion() {
        packages("com.intiair.api");          
        register(JacksonFeature.class);       
    }
}
