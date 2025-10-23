package dev.hensil;

import com.google.gson.JsonObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.net.URI;
import java.net.URL;
import java.util.Objects;

public final class Actor {

    // Static initializers

    static @NotNull Actor deserialize(@NotNull JsonObject object) {
        try {
            int id = object
                    .getAsJsonPrimitive("id")
                    .getAsInt();

            @NotNull String login = object
                    .getAsJsonPrimitive("login")
                    .getAsString();

            @NotNull URL url = URI.create(object
                    .getAsJsonPrimitive("url")
                    .getAsString())
                    .toURL();

            return new Actor(id, login, url);
        } catch (Throwable e) {
            throw new RuntimeException("Cannot deserialize a actor with json", e);
        }
    }

    // Objects

    private final long id;
    private final @NotNull String username;
    private final @NotNull URL url;

    private Actor(long id, @NotNull String username, @NotNull URL url) {
        this.id = id;
        this.username = username;
        this.url = url;
    }

    public long getId() {
        return id;
    }

    public @NotNull String getUsername() {
        return username;
    }

    public @NotNull URL getUrl() {
        return url;
    }

    @Override
    public @NotNull String toString() {
        return username;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        @NotNull Actor actor = (Actor) o;
        return id == actor.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}