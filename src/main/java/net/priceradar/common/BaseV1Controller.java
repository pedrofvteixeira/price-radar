package net.priceradar.common;

import io.micronaut.http.MutableHttpResponse;

import java.util.Optional;

import static io.micronaut.http.HttpResponse.*;

public abstract class BaseV1Controller {

    @FunctionalInterface
    protected interface MethodCall<T> {
        T execute();
    }

    protected abstract boolean isReadEnabled();

    protected abstract boolean isWriteEnabled();

    protected abstract boolean isDeleteEnabled();

    protected MutableHttpResponse<?> processReadResultList(MethodCall<?> call) {

        if (!isReadEnabled()) return notAllowed();

        try {
            var result = call.execute();
            return result!=null ? ok(result):notFound();
        } catch (Exception ex) {
            return serverError(ex.getMessage());
        }
    }

    protected MutableHttpResponse<?> processReadSingleOptionalResult(MethodCall<Optional<?>> call) {

        if (!isReadEnabled()) return notAllowed();

        try {
            var result = call.execute();
            return result!=null && result.isPresent() ? ok(result.get()):notFound();
        } catch (Exception ex) {
            return serverError(ex.getMessage());
        }
    }

    protected MutableHttpResponse<?> processWriteSingleResult(MethodCall<?> call) {

        if (!isWriteEnabled()) return notAllowed();

        try {
            var result = call.execute();
            return result!=null ? ok(result):notFound();
        } catch (Exception ex) {
            return serverError(ex.getMessage());
        }
    }

    protected MutableHttpResponse<?> processWriteSingleOptionalResult(MethodCall<Optional<?>> call) {

        if (!isWriteEnabled()) return notAllowed();

        try {
            var result = call.execute();
            return result!=null && result.isPresent() ? ok(result.get()):notFound();
        } catch (Exception ex) {
            return serverError(ex.getMessage());
        }
    }

    protected MutableHttpResponse<?> processDeleteSingleResult(MethodCall<Boolean> call) {

        if (!isDeleteEnabled()) return notAllowed();

        try {
            var result = call.execute();
            return result!=null && result ? ok(true):notFound();
        } catch (Exception ex) {
            return serverError(ex.getMessage());
        }
    }
}
