
package de.ostfalia.application.views.talsperren;

import com.storedobject.chart.*;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import de.ostfalia.application.data.entity.Talsperre;
import de.ostfalia.application.data.service.TalsperrenService;
import de.ostfalia.application.data.service.ZuflussExtremaService;
import de.ostfalia.application.data.service.ZuflussExtremaResult;
import de.ostfalia.application.views.BasicLayout;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Route(value = "/detail")
@PageTitle("detailseite")
public class TalsperreDetail extends BasicLayout
        implements HasUrlParameter<String> {

    private TalsperrenService service;
    private Talsperre talsperre;

    @Override
    public void setParameter(BeforeEvent event, String name) {

        this.service = new TalsperrenService();
        this.talsperre = service.past14Days(name);

        // Graph und Extrema-Ergebnisse anzeigen
        Div content = new Div();
        content.setWidthFull();

        content.add(soChart());
        content.add(createExtremaSection());

        setContent(content);

        this.getTitle().setText("Detailseite");
    }

    // Zeigt Minimum und Maximum unter dem Graphen an
    private Div createExtremaSection() {

        Div section = new Div();
        section.getStyle()
                .set("padding", "20px")
                .set("margin-top", "20px");

        section.add(new H3("Zufluss: Minimum und Maximum"));

        ZuflussExtremaResult result =
                ZuflussExtremaService.calculate(
                        talsperre.getInflowValues()
                );

        if (result == null) {
            section.add(new Paragraph(
                    "Keine gültigen Zufluss-Messwerte vorhanden."
            ));
            return section;
        }

        section.add(new Paragraph(
                "Minimum: " + result.minimum()
        ));

        section.add(new Paragraph(
                "Erstes Minimum: "
                        + formatTime(result.minimumFirstTime())
        ));

        section.add(new Paragraph(
                "Letztes Minimum: "
                        + formatTime(result.minimumLastTime())
        ));

        section.add(new Paragraph(
                "Maximum: " + result.maximum()
        ));

        section.add(new Paragraph(
                "Erstes Maximum: "
                        + formatTime(result.maximumFirstTime())
        ));

        section.add(new Paragraph(
                "Letztes Maximum: "
                        + formatTime(result.maximumLastTime())
        ));

        return section;
    }

    // Zeit in deutscher Zeitzone anzeigen
    private String formatTime(Instant instant) {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
                        .withZone(ZoneId.of("Europe/Berlin"));

        return formatter.format(instant);
    }

    public SOChart soChart() {

        SOChart soChart = new SOChart();
        soChart.setSize("100%", "500px");

        soChart.add(new Title(
                this.talsperre.captializedName()
                        + " 14 Tage Übersicht"
        ));

        TimeData xValues = new TimeData();
        Data abgabe = new Data();
        Data zufluss = new Data();
        Data inhalt = new Data();

        this.talsperre.getInflowValues().forEach(record -> {
            zufluss.add(record.getValue());
            xValues.add(LocalDateTime.ofInstant(
                    record.getTime(),
                    ZoneId.of("Europe/Berlin")
            ));
        });

        this.talsperre.getOutflowValues().forEach(record -> {
            abgabe.add(record.getValue());
            xValues.add(LocalDateTime.ofInstant(
                    record.getTime(),
                    ZoneId.of("Europe/Berlin")
            ));
        });

        this.talsperre.getStorageValues().forEach(record -> {
            inhalt.add(record.getValue());
            xValues.add(LocalDateTime.ofInstant(
                    record.getTime(),
                    ZoneId.of("Europe/Berlin")
            ));
        });

        LineChart lineAbgabe = new LineChart(xValues, abgabe);
        lineAbgabe.setName("Wasserabgabe");

        LineChart lineZufluss = new LineChart(xValues, zufluss);
        lineZufluss.setName("Zufluss");

        LineChart lineInhalt = new LineChart(xValues, inhalt);
        lineInhalt.setName("Inhalt");

        XAxis xAxis = new XAxis(DataType.DATE);
        xAxis.setName("Tag");

        YAxis yAxis = new YAxis(DataType.NUMBER);
        yAxis.setName("Wassermenge");

        RectangularCoordinate rc =
                new RectangularCoordinate(xAxis, yAxis);

        lineAbgabe.plotOn(rc);
        lineZufluss.plotOn(rc);
        lineInhalt.plotOn(rc);

        soChart.add(lineAbgabe);
        soChart.add(lineZufluss);
        soChart.add(lineInhalt);

        return soChart;
    }
}
