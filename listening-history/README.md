# Reflection - Listening History Analyzer

## 1. Stream pipeline vs. `for` loop

```java
long totalSeconds = 0;
for (Play p : plays) {
    if (filter.test(p)) {
        totalSeconds += p.seconds();
    }
}
long minutes = totalSeconds / 60L;
```

La versión con streams se puede leer mas facil ya que en esta se ve el orden directo de lo que pasa (`filter`, `mapToInt`, `sum`), y luego también es mucho mas fácil de cambiar si luego quiero agregar otro paso como `distinct()` o `sorted()` sin tener que estar metiendo más `if` o variables.

## 2. `PlayFormatter` vs. `Function<Play, String>`

Aunque los dos reciben un `Play` y regresan un `String`, hacer `PlayFormatter` deja en claro que en el código qué hace el método `format(Play)` y permite escribir referencias como `compact::format` que se entienden mejor dentro del proyecto.

## 3. Por qué `PlayCleaner.clean` necesita un `ArrayList`

Listas como `List.of(...)` o el resultado de `stream().toList()` no permiten modificarse en su lugar, así que al llamar `removeIf` o `replaceAll` lanzan `UnsupportedOperationException`. `ArrayList` sí deja quitar y reemplazar elementos directamente.

## 4. Tres operaciones terminales usadas

En el proyecto usé `toList()` (en `songsBy` y `recent`), `collect(...)` (en `playsPerGenre` y al leer `plays.csv` en `App`) y `count()` (en `skipRate` y en `App`). Hasta que llega una operación terminal es cuando el stream se ejecuta y devuelve el resultado.