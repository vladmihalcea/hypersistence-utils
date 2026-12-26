package io.hypersistence.utils.hibernate.type.util;

import org.hibernate.HibernateException;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.Type;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class ObjectMapperWrapperTest {

    private static final String INCLUDE_VALUES = "hypersistence.utils.json.include.value.in.exception.messages";

    @Test
    public void testObjectMapperDefaultInstance() {
        ObjectMapper objectMapper = ObjectMapperWrapper.INSTANCE.getObjectMapper();

        assertTrue(
            objectMapper.registeredModules().stream()
                        .anyMatch(m -> "tools.jackson.module.kotlin.KotlinModule".equals(m.getModuleName()))
        );
    }

    @Test
    public void testValuesOmittedByDefault() {
        var wrapper = ObjectMapperWrapper.INSTANCE;
        var json = "{\"name\":\"private\"}";
        var value = new UnserializableValue();

        assertMappingFailure(() -> wrapper.fromString(json, Integer.class),
            "The given string value cannot be transformed to Json object");
        assertMappingFailure(() -> wrapper.fromString(json, (Type) Integer.class),
            "The given string value cannot be transformed to Json object");
        assertMappingFailure(() -> wrapper.toString(value),
            "The given Json object value cannot be transformed to a String");
        assertMappingFailure(() -> wrapper.toBytes(value),
            "The given Json object value cannot be transformed to a byte array");
    }

    @Test
    public void testValuesIncludedWhenEnabled() {
        var wrapper = new JsonConfiguration(Map.of(INCLUDE_VALUES, "true")).getObjectMapperWrapper();
        var json = "{\"name\":\"private\"}";
        var value = new UnserializableValue();

        assertMappingFailure(() -> wrapper.fromString(json, Integer.class),
            "The given string value: " + json + " cannot be transformed to Json object");
        assertMappingFailure(() -> wrapper.fromString(json, (Type) Integer.class),
            "The given string value: " + json + " cannot be transformed to Json object");
        assertMappingFailure(() -> wrapper.toString(value),
            "The given Json object value: private cannot be transformed to a String");
        assertMappingFailure(() -> wrapper.toBytes(value),
            "The given Json object value: private cannot be transformed to a byte array");
    }

    @Test
    public void testBooleanSettingsAreScopedToEachConfiguration() {
        var enabled = new JsonConfiguration(Map.of(INCLUDE_VALUES, true)).getObjectMapperWrapper();
        var disabled = new JsonConfiguration(Map.of(INCLUDE_VALUES, false)).getObjectMapperWrapper();

        assertMappingFailure(() -> enabled.fromString("private", Integer.class),
            "The given string value: private cannot be transformed to Json object");
        assertMappingFailure(() -> disabled.fromString("private", Integer.class),
            "The given string value cannot be transformed to Json object");
    }

    private void assertMappingFailure(ThrowingRunnable action, String message) {
        var exception = assertThrows(HibernateException.class, action);
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        assertEquals(message, exception.getCause().getMessage());
        assertEquals(exception.getCause().toString(), exception.getMessage());
        assertTrue(exception.getCause().getCause() instanceof JacksonException);
    }

    public static class UnserializableValue {

        public String getName() {
            throw new IllegalStateException();
        }

        @Override
        public String toString() {
            return "private";
        }
    }
}
