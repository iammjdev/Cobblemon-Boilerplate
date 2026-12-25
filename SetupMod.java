import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.lang.model.SourceVersion;

/**
 * Turns this template into your own mod. Run it once from the project root with JDK 21:
 *
 *   java SetupMod.java my_mod com.yourdomain.mymod "My Mod" "Your Name"
 */
public class SetupMod {
    private static final String OLD_ID = "example_mod";
    private static final String OLD_PACKAGE = "com.yourname.yourmod";
    private static final String OLD_CLASS = "ExampleMod";

    private static final Path PROPERTIES = Path.of("gradle.properties");
    private static final Path LICENSE = Path.of("LICENSE.txt");
    private static final List<Path> SOURCE_ROOTS = List.of(Path.of("common/src"), Path.of("fabric/src"), Path.of("neoforge/src"));

    public static void main(String[] args) throws IOException {
        // This file must keep compiling on older JDKs (11+), or this message is never shown
        if (Runtime.version().feature() < 21) {
            fail("JDK 21 is required, but this is Java " + Runtime.version().feature() + ". Set JAVA_HOME to a JDK 21 and run it"
                    + " with that JDK's java (Linux/macOS: \"$JAVA_HOME/bin/java\" SetupMod.java ...).");
        }
        if (args.length != 4) {
            fail("Usage: java SetupMod.java <mod_id> <package> \"<Mod Name>\" \"<Author>\"");
        }
        String id = args[0];
        String pkg = args[1];
        String name = args[2].strip();
        String author = args[3].strip();

        // Validate everything before touching any file
        if (!id.matches("[a-z][a-z0-9_]{1,63}") || id.equals(OLD_ID)) {
            fail("Invalid mod id '" + id + "': use 2-64 lowercase letters, digits or underscores, starting with a letter.");
        }
        if (!pkg.matches("[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+") || !SourceVersion.isName(pkg) || pkg.equals(OLD_PACKAGE)) {
            fail("Invalid package '" + pkg + "': use something like com.yourdomain.mymod, without Java keywords.");
        }
        for (String text : List.of(name, author)) {
            if (text.isEmpty() || text.matches(".*[\"\\\\\\p{Cntrl}].*")) {
                fail("The mod name and author must not be empty or contain quotes, backslashes or line breaks.");
            }
            // Java receives '?' for characters the terminal's code page can't represent, such as the accented e in Pokemon's official spelling
            if (text.contains("?")) {
                fail("'" + text + "' contains '?' or a character your terminal can't pass on. Use plain letters now,"
                        + " then edit gradle.properties and write special characters as unicode escapes (e.g. Pok\\u00e9mon).");
            }
        }
        if (!Files.exists(PROPERTIES)) {
            fail("gradle.properties not found: run this from the project root.");
        }
        String properties = Files.readString(PROPERTIES);
        if (!Pattern.compile("(?m)^mod_id=" + OLD_ID + "$").matcher(properties).find()) {
            fail("mod_id in gradle.properties is not '" + OLD_ID + "': this project was already set up.");
        }

        // Read all sources into memory first, so new paths can never overwrite files that are still unread
        Map<Path, byte[]> sources = new LinkedHashMap<>();
        for (Path root : SOURCE_ROOTS) {
            if (Files.isDirectory(root)) {
                for (Path file : walk(root)) {
                    if (Files.isRegularFile(file)) {
                        sources.put(file, Files.readAllBytes(file));
                    }
                }
            }
        }
        String mainClass = mainClassName(id, sources);
        Map<String, String> renames = Map.of(
                OLD_PACKAGE, pkg,
                OLD_PACKAGE.replace('.', '/'), pkg.replace('.', '/'),
                OLD_CLASS, mainClass,
                "Example Mod", name, // Creative tab title in en_us.json
                OLD_ID, id);

        for (Path file : sources.keySet()) {
            Files.delete(file);
        }
        for (Map.Entry<Path, byte[]> source : sources.entrySet()) {
            Path target = Path.of(rename(source.getKey().toString().replace('\\', '/'), renames));
            byte[] content = source.getValue();
            if (isText(target)) {
                content = rename(new String(content, StandardCharsets.UTF_8), renames).getBytes(StandardCharsets.UTF_8);
            }
            Files.createDirectories(target.getParent());
            Files.write(target, content);
        }
        for (Path root : SOURCE_ROOTS) {
            deleteEmptyDirectories(root);
        }

        properties = setProperty(properties, "mod_id", id);
        properties = setProperty(properties, "mod_name", name);
        properties = setProperty(properties, "mod_author", author);
        properties = setProperty(properties, "mod_license", "All-Rights-Reserved");
        properties = setProperty(properties, "maven_group", pkg);
        properties = setProperty(properties, "archives_name", id.replace('_', '-'));
        Files.writeString(PROPERTIES, properties);

        // The template itself is CC0. Your mod is yours: reserve all rights until you choose a license.
        Files.writeString(LICENSE, "Copyright (c) " + Year.now() + " " + author + "\nAll rights reserved.\n");
        // The donation link belongs to the template author, not to your mod
        Files.deleteIfExists(Path.of(".github/FUNDING.yml"));
        // These workflows serve the template author: their Discord feed and the template's own test
        Files.deleteIfExists(Path.of(".github/workflows/discord_notify.yml"));
        Files.deleteIfExists(Path.of(".github/workflows/template_check.yml"));

        System.out.println("Done! Main class: " + pkg + "." + mainClass);
        System.out.println("Next steps:");
        System.out.println("  1. Set mod_description in gradle.properties.");
        System.out.println("  2. Choose a license: LICENSE.txt and mod_license are now 'All rights reserved'.");
        System.out.println("  3. Delete SetupMod.java and run: ./gradlew build");
    }

