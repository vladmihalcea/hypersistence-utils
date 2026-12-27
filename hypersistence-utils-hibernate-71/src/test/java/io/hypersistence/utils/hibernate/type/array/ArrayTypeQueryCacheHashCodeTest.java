package io.hypersistence.utils.hibernate.type.array;

import io.hypersistence.utils.hibernate.type.array.internal.ArrayUtil;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@SuppressWarnings("deprecation")
public class ArrayTypeQueryCacheHashCodeTest {

    @Test
    public void testArrayUtilEqualsAndHashCodeForPrimitiveAndObjectArrays() {
        assertArrayPair(new boolean[]{true, false}, new boolean[]{true, false}, new boolean[]{false, true});
        assertArrayPair(new byte[]{1, 2}, new byte[]{1, 2}, new byte[]{1, 3});
        assertArrayPair(new short[]{1, 2}, new short[]{1, 2}, new short[]{1, 3});
        assertArrayPair(new int[]{1, 2}, new int[]{1, 2}, new int[]{1, 3});
        assertArrayPair(new long[]{1L, 2L}, new long[]{1L, 2L}, new long[]{1L, 3L});
        assertArrayPair(new float[]{1.0f, 2.5f}, new float[]{1.0f, 2.5f}, new float[]{1.0f, 3.0f});
        assertArrayPair(new double[]{1.0d, 2.5d}, new double[]{1.0d, 2.5d}, new double[]{1.0d, 3.0d});
        assertArrayPair(new char[]{'a', 'b'}, new char[]{'a', 'b'}, new char[]{'a', 'c'});
        assertArrayPair(new String[]{"a", "b"}, new String[]{"a", "b"}, new String[]{"a", "c"});
        assertArrayPair(new int[][]{{1, 2}, {3}}, new int[][]{{1, 2}, {3}}, new int[][]{{1, 2}, {4}});
        assertArrayPair(new String[][]{{"a"}, {"b"}}, new String[][]{{"a"}, {"b"}}, new String[][]{{"a"}, {"c"}});
        assertEquals(0, ArrayUtil.hashCode(null));
    }

    @Test
    public void testUserTypeHashCodeMatchesEqualsForDistinctArrayInstances() {
        assertTrue(IntArrayType.INSTANCE.equals(new int[]{1, 2, 3}, new int[]{1, 2, 3}));
        assertEquals(
            IntArrayType.INSTANCE.hashCode(new int[]{1, 2, 3}),
            IntArrayType.INSTANCE.hashCode(new int[]{1, 2, 3})
        );

        assertTrue(LongArrayType.INSTANCE.equals(new long[]{10L, 20L}, new long[]{10L, 20L}));
        assertEquals(
            LongArrayType.INSTANCE.hashCode(new long[]{10L, 20L}),
            LongArrayType.INSTANCE.hashCode(new long[]{10L, 20L})
        );

        assertTrue(StringArrayType.INSTANCE.equals(new String[]{"x", "y"}, new String[]{"x", "y"}));
        assertEquals(
            StringArrayType.INSTANCE.hashCode(new String[]{"x", "y"}),
            StringArrayType.INSTANCE.hashCode(new String[]{"x", "y"})
        );

        assertTrue(MultiDimensionalArrayType.INSTANCE.equals(new int[][]{{1}, {2, 3}}, new int[][]{{1}, {2, 3}}));
        assertEquals(
            MultiDimensionalArrayType.INSTANCE.hashCode(new int[][]{{1}, {2, 3}}),
            MultiDimensionalArrayType.INSTANCE.hashCode(new int[][]{{1}, {2, 3}})
        );

        List<String> listA = Arrays.asList("alpha", "beta");
        List<String> listB = Arrays.asList("alpha", "beta");
        assertTrue(ListArrayType.INSTANCE.equals(listA, listB));
        assertEquals(
            ListArrayType.INSTANCE.hashCode(listA),
            ListArrayType.INSTANCE.hashCode(listB)
        );
        assertEquals(
            ListArrayType.INSTANCE.hashCode(Collections.emptyList()),
            ListArrayType.INSTANCE.hashCode(Arrays.asList())
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void testExtractHashCodeRejectsNullArray() {
        IntArrayType.INSTANCE.getJavaTypeDescriptor().extractHashCode(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testExtractHashCodeRejectsNullList() {
        ListArrayType.INSTANCE.getJavaTypeDescriptor().extractHashCode(null);
    }

    private static void assertArrayPair(Object a, Object equalCopy, Object different) {
        assertTrue(ArrayUtil.isEquals(a, equalCopy));
        assertEquals(ArrayUtil.hashCode(a), ArrayUtil.hashCode(equalCopy));
        assertFalse(ArrayUtil.isEquals(a, different));
    }
}
