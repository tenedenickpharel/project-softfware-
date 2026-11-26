
package de.ostfalia.application.views.bike;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public class SpeedChart extends VerticalLayout {

    private static final int LEFT = 70;
    private static final int RIGHT = 850;
    private static final int TOP = 65;
    private static final int BOTTOM = 270;

    private final NavigableMap<Integer, Double> bike1 =
            new TreeMap<>();

    private final NavigableMap<Integer, Double> bike2 =
            new TreeMap<>();

    private final Image image = new Image();

    private final Span hint = new Span(
            "Das Diagramm erscheint nach der ersten Fahrtminute.");

    private boolean secondBikeEnabled;

    public SpeedChart() {

        setWidthFull();
        setPadding(true);
        setSpacing(true);

        getStyle()
                .set("background-color", "white")
                .set("border", "1px solid #dce2e8")
                .set("border-radius", "10px");

        image.setWidthFull();

        image.getStyle()
                .set("max-width", "950px")
                .set("height", "auto");

        image.setAlt(
                "Zeit-Geschwindigkeitsdiagramm für beide Fahrräder");

        image.setVisible(false);

        add(
                new H3("Zeit-Geschwindigkeitsdiagramm"),
                hint,
                image
        );
    }

    public void reset(boolean useSecondBike) {

        bike1.clear();
        bike2.clear();

        secondBikeEnabled = useSecondBike;

        render();
    }

    public void addMinute(
            int bikeNumber,
            int minuteNumber,
            double speedKmh) {

        if (minuteNumber < 1
                || !Double.isFinite(speedKmh)
                || speedKmh < 0) {
            return;
        }

        if (bikeNumber == 1) {

            bike1.put(minuteNumber, speedKmh);

        } else if (bikeNumber == 2
                && secondBikeEnabled) {

            bike2.put(minuteNumber, speedKmh);
        }

        render();
    }

    private void render() {

        if (bike1.isEmpty() && bike2.isEmpty()) {

            image.setVisible(false);

            hint.setText(
                    "Das Diagramm erscheint nach der ersten Fahrtminute.");

            return;
        }

        hint.setText(
                "X-Achse: Minuten seit Start. "
                        + "Y-Achse: Geschwindigkeit in km/h.");

        String svg = buildSvg();

        String base64 = Base64.getEncoder()
                .encodeToString(
                        svg.getBytes(StandardCharsets.UTF_8));

        image.setSrc(
                "data:image/svg+xml;base64," + base64);

        image.setVisible(true);
    }

    private String buildSvg() {

        int lastMinute = Math.max(
                bike1.isEmpty() ? 0 : bike1.lastKey(),
                bike2.isEmpty() ? 0 : bike2.lastKey()
        );

        double maxSpeed = 0;

        for (double value : bike1.values()) {
            maxSpeed = Math.max(maxSpeed, value);
        }

        for (double value : bike2.values()) {
            maxSpeed = Math.max(maxSpeed, value);
        }

        double scaleMax = Math.max(
                5,
                Math.ceil(maxSpeed / 5.0) * 5.0
        );

        StringBuilder svg = new StringBuilder();

        svg.append(
                "<svg xmlns=\"http://www.w3.org/2000/svg\" "
                        + "viewBox=\"0 0 900 325\">");

        svg.append(
                "<rect width=\"900\" height=\"325\" "
                        + "fill=\"white\"/>");

        svg.append(
                "<text x=\"70\" y=\"30\" font-size=\"15\" "
                        + "fill=\"#334155\">"
                        + "Geschwindigkeit (km/h)</text>");

        svg.append(
                "<line x1=\"530\" y1=\"25\" "
                        + "x2=\"558\" y2=\"25\" "
                        + "stroke=\"#2563eb\" stroke-width=\"3\"/>"
                        + "<text x=\"565\" y=\"30\" "
                        + "font-size=\"14\">Fahrrad 1</text>");

        if (secondBikeEnabled) {

            svg.append(
                    "<line x1=\"685\" y1=\"25\" "
                            + "x2=\"713\" y2=\"25\" "
                            + "stroke=\"#ea580c\" "
                            + "stroke-width=\"3\"/>"
                            + "<text x=\"720\" y=\"30\" "
                            + "font-size=\"14\">Fahrrad 2</text>");
        }

        // Geschwindigkeitsachse
        for (int i = 0; i <= 4; i++) {

            double speed = scaleMax * i / 4.0;

            double y = BOTTOM
                    - (BOTTOM - TOP) * i / 4.0;

            svg.append(String.format(
                    Locale.US,
                    "<line x1=\"%d\" y1=\"%.1f\" "
                            + "x2=\"%d\" y2=\"%.1f\" "
                            + "stroke=\"#e2e8f0\"/>",
                    LEFT, y, RIGHT, y
            ));

            svg.append(String.format(
                    Locale.US,
                    "<text x=\"60\" y=\"%.1f\" "
                            + "font-size=\"12\" "
                            + "text-anchor=\"end\">%.1f</text>",
                    y + 4, speed
            ));
        }

        // Minutenachse
        for (int minute = 1;
             minute <= lastMinute;
             minute++) {

            double x = xPosition(
                    minute,
                    lastMinute);

            svg.append(String.format(
                    Locale.US,
                    "<text x=\"%.1f\" y=\"290\" "
                            + "font-size=\"12\" "
                            + "text-anchor=\"middle\">%d</text>",
                    x, minute
            ));
        }

        svg.append(
                "<text x=\"460\" y=\"315\" "
                        + "font-size=\"14\" "
                        + "text-anchor=\"middle\">"
                        + "Minute seit Fahrtbeginn</text>");

        drawSeries(
                svg,
                bike1,
                "#2563eb",
                lastMinute,
                scaleMax
        );

        if (secondBikeEnabled) {

            drawSeries(
                    svg,
                    bike2,
                    "#ea580c",
                    lastMinute,
                    scaleMax
            );
        }

        svg.append("</svg>");

        return svg.toString();
    }

    private void drawSeries(
            StringBuilder svg,
            Map<Integer, Double> points,
            String color,
            int lastMinute,
            double scaleMax) {

        if (points.isEmpty()) {
            return;
        }

        StringBuilder coordinates =
                new StringBuilder();

        for (Map.Entry<Integer, Double> entry
                : points.entrySet()) {

            double x = xPosition(
                    entry.getKey(),
                    lastMinute);

            double y = BOTTOM
                    - entry.getValue() / scaleMax
                    * (BOTTOM - TOP);

            coordinates.append(String.format(
                    Locale.US,
                    "%.1f,%.1f ",
                    x, y
            ));
        }

        svg.append("<polyline points=\"")
                .append(coordinates)
                .append("\" fill=\"none\" stroke=\"")
                .append(color)
                .append("\" stroke-width=\"3\"");

        // Fahrrad 2 gestrichelt zeichnen
        if ("#ea580c".equals(color)) {
            svg.append(" stroke-dasharray=\"8 5\"");
        }

        svg.append("/>");

        for (Map.Entry<Integer, Double> entry
                : points.entrySet()) {

            double x = xPosition(
                    entry.getKey(),
                    lastMinute);

            double y = BOTTOM
                    - entry.getValue() / scaleMax
                    * (BOTTOM - TOP);

            svg.append(String.format(
                    Locale.US,
                    "<circle cx=\"%.1f\" cy=\"%.1f\" "
                            + "r=\"4.5\" fill=\"%s\"/>",
                    x, y, color
            ));
        }
    }

    private double xPosition(
            int minute,
            int lastMinute) {

        if (lastMinute == 1) {
            return (LEFT + RIGHT) / 2.0;
        }

        return LEFT
                + (minute - 1.0)
                * (RIGHT - LEFT)
                / (lastMinute - 1.0);
    }
}
