package com.whatsappbot.domain.utils;

public interface TryFunction<T,R> {

    R apply(T t) throws Exception;
}
