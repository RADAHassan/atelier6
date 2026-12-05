package ma.fstt.atelier6.web.graphql;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import ma.fstt.atelier6.exceptions.BusinessException;
import ma.fstt.atelier6.exceptions.ResourceNotFoundException;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

/** Traduit les exceptions metier en erreurs GraphQL lisibles par le FrontEnd. */
@Component
public class GraphQLExceptionResolver extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        ErrorType type;
        if (ex instanceof ResourceNotFoundException) {
            type = ErrorType.NOT_FOUND;
        } else if (ex instanceof BusinessException) {
            type = ErrorType.BAD_REQUEST;
        } else {
            return null; // laisse les autres resolveurs (ex : securite -> FORBIDDEN / UNAUTHORIZED)
        }
        return GraphqlErrorBuilder.newError(env)
                .errorType(type)
                .message(ex.getMessage())
                .build();
    }
}
