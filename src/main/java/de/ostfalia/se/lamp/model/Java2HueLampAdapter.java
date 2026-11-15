package de.ostfalia.se.lamp.model;

import java.awt.Color;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;
import org.json.JSONObject;

/**
 * Adapts the Hue Bridge HTTP API exposed by the Raspberry Pi proxy to ILamp.
 * The proxy adds the Bridge token, so this class must never contain that token.
 */
public class Java2HueLampAdapter implements ILamp {

    private final HttpClient httpClient;
    private final URI lightStateUri;
    private final URI lightUri;

    /**
     * Uses the group's Pi and lamp values prepared for this project.
     * These can be overridden with -Dhue.pi.ip=... and -Dhue.light.id=...
     */
    public Java2HueLampAdapter() {
        this(
                System.getProperty("hue.pi.ip", "172.27.22.1"),
                Integer.getInteger("hue.light.id", 7)
        );
    }

    public Java2HueLampAdapter(String piIp, int lightId) {
        Objects.requireNonNull(piIp, "piIp must not be null");
        if (piIp.isBlank()) {
            throw new IllegalArgumentException("piIp must not be blank");
        }
        if (lightId < 1) {
            throw new IllegalArgumentException("lightId must be a positive number");
        }

        String baseUrl = piIp.trim();
        if (!baseUrl.startsWith("http://") && !baseUrl.startsWith("https://")) {
            baseUrl = "http://" + baseUrl;
        }
        while (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        this.lightStateUri = URI.create(baseUrl + "/api/lights/" + lightId + "/state");
        this.lightUri = URI.create(baseUrl + "/api/lights/" + lightId);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Override
    public void switchOn() throws IOException {
        sendState("{\"on\":true}");
    }

    @Override
    public void switchOn(Color color) throws IOException {
        sendState(colorState(color, true));
    }

    @Override
    public void switchOff() throws IOException {
        sendState("{\"on\":false}");
    }

    @Override
    public void setColor(Color color) throws IOException {
        sendState(colorState(color, false));
    }

    private static String colorState(Color color, boolean turnOn) {
        Objects.requireNonNull(color, "color must not be null");

        float[] hsb = Color.RGBtoHSB(
                color.getRed(),
                color.getGreen(),
                color.getBlue(),
                null
        );
        int hue = Math.round(hsb[0] * 65_535);
        int saturation = Math.round(hsb[1] * 254);

        if (turnOn) {
            return "{\"on\":true,\"hue\":" + hue + ",\"sat\":" + saturation + "}";
        }
        return "{\"hue\":" + hue + ",\"sat\":" + saturation + "}";
    }

    private void sendState(String jsonBody) throws IOException {
        HttpRequest request = HttpRequest.newBuilder(lightStateUri)
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        final HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Hue request was interrupted", exception);
        }

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Hue proxy returned HTTP " + response.statusCode());
        }
        if (response.body().contains("\"error\"")) {
            throw new IOException("Hue Bridge rejected the request: " + response.body());
        }
    }

    @Override
    public void switchOn(float intensity) throws IOException {
        sendState("{\"on\":true,\"bri\":" + toHueBrightness(intensity) + "}");
    }

    @Override
    public void setIntensity(float intensity) throws IOException {
        sendState("{\"bri\":" + toHueBrightness(intensity) + "}");
    }

    @Override
    public Color getColor() throws IOException {
        JSONObject state = readState();
        float hue = state.getInt("hue") / 65_535.0f;
        float saturation = state.getInt("sat") / 254.0f;
        return Color.getHSBColor(hue, saturation, 1.0f);
    }

    @Override
    public float getIntensity() throws IOException {
        return readState().getInt("bri") / 254.0f;
    }

    @Override
    public boolean getState() throws IOException {
        return readState().getBoolean("on");
    }

    private static int toHueBrightness(float intensity) {
        if (!Float.isFinite(intensity) || intensity < 0.0f || intensity > 1.0f) {
            throw new IllegalArgumentException("intensity must be between 0.0 and 1.0");
        }
        // Hue's bri range is 1..254. Keep the lamp on at the minimum for intensity 0,
        // matching ILamp's documented implementation-defined zero behavior.
        return Math.max(1, Math.round(intensity * 254));
    }

    private JSONObject readState() throws IOException {
        HttpRequest request = HttpRequest.newBuilder(lightUri)
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        final HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Hue request was interrupted", exception);
        }

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Hue proxy returned HTTP " + response.statusCode());
        }
        try {
            JSONObject light = new JSONObject(response.body());
            if (light.has("error")) {
                throw new IOException("Hue Bridge rejected the request: " + response.body());
            }
            return light.getJSONObject("state");
        } catch (org.json.JSONException exception) {
            throw new IOException("Hue Bridge returned an invalid light response", exception);
        }
    }
}
