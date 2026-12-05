package ma.fstt.atelier6.config;

import jakarta.ws.rs.ApplicationPath;
import ma.fstt.atelier6.web.rest.*;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Enregistrement des ressources Jersey (JAX-RS). Le servlet Jersey est monte sur /api/*
 * (spring.jersey.application-path), Spring MVC sert /graphql.
 */
@Configuration
@ApplicationPath("/api")
public class JerseyConfig extends ResourceConfig {

    public JerseyConfig() {
        register(AuthResource.class);
        register(RoleResource.class);
        register(PermissionResource.class);
        register(StatsResource.class);
        register(RestExceptionMappers.BusinessExceptionMapper.class);
        register(RestExceptionMappers.NotFoundExceptionMapper.class);
        register(RestExceptionMappers.AuthenticationExceptionMapper.class);
        register(RestExceptionMappers.AccessDeniedExceptionMapper.class);
        register(RestExceptionMappers.ConstraintViolationExceptionMapper.class);
        register(RestExceptionMappers.GenericExceptionMapper.class);
        property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);
    }
}
