package ru.readinglist.catalog.cache;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
@Primary
public class ConcurrentHashMapBookCache extends BookCache {

    public ConcurrentHashMapBookCache() {
        super(new ConcurrentHashMap<>());
    }
}
