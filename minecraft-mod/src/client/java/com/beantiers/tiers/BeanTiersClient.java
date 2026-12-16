package com.beantiers.tiers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class BeanTiersClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("Bean Tiers");
    private static final String SUPABASE_URL = "https://dnrmkansylofffavzegj.supabase.co";
    private static final String SUPABASE_PUBLIC_KEY = "sb_publishable_iAUtMq2fROBlNbmmW-kPlw_OvpTs01Z";
    private static final URI ROSTER_URI = URI.create(
            SUPABASE_URL + "/rest/v1/bean_tierlist?select=players&id=eq.1"
    );
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private static final ScheduledExecutorService REFRESHER =
            Executors.newSingleThreadScheduledExecutor(task -> {
                Thread thread = new Thread(task, "bean-tiers-roster-refresh");
                thread.setDaemon(true);
                return thread;
            });
    private static final AtomicReference<Map<String, List<TierAssignment>>> ROSTER =
            new AtomicReference<>(Map.of());

    @Override
    public void onInitializeClient() {
        REFRESHER.scheduleWithFixedDelay(
                BeanTiersClient::refreshRoster,
                0,
                5,
                TimeUnit.MINUTES
        );
    }

    public static List<TierAssignment> tiersFor(String username) {
        return ROSTER.get().getOrDefault(username.toLowerCase(Locale.ROOT), List.of());
    }

    private static void refreshRoster() {
        HttpRequest request = HttpRequest.newBuilder(ROSTER_URI)
                .timeout(Duration.ofSeconds(20))
                .header("apikey", SUPABASE_PUBLIC_KEY)
                .header("Authorization", "Bearer " + SUPABASE_PUBLIC_KEY)
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = HTTP_CLIENT.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if (response.statusCode() != 200) {
                LOGGER.warn("Could not load the tier roster (HTTP {}).", response.statusCode());
                return;
            }
            ROSTER.set(parseRoster(response.body()));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOGGER.warn("Tier roster refresh was interrupted.", exception);
        } catch (IOException | JsonParseException | IllegalStateException exception) {
            LOGGER.warn("Could not refresh the tier roster.", exception);
        }
    }

    private static Map<String, List<TierAssignment>> parseRoster(String json) {
        JsonArray rows = JsonParser.parseString(json).getAsJsonArray();
        Map<String, List<TierAssignment>> roster = new HashMap<>();
        for (JsonElement rowElement : rows) {
            JsonObject row = rowElement.getAsJsonObject();
            JsonArray players = row.getAsJsonArray("players");
            if (players == null) {
                continue;
            }
            for (JsonElement playerElement : players) {
                JsonObject player = playerElement.getAsJsonObject();
                String username = readString(player, "username");
                String mode = readString(player, "mode");
                String tier = readString(player, "tier");
                if (username.isBlank() || mode.isBlank() || tier.isBlank()) {
                    continue;
                }
                roster.computeIfAbsent(username.toLowerCase(Locale.ROOT), ignored -> new ArrayList<>())
                        .add(new TierAssignment(mode, tier));
            }
        }

        Map<String, List<TierAssignment>> immutableRoster = new HashMap<>();
        roster.forEach((username, assignments) ->
                immutableRoster.put(username, List.copyOf(assignments))
        );
        return Map.copyOf(immutableRoster);
    }

    private static String readString(JsonObject object, String property) {
        JsonElement value = object.get(property);
        return value != null && value.isJsonPrimitive() ? value.getAsString().trim() : "";
    }

    public record TierAssignment(String mode, String tier) {
    }
}
