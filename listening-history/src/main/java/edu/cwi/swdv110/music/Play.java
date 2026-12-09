package edu.cwi.swdv110.music;

import java.time.LocalDate;

public record Play(String user, String song, String artist, String genre, LocalDate date, int seconds) {

    public static Play parse(String csvLine) {
        String[] parts = csvLine.split(",", -1);
        if (parts.length != 6) {
            throw new IllegalArgumentException("Expected 6 fields, got " + parts.length);
        }

        String user = parts[0].trim();
        String song = parts[1].trim();
        String artist = parts[2].trim();
        String genre = parts[3].trim();
        LocalDate date = LocalDate.parse(parts[4].trim());
        int seconds = Integer.parseInt(parts[5].trim());

        return new Play(user, song, artist, genre, date, seconds);
    }
}