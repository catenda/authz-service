package no.catenda.authz.infrastructure.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import no.catenda.authz.utils.DefaultObjectMapperFactory;

import java.util.function.Supplier;

/**
 * Supplier of a customized ObjectMapper instance for Hibernate.
 * This allows to use JSON database columns mappings.
 * Check hibernate configuration for details: hibernate.properties
 */
public class CustomObjectMapperSupplier implements Supplier<ObjectMapper> {
    @Override
    public ObjectMapper get() {
        return DefaultObjectMapperFactory.create();
    }
}
