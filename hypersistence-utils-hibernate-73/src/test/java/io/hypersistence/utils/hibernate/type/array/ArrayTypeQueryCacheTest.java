package io.hypersistence.utils.hibernate.type.array;

import io.hypersistence.utils.hibernate.type.model.BaseEntity;
import io.hypersistence.utils.hibernate.util.AbstractTest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.SessionFactory;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Type;
import org.hibernate.stat.Statistics;
import org.junit.Test;

import java.util.List;
import java.util.Properties;

import static org.junit.Assert.assertEquals;

/**
 * Verifies Hibernate query cache hits when distinct array instances with equal
 * elements are bound as query parameters (#669).
 */
@SuppressWarnings("deprecation")
public class ArrayTypeQueryCacheTest extends AbstractTest {

    @Override
    protected Class<?>[] entities() {
        return new Class<?>[]{
            Event.class,
        };
    }

    @Override
    protected void additionalProperties(Properties properties) {
        properties.setProperty("hibernate.cache.use_second_level_cache", "true");
        properties.setProperty("hibernate.cache.use_query_cache", "true");
        properties.setProperty("hibernate.cache.region.factory_class", "jcache");
        properties.setProperty("hibernate.generate_statistics", "true");
    }

    @Test
    public void testQueryCacheHitWithDistinctArrayInstances() {
        doInJPA(entityManager -> {
            Event event = new Event();
            event.setId(1L);
            event.setSensorValues(new int[]{12, 756});
            entityManager.persist(event);
        });

        Statistics statistics = entityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        List<Event> first = doInJPA(entityManager -> {
            return entityManager.createQuery(
                "select e from Event e where e.sensorValues = :sensorValues",
                Event.class
            )
            .setParameter("sensorValues", new int[]{12, 756})
            .setHint("org.hibernate.cacheable", true)
            .getResultList();
        });

        assertEquals(1, first.size());
        assertEquals(1L, statistics.getQueryCacheMissCount());
        assertEquals(1L, statistics.getQueryCachePutCount());
        assertEquals(0L, statistics.getQueryCacheHitCount());

        List<Event> second = doInJPA(entityManager -> {
            return entityManager.createQuery(
                "select e from Event e where e.sensorValues = :sensorValues",
                Event.class
            )
            .setParameter("sensorValues", new int[]{12, 756})
            .setHint("org.hibernate.cacheable", true)
            .getResultList();
        });

        assertEquals(1, second.size());
        assertEquals(1L, statistics.getQueryCacheMissCount());
        assertEquals(1L, statistics.getQueryCachePutCount());
        assertEquals(1L, statistics.getQueryCacheHitCount());
    }

    @Entity(name = "Event")
    @Table(name = "event")
    @org.hibernate.annotations.Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    public static class Event extends BaseEntity {

        @Type(IntArrayType.class)
        @Column(name = "sensor_values", columnDefinition = "INT ARRAY DEFAULT ARRAY[]")
        private int[] sensorValues;

        public int[] getSensorValues() {
            return sensorValues;
        }

        public void setSensorValues(int[] sensorValues) {
            this.sensorValues = sensorValues;
        }
    }
}