    /** my_mod becomes MyMod, with a "Mod" suffix if the template already uses that name (e.g. Item). */
    private static String mainClassName(String id, Map<Path, byte[]> sources) {
        String className = Stream.of(id.split("_"))
                .filter(part -> !part.isEmpty())
                .map(part -> Character.toUpperCase(part.charAt(0)) + part.substring(1))
                .collect(Collectors.joining());
        String code = sources.entrySet().stream()
                .filter(source -> source.getKey().toString().endsWith(".java"))
                .map(source -> new String(source.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("\n"));
        while (Pattern.compile("\\b" + className + "\\b").matcher(code).find()) {
            className += "Mod";
        }
        return className;
    }

    /** Replaces all placeholders in a single pass, so a new value is never replaced again. */
    private static String rename(String text, Map<String, String> renames) {
        String pattern = renames.keySet().stream().map(Pattern::quote).collect(Collectors.joining("|"));
        return Pattern.compile(pattern).matcher(text)
                .replaceAll(match -> Matcher.quoteReplacement(renames.get(match.group())));
    }

    private static String setProperty(String properties, String key, String value) {
        // Gradle reads gradle.properties as ISO-8859-1, so other characters need a unicode escape
        String escaped = value.chars()
                .mapToObj(c -> c < 128 ? String.valueOf((char) c) : String.format("\\u%04x", c))
                .collect(Collectors.joining());
        Matcher line = Pattern.compile("(?m)^" + key + "=.*$").matcher(properties);
        if (!line.find()) {
            fail("Property '" + key + "' not found in gradle.properties.");
        }
        return line.replaceFirst(Matcher.quoteReplacement(key + "=" + escaped));
    }

    private static boolean isText(Path file) {
        return file.toString().matches(".*\\.(java|kt|json|toml|accesswidener|mcmeta)");
    }

    private static List<Path> walk(Path root) throws IOException {
        try (Stream<Path> files = Files.walk(root)) {
            return files.collect(Collectors.toCollection(ArrayList::new));
        }
    }

    private static void deleteEmptyDirectories(Path root) throws IOException {
        if (!Files.isDirectory(root)) {
            return;
        }
        List<Path> paths = walk(root);
        Collections.reverse(paths); // Children come before their parents
        for (Path path : paths) {
            if (Files.isDirectory(path)) {
                try (Stream<Path> children = Files.list(path)) {
                    if (children.findAny().isPresent()) {
                        continue;
                    }
                }
                Files.delete(path);
            }
        }
    }

    private static void fail(String message) {
        System.err.println(message);
        System.exit(1);
    }
}
