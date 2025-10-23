package dev.hensil.main;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.hensil.Activity;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Locale;
import java.util.Scanner;

public final class Main {

    // Static initializers

    static {
        try {
            Class.forName(Activity.class.getName());
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        @NotNull Scanner scanner = new Scanner(System.in);
        scanner.useLocale(Locale.US);

        try (@NotNull HttpClient client = HttpClient.newHttpClient()) {
            while (true) {
                System.out.print("\nUsername: ");
                @NotNull String input = scanner.nextLine();
                if (input.equalsIgnoreCase("exit")) {
                    break;
                }

                @NotNull HttpRequest request = HttpRequest
                        .newBuilder()
                        .uri(URI.create("https://api.github.com/users/" + input + "/events"))
                        .build();

                @NotNull HttpResponse<@NotNull String> response = client.send(
                        request, HttpResponse.BodyHandlers.ofString()
                );

                @NotNull JsonElement element = JsonParser.parseString(response.body());
                if (element instanceof JsonArray array) {
                    if (array.isEmpty()) {
                        System.err.println("Name not founded");
                        continue;
                    }

                    @NotNull Activity @NotNull [] activities = Activity.deserialize(array);
                    if (activities.length == 0) {
                        System.out.println("No one activities");
                    } else for (@NotNull Activity activity : activities) {
                        System.out.println(activity);
                    }
                } else {
                    @NotNull JsonObject object = element.getAsJsonObject();
                    @NotNull String message = object.get("message").getAsString();
                    System.err.println("A error occurred: " + message);
                }
            }
        }
    }

    // Objects

    public Main() {
        throw new UnsupportedOperationException();
    }
}
