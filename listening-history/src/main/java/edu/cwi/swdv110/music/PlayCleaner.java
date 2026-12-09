package edu.cwi.swdv110.music;

import java.util.List;
import java.util.function.UnaryOperator;

public final class PlayCleaner {

    private PlayCleaner() { }

    public static String titleCase(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return trimmed;
        }

        StringBuilder out = new StringBuilder();
        boolean capNext = true;

        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (ch == ' ' || ch == '-') {
                out.append(ch);
                capNext = true;
            } else if (capNext) {
                out.append(Character.toUpperCase(ch));
                capNext = false;
            } else {
                out.append(Character.toLowerCase(ch));
            }
        }

        return out.toString();
    }

    public static int clean(List<Play> plays) {
        int startCount = plays.size();
        plays.removeIf(p -> p.seconds() <= 0 || p.song().isBlank());
        int removed = startCount - plays.size();

        UnaryOperator<Play> fixPlay = p -> new Play(
                p.user().toLowerCase(),
                p.song(),
                p.artist(),
                titleCase(p.genre()),
                p.date(),
                p.seconds()
        );

        plays.replaceAll(fixPlay);
        return removed;
    }
}