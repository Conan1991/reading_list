package ru.readinglist.catalog.cache;

import java.util.concurrent.ConcurrentSkipListMap;


public class ConcurrentSkipListMapBookCache extends BookCache {

    public ConcurrentSkipListMapBookCache() {
        super(new ConcurrentSkipListMap<>());
    }
}
