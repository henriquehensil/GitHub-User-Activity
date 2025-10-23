package dev.hensil;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class Activity {

    // Static initializers

    private static final @NotNull Map<@NotNull String, @NotNull Method> deserializers = new HashMap<>();

    static {
        @NotNull Class<?> @NotNull [] classes = Activity.class.getDeclaredClasses();
        for (@NotNull Class<?> c : classes) {
            if (Activity.class.isAssignableFrom(c)) {
                @Nullable EventName name = c.getDeclaredAnnotation(EventName.class);
                if (name == null) {
                    throw new RuntimeException("No annotation is present for " + c.getSimpleName());
                } else try {
                    @NotNull Method method = c.getDeclaredMethod("deserialize", JsonObject.class);
                    method.setAccessible(true);
                    deserializers.put(name.name(), method);
                } catch (NoSuchMethodException e) {
                    throw new RuntimeException("No deserialize() present for " + c.getSimpleName());
                }
            }
        }
    }

    public static @NotNull Activity @NotNull [] deserialize(@NotNull JsonArray array) {
        @NotNull List<@NotNull Activity> activities = new ArrayList<>();

        for (@NotNull JsonElement element : array) try {
            @NotNull JsonObject object = element.getAsJsonObject();
            @NotNull String type = object.get("type").getAsString();

            @Nullable Method deserializer = deserializers.get(type);
            if (deserializer != null) {
                @NotNull Activity activity = (Activity) deserializer.invoke(null, object);
                activities.add(activity);
            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Cannot deserialize json", e);
        } catch (Throwable e) {
            throw new RuntimeException("A error occurred with json", e);
        }

        return activities.toArray(Activity[]::new);
    }

    // Objects

    private final @NotNull Actor actor;
    private final @NotNull Repository repository;
    private final @NotNull OffsetDateTime time;

    public Activity(@NotNull Actor actor, @NotNull Repository repository, @NotNull OffsetDateTime time) {
        this.actor = actor;
        this.repository = repository;
        this.time = time;
    }

    public @NotNull Actor getActor() {
        return actor;
    }

    public @NotNull Repository getRepository() {
        return repository;
    }

    public @NotNull OffsetDateTime getTime() {
        return time;
    }

    // Abstract

    @Override
    public abstract @NotNull String toString();

    // Annotation

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    private @interface EventName {

        @NotNull String name();
    }

    // Classes

    @EventName(name = "CreateEvent")
    public static final class Create extends Activity {

        // Static initializers

        private static @NotNull Create deserialize(@NotNull JsonObject object) {
            try {
                @NotNull Type type = Type.valueOf(object
                        .get("payload")
                        .getAsJsonObject()
                        .get("ref_type")
                        .getAsString()
                        .toUpperCase()
                );

                @NotNull Actor actor = Actor.deserialize(
                        object.getAsJsonObject("actor")
                );

                @NotNull Repository repository = Repository.deserialize(
                        object.getAsJsonObject("repo")
                );

                @NotNull OffsetDateTime time = OffsetDateTime.parse(object
                        .getAsJsonPrimitive("created_at")
                        .getAsString()
                );

                return new Create(actor, repository, time, type);
            } catch (Throwable e) {
                throw new RuntimeException("Cannot deserialize a actor with json", e);
            }
        }

        // Objects

        private final @NotNull Type type;

        private Create(
                @NotNull Actor actor,
                @NotNull Repository repository,
                @NotNull OffsetDateTime time,
                @NotNull Type type
        ) {
            super(actor, repository, time);
            this.type = type;
        }

        @Override
        public @NotNull String toString() {
            @NotNull String at = "at " + this.getTime();

            if (type == Type.REPOSITORY) {
                return "Create the " + getRepository() + " repository " + at;
            } else if (type == Type.BRANCH) {
                return "Create an branch on " + getRepository() + " repository " + at;
            } else if (type == Type.TAG) {
                return "Create the tag on " + getRepository() + " repository " + at;
            }

            return "Cannot read the activity internally";
        }

        // Classes

        public enum Type {
            BRANCH,
            TAG,
            REPOSITORY
        }
    }

    @EventName(name = "DeleteEvent")
    public static final class Delete extends Activity {

        // Static initializers

        private static @NotNull Delete deserialize(@NotNull JsonObject object) {
            try {
                @NotNull Type type = Type.valueOf(object
                        .get("payload")
                        .getAsJsonObject()
                        .get("ref_type")
                        .getAsString()
                        .toUpperCase()
                );

                @NotNull Actor actor = Actor.deserialize(
                        object.getAsJsonObject("actor")
                );

                @NotNull Repository repository = Repository.deserialize(
                        object.getAsJsonObject("repo")
                );

                @NotNull OffsetDateTime time = OffsetDateTime.parse(object
                        .getAsJsonPrimitive("created_at")
                        .getAsString()
                );

                return new Delete(actor, repository, time, type);
            } catch (Throwable e) {
                throw new RuntimeException("Cannot deserialize a actor with json", e);
            }
        }

        // Objects

        private final @NotNull Type type;

        public Delete(
                @NotNull Actor actor,
                @NotNull Repository repository,
                @NotNull OffsetDateTime time,
                @NotNull Type type
        ) {
            super(actor, repository, time);
            this.type = type;
        }

        @Override
        public @NotNull String toString() {
            @NotNull String at = "at " + this.getTime();

            if (type == Type.REPOSITORY) {
                return "Delete the " + getRepository() + " repository " + at;
            } else if (type == Type.BRANCH) {
                return "Delete an branch on " + getRepository() + " repository " + at;
            } else if (type == Type.TAG) {
                return "Delete am tag on " + getRepository() + " repository " + at;
            }

            return "Cannot read the activity internally";
        }

        // Classes

        public enum Type {
            BRANCH,
            TAG,
            REPOSITORY
        }
    }

    @EventName(name = "PushEvent")
    public static final class Push extends Activity {

        // Static initializers

        private static @NotNull Push deserialize(@NotNull JsonObject object) {
            try {
                @NotNull Actor actor = Actor.deserialize(
                        object.getAsJsonObject("actor")
                );

                @NotNull Repository repository = Repository.deserialize(
                        object.getAsJsonObject("repo")
                );

                @NotNull OffsetDateTime time = OffsetDateTime.parse(object
                        .getAsJsonPrimitive("created_at")
                        .getAsString()
                );

                return new Push(actor, repository, time);
            } catch (Throwable e) {
                throw new RuntimeException("Cannot deserialize a actor with json", e);
            }
        }

        // Objects

        private Push(
                @NotNull Actor actor,
                @NotNull Repository repository,
                @NotNull OffsetDateTime time
        ) {
            super(actor, repository, time);
        }

        @Override
        public @NotNull String toString() {
            return "Pushed on the " + getRepository() + " repository at " + getTime();
        }
    }
}