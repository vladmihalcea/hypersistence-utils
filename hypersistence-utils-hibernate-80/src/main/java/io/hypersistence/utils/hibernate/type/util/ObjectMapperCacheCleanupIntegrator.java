package io.hypersistence.utils.hibernate.type.util;

import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.integrator.spi.Integrator;

/**
 * Clears Jackson caches held by the static default {@link ObjectMapperWrapper}
 * mapper when a Hibernate {@code SessionFactory} shuts down, preventing
 * application classloader retention across live reloads and redeployments.
 */
public class ObjectMapperCacheCleanupIntegrator implements Integrator {

    private static volatile boolean objectMapperInitialized;

    static void markObjectMapperInitialized() {
        objectMapperInitialized = true;
    }

    static boolean isObjectMapperInitialized() {
        return objectMapperInitialized;
    }

    @Override
    public void disintegrate(
            SessionFactoryImplementor sessionFactory,
            Integrator.Context context) {
        if (objectMapperInitialized) {
            ObjectMapperWrapper.clearDefaultCaches();
        }
    }
}
