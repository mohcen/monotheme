package io.github.mohcen.monotheme;

import java.util.Locale;

enum Layout {
    SPLIT, CARD, MINIMAL;

    static Layout parse(String value) {
        return valueOf(value.toUpperCase(Locale.ROOT));
    }
}
