package dev.hensil;

import com.google.gson.JsonObject;
import org.jetbrains.annotations.NotNull;

import java.net.URI;
import java.net.URL;
import java.util.Objects;

public final class Repository {

    // Static initializers

    static @NotNull Repository deserialize(@NotNull JsonObject object) {
        try {
            int id = object
                    .getAsJsonPrimitive("id")
                    .getAsInt();

            @NotNull String name = object
                    .getAsJsonPrimitive("name")
                    .getAsString();

            @NotNull URL url = URI.create(object
                    .getAsJsonPrimitive("url")
                    .getAsString())
                    .toURL();

            return new Repository(id, name, url);
        } catch (Throwable e) {
            throw new RuntimeException("Cannot deserialize a actor with json", e);
        }
    }

    // Objects

    private final long id;
    private final @NotNull String name;
    private final @NotNull URL url;

    private Repository(long id, @NotNull String name, @NotNull URL url) {
        this.id = id;
        this.name = name;
        this.url = url;
    }

    public long getId() {
        return id;
    }

    public @NotNull String getName() {
        return name;
    }

    public @NotNull URL getUrl() {
        return url;
    }

    @Override
    public @NotNull String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Repository that = (Repository) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}