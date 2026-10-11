package de.ostfalia.application.views.talsperren;

import com.storedobject.chart.*;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import de.ostfalia.application.data.entity.Talsperre;
import de.ostfalia.application.data.records.TalsperreRecord;
import de.ostfalia.application.data.service.TalsperrenService;
import de.ostfalia.application.views.BasicLayout;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Route(value = "/detail")
@PageTitle("detailseite")
public class TalsperreDetail extends BasicLayout implements HasUrlParameter<String> {
    private TalsperrenService service;
    private Talsperre talsperre;
    private String talsperrenName;
    private VerticalLayout layout;

    private final DatePicker startDate = new DatePicker("Anfangsdatum");
    private final DatePicker endDate = new DatePicker("Enddatum");

    private final VerticalLayout minMaxInfoLayout = new VerticalLayout();

    @Override
    public void setParameter(BeforeEvent event, String name) {
        this.service = new TalsperrenService();
        this.talsperrenName = name;
        this.talsperre = service.past14Days(name);

        startDate.addValueChangeListener(dateChangeEvent -> validateDates());
        endDate.addValueChangeListener(dateChangeEvent -> validateDates());

        this.layout = new VerticalLayout(startDate, endDate);
        setContent(layout);
        this.getTitle().setText("Detailseite");

        updateView();
    }

    private void validateDates() {
        if(startDate.getValue() != null && endDate.getValue() != null) {
            LocalDate start = startDate.getValue();
            LocalDate end = endDate.getValue();

            long days = ChronoUnit.DAYS.between(start, end);
            LocalDate earliestDate = LocalDate.now().minusMonths(9);

            if (days >= 3 && days <= 30
                    && !start.isBefore(earliestDate)
                    && !end.isAfter(LocalDate.now())) {
                this.talsperre = service.getByDateRange(talsperrenName, start, end);
                updateView();
            } else {
                layout.removeAll();
                layout.add(startDate, endDate);

                if (days < 3) {
                    Notification.show("Ungültiger Zeitraum! Der Zeitraum muss mindestens 3 Tage betragen.");
                } else if (days > 30) {
                    Notification.show("Ungültiger Zeitraum! Der Zeitraum darf höchstens 30 Tage betragen.");
                } else {
                    Notification.show("Ungültiger Zeitraum! Bitte wählen Sie 3 bis 30 Tage innerhalb der letzten 9 Monate.");
                }
            }
        } else {
            layout.removeAll();
            layout.add(startDate, endDate);
        }
    }

    private void updateView() {
        layout.removeAll();
        calculateMinMax();
        layout.add(startDate, endDate, soChart(), minMaxInfoLayout);
    }

    private void calculateMinMax() {
        minMaxInfoLayout.removeAll();
        minMaxInfoLayout.setSpacing(false);
        minMaxInfoLayout.setPadding(true);

        List<TalsperreRecord> inflow = this.talsperre.getInflowValues();
        if (inflow == null || inflow.isEmpty()) return;

        BigDecimal minValue = inflow.stream()
                .map(TalsperreRecord::getValue)
                .min(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);

        BigDecimal maxValue = inflow.stream()
                .map(TalsperreRecord::getValue)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);

        List<TalsperreRecord> minRecords = inflow.stream()
                .filter(r -> r.getValue().compareTo(minValue) == 0)
                .sorted(Comparator.comparing(TalsperreRecord::getTime))
                .toList();

        List<TalsperreRecord> maxRecords = inflow.stream()
                .filter(r -> r.getValue().compareTo(maxValue) == 0)
                .sorted(Comparator.comparing(TalsperreRecord::getTime))
                .toList();

        if (minRecords.isEmpty() || maxRecords.isEmpty()) return;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

        String erstesMinStr = LocalDateTime.ofInstant(minRecords.getFirst().getTime(), ZoneId.of("Europe/Berlin")).format(formatter);
        String letztesMinStr = LocalDateTime.ofInstant(minRecords.getLast().getTime(), ZoneId.of("Europe/Berlin")).format(formatter);

        String erstesMaxStr = LocalDateTime.ofInstant(maxRecords.getFirst().getTime(), ZoneId.of("Europe/Berlin")).format(formatter);
        String letztesMaxStr = LocalDateTime.ofInstant(maxRecords.getLast().getTime(), ZoneId.of("Europe/Berlin")).format(formatter);

        H3 title = new H3("Zufluss: Minimum und Maximum");
        title.getStyle().set("font-weight", "normal").set("color", "#777777").set("margin-bottom", "15px").set("margin-top", "0");
        minMaxInfoLayout.add(title);

        minMaxInfoLayout.add(createTextLine("Minimum: " + minValue));
        minMaxInfoLayout.add(createTextLine(""));
        minMaxInfoLayout.add(createTextLine("Erstes Minimum: " + erstesMinStr));
        minMaxInfoLayout.add(createTextLine(""));
        minMaxInfoLayout.add(createTextLine("Letztes Minimum: " + letztesMinStr));
        minMaxInfoLayout.add(createTextLine(""));
        minMaxInfoLayout.add(createTextLine("Maximum: " + maxValue));
        minMaxInfoLayout.add(createTextLine(""));
        minMaxInfoLayout.add(createTextLine("Erstes Maximum: " + erstesMaxStr));
        minMaxInfoLayout.add(createTextLine(""));
        minMaxInfoLayout.add(createTextLine("Letztes Maximum: " + letztesMaxStr));
    }

    private Div createTextLine(String text) {
        Div div = new Div();
        if (text.isEmpty()) {
            div.getStyle().set("height", "15px");
        } else {
            div.setText(text);
            div.getStyle().set("color", "#777777").set("font-size", "15px");
        }
        return div;
    }

    public SOChart soChart(){

        SOChart soChart = new SOChart();
        soChart.setSize("100%", "500px");
        soChart.add(new Title(this.talsperre.captializedName() + " Übersicht"));

        TimeData xValues = new TimeData();
        Data abgabe = new Data();
        Data zufluss = new Data();
        Data inhalt = new Data();

        this.talsperre.getInflowValues().forEach(record -> {
            zufluss.add(record.getValue());
            xValues.add(LocalDateTime.ofInstant(record.getTime(), ZoneId.of("Europe/Berlin")));
        });

        this.talsperre.getOutflowValues().forEach(record -> abgabe.add(record.getValue()));
        this.talsperre.getStorageValues().forEach(record -> inhalt.add(record.getValue()));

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

        RectangularCoordinate rc = new RectangularCoordinate(xAxis, yAxis);

        lineAbgabe.plotOn(rc);
        lineZufluss.plotOn(rc);
        lineInhalt.plotOn(rc);

        soChart.add(lineAbgabe);
        soChart.add(lineZufluss);
        soChart.add(lineInhalt);

        return soChart;
    }
}