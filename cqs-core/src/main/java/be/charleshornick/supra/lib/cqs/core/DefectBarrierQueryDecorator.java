package be.charleshornick.supra.lib.cqs.core;

import org.pragmatica.lang.Cause;
import org.pragmatica.lang.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;

/** Same barrier as {@link DefectBarrierCommandDecorator}, for a query. */
public final class DefectBarrierQueryDecorator<R, Q extends Query<R>> implements QueryHandler<R, Q> {

    private static final Logger LOG = LoggerFactory.getLogger(DefectBarrierQueryDecorator.class);

    private final QueryHandler<R, Q> delegate;
    private final Function<Exception, Cause> toCause;

    public DefectBarrierQueryDecorator(final QueryHandler<R, Q> delegate, final Function<Exception, Cause> toCause) {
        this.delegate = delegate;
        this.toCause = toCause;
    }

    @Override
    public Result<R> handle(final Q query) {
        try {
            return this.delegate.handle(query);
        } catch (final Exception defect) {
            LOG.error("Defect while handling {}", this.queryType().getSimpleName(), defect);
            return Result.failure(this.toCause.apply(defect));
        }
    }

    @Override
    public Class<Q> queryType() {
        return this.delegate.queryType();
    }
}
