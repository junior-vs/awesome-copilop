package shop.domain;

import java.util.function.Function;

/** Outcome of an operation with an expected failure: either a value or a typed error. */
public sealed interface Result<T, E> {

    record Ok<T, E>(T value) implements Result<T, E> {}

    record Err<T, E>(E error) implements Result<T, E> {}

    default <U> Result<U, E> map(Function<? super T, ? extends U> f) {
        return switch (this) {
            case Ok<T, E>(var value) -> new Ok<>(f.apply(value));
            case Err<T, E>(var error) -> new Err<>(error);
        };
    }

    default <U> Result<U, E> flatMap(Function<? super T, Result<U, E>> f) {
        return switch (this) {
            case Ok<T, E>(var value) -> f.apply(value);
            case Err<T, E>(var error) -> new Err<>(error);
        };
    }

    default <R> R fold(Function<? super T, ? extends R> onOk, Function<? super E, ? extends R> onErr) {
        return switch (this) {
            case Ok<T, E>(var value) -> onOk.apply(value);
            case Err<T, E>(var error) -> onErr.apply(error);
        };
    }
}
