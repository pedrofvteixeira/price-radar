package net.priceradar;

import io.micronaut.context.annotation.Context;
import io.micronaut.runtime.Micronaut;

@Context
public class Application {

    public static void main(final String[] args) {
        Micronaut.run(Application.class, args);
    }
}
