package ru.readinglist.catalog.cache;

import java.util.Collections;
import java.util.HashMap;

public class SynchronizedHashMapBookCache extends BookCache {

    public SynchronizedHashMapBookCache() {
        super(Collections.synchronizedMap(new HashMap<>()));
    }
}
