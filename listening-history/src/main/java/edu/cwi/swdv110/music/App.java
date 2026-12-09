package edu.cwi.swdv110.music;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class App {

    private static String formatTime(int secs) {
        int mins = secs / 60;
        int rem = secs % 60;
        return mins + ":" + (rem < 10 ? "0" + rem : rem);
    }

    public static void main(String[] args) throws IOException {
        List<Play> plays;
        try (var lines = Files.lines(Path.of("plays.csv"))) {
            plays = lines
                    .skip(1)
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .map(Play::parse)
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        int removed = PlayCleaner.clean(plays);
        System.out.println("Loaded " + plays.size() + " plays (" + removed + " bad rows removed)");

        PlayFormatter compact = p -> p.song() + " - " + p.artist();
        PlayFormatter detailed = p -> p.date() + " " + p.user() + " " + p.song() + " "
                + p.artist() + " " + formatTime(p.seconds());

        System.out.println("Minutes per user:");
        Map<String, Integer> userSeconds = MusicStats.secondsPerUser(plays);
        Map<String, Long> userMinutes = new TreeMap<>();
        userSeconds.forEach((u, s) -> userMinutes.put(u, s / 60L));
        userMinutes.forEach((u, m) -> System.out.println(u + " " + m + " min"));

        System.out.println("Plays per genre:");
        MusicStats.playsPerGenre(plays)
                .forEach((g, count) -> System.out.println(g + " " + "#".repeat(count.intValue())));

        System.out.println("Plays by day:");
        MusicStats.playsByDay(plays)
                .forEach((day, count) -> System.out.println(day + " " + count));

        System.out.println("Top 3 artists: " + MusicStats.topArtists(plays, 3));

        System.out.print("Longest play: ");
        MusicStats.longestPlay(plays)
                .ifPresent(p -> System.out.println(compact.format(p)));

        System.out.println("Most recent:");
        MusicStats.recent(plays, 5)
                .forEach(p -> System.out.println(detailed.format(p)));

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.print("User to summarize (or 'quit'): ");
            if (!sc.hasNextLine()) {
                break;
            }
            String input = sc.nextLine().trim();
            if (input.equalsIgnoreCase("quit")) {
                break;
            }
            if (input.isEmpty()) {
                continue;
            }

            String user = input.toLowerCase();
            long count = plays.stream().filter(PlayFilters.byUser(user)).count();
            long mins = MusicStats.totalMinutes(plays, PlayFilters.byUser(user));
            String topGenre = MusicStats.topGenre(plays, user).orElse("None");
            long skipPercent = Math.round(MusicStats.skipRate(plays, user) * 100);

            System.out.println(user + ": " + count + " plays, " + mins
                    + " min, top genre " + topGenre + ", skip rate " + skipPercent + "%");

            long indieMins = MusicStats.totalMinutes(plays,
                    PlayFilters.byUser(user).and(PlayFilters.byGenre("Indie")));
            System.out.println("Indie minutes: " + indieMins);

            String fullListens = plays.stream()
                    .filter(PlayFilters.byUser(user).and(PlayFilters.skipped().negate()))
                    .map(compact::format)
                    .distinct()
                    .sorted()
                    .collect(Collectors.joining("; "));
            System.out.println("Full listens: " + fullListens);
        }
    }
}