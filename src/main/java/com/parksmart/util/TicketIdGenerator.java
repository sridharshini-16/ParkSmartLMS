package com.parksmart.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe ticket ID generator.
 * AtomicInteger ensures no two threads ever get the same sequence number
 * even under heavy concurrent entry traffic.
 */
public class TicketIdGenerator {

    private static final AtomicInteger counter = new AtomicInteger(1000);

    private TicketIdGenerator() {}

    public static String next() {
        return "TKT-" + counter.getAndIncrement();
    }
}
