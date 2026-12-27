package io.hypersistence.utils.hibernate.type.util;

import org.hibernate.integrator.spi.Integrator;
import org.junit.Test;

import java.util.Map;
import java.util.ServiceLoader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ObjectMapperCacheCleanupIntegratorTest {

    @Test
    public void testServiceLoaderRegistersIntegrator() {
        boolean found = false;
        for (Integrator integrator : ServiceLoader.load(Integrator.class)) {
            if (integrator instanceof ObjectMapperCacheCleanupIntegrator) {
                found = true;
                break;
            }
        }
        assertTrue("ObjectMapperCacheCleanupIntegrator must be registered via META-INF/services", found);
    }

    @Test
    public void testDisintegrateClearsDefaultObjectMapperCachesSafely() {
        ObjectMapperCacheCleanupIntegrator integrator = new ObjectMapperCacheCleanupIntegrator();
        // Safe before or after ObjectMapperWrapper initialization
        integrator.disintegrate(null, (Integrator.Context) null);

        String json = ObjectMapperWrapper.INSTANCE.toString(Map.of("k", "v"));
        assertTrue(ObjectMapperCacheCleanupIntegrator.isObjectMapperInitialized());

        integrator.disintegrate(null, (Integrator.Context) null);

        Map<?, ?> restored = ObjectMapperWrapper.INSTANCE.fromString(json, Map.class);
        assertEquals("v", restored.get("k"));
    }
}
