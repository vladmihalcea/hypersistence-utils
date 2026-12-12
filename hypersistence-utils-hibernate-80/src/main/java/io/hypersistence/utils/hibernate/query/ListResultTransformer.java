package io.hypersistence.utils.hibernate.query;

import org.hibernate.query.TupleTransformer;
import org.hibernate.query.ResultListTransformer;

import java.util.List;

/**
 * The {@link ListResultTransformer} simplifies tuple transformations by providing
 * a default implementation for {@link ResultListTransformer#transformList(List)}.
 * <p>
 * This way, the {@link ListResultTransformer} can be used
 * as a functional interface.
 * <p>
 * For more details about how to use it, check out <a href="https://vladmihalcea.com/hibernate-resulttransformer/">this article</a> on <a href="https://vladmihalcea.com/">vladmihalcea.com</a>.
 *
 * @author Vlad Mihalcea
 * @since 2.9.0
 */
@FunctionalInterface
public interface ListResultTransformer extends TupleTransformer, ResultListTransformer {

    /**
     * Default implementation returning the tuples list as-is.
     *
     * @param tuples tuples list
     * @return tuples list
     */
    @Override
    default List transformList(List tuples) {
        return tuples;
    }
}
