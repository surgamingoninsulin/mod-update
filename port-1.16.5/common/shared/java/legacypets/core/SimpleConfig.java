package legacypets.core;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** config/<modid>.properties: read once at start; missing keys are written back with their default and comment. */
public class SimpleConfig {
    private final Path file;
    private final Properties props = new Properties();
    private final StringBuilder out = new StringBuilder();
    private boolean changed;

    public SimpleConfig(String modid) {
        file = Platform.INSTANCE.configDir().resolve(modid + ".properties");
        if (Files.exists(file)) try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) { props.load(r); } catch (IOException ignored) { }
    }

    public boolean getBoolean(String key, boolean def, String comment) { return Boolean.parseBoolean(get(key, String.valueOf(def), comment)); }

    public int getInt(String key, int def, int min, int max, String comment) {
        try { return Math.max(min, Math.min(max, Integer.parseInt(get(key, String.valueOf(def), comment + " (" + min + "-" + max + ")").trim()))); }
        catch (NumberFormatException e) { return def; }
    }

    private String get(String key, String def, String comment) {
        String v = props.getProperty(key);
        if (v == null) { v = def; changed = true; }
        out.append("# ").append(comment).append('\n').append(key).append('=').append(v).append("\n\n");
        return v;
    }

    /** Writes the file if a key was missing. */
    public void save() {
        if (!changed) return;
        try { Files.createDirectories(file.getParent()); try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) { w.write(out.toString()); } }
        catch (IOException ignored) { }
    }
}
