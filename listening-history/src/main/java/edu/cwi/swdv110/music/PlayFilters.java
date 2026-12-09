package edu.cwi.swdv110.music;

import java.time.LocalDate;
import java.util.function.Predicate;

public final class PlayFilters {

    private PlayFilters() { }

    public static Predicate<Play> byUser(String user) {
        return p -> p.user().equalsIgnoreCase(user);
    }

    public static Predicate<Play> byGenre(String genre) {
        return p -> p.genre().equalsIgnoreCase(genre);
    }

    public static Predicate<Play> between(LocalDate from, LocalDate to) {
        return p -> !p.date().isBefore(from) && !p.date().isAfter(to);
    }

    public static Predicate<Play> skipped() {
        return p -> p.seconds() < 30;
    }
}