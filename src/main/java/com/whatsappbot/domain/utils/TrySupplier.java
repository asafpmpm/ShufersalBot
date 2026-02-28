package com.whatsappbot.domain.utils;

public interface TrySupplier<T> {

    T get() throws Exception;
}
