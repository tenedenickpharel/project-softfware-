package de.ostfalia.application.views.talsperren;
import com.storedobject.chart.*;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import de.ostfalia.application.data.entity.Talsperre;
import de.ostfalia.application.data.service.TalsperrenService;
import de.ostfalia.application.views.BasicLayout;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

@Route(value = "/detail")
@PageTitle("detailseite")
public class TalsperreDetail extends BasicLayout implements HasUrlParameter<String> {
    private TalsperrenService service;
    private Talsperre talsperre;
    private String talsperrenName;
    private VerticalLayout layout;
    private DatePicker startDate = new DatePicker("Anfangsdatum");
    private  DatePicker endDate = new DatePicker("Enddatum");


    /**
     *
     wird automatisch nach den Kontruktor aufgerufen
     */
    @Override
    public void setParameter(BeforeEvent event, String name) {
        this.service = new TalsperrenService();
        this.talsperrenName = name;
        this.talsperre = service.past14Days(name);
        startDate.addValueChangeListener( dateChangeEvent -> validateDates());
        endDate.addValueChangeListener(dateChangeEvent-> validateDates());
        this.layout = new VerticalLayout(startDate, endDate);
        setContent(layout);
        this.getTitle().setText("Detailseite");




    }

    private void  validateDates(){
        if(startDate.getValue() != null && endDate.getValue() != null){
            //die beide Datum werden ausgewaehlt.

            LocalDate start = startDate.getValue();
            LocalDate end = endDate.getValue();

            long days = ChronoUnit.DAYS.between(start, end);
            LocalDate earliestDate = LocalDate.now().minusMonths(9);

            if (days >= 3 && days <= 30
                    && !start.isBefore(earliestDate)
                    && !end.isAfter(LocalDate.now())) {
                // Gültiger Zeitraum
                this.talsperre = service.getByDateRange(talsperrenName, start, end);
                layout.removeAll();
                layout.add(startDate, endDate, soChart());
            } else {
                // Ungültiger Zeitraum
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
        }else {
            layout.removeAll();
            layout.add(startDate, endDate);
        }

    }
    public SOChart soChart(){

        SOChart soChart = new SOChart();
        soChart.setSize("100%", "500px");
        soChart.add(new Title(this.talsperre.captializedName() + " 14 Tage Übersicht"));

        TimeData xValues = new TimeData();
        Data abgabe = new Data();
        Data zufluss = new Data();
        Data inhalt = new Data();
        this.talsperre.getInflowValues().forEach(record -> {
            zufluss.add(record.getValue());
            xValues.add(LocalDateTime.ofInstant(record.getTime(), ZoneId.of("Europe/Berlin")));
        });
        this.talsperre.getOutflowValues().forEach(record -> {
            abgabe.add(record.getValue());
            xValues.add(LocalDateTime.ofInstant(record.getTime(), ZoneId.of("Europe/Berlin")));
        });
        this.talsperre.getStorageValues().forEach(record ->{
            inhalt.add(record.getValue());
            xValues.add(LocalDateTime.ofInstant(record.getTime(), ZoneId.of("Europe/Berlin")));
        });


        //Line chart mit x und y werten fuellen
        LineChart lineAbgabe = new LineChart(xValues, abgabe);
        lineAbgabe.setName("Wasserabgabe");
        LineChart lineZufluss = new LineChart(xValues,zufluss);
        lineZufluss.setName("Zufluss");
        LineChart lineInhalt = new LineChart(xValues, inhalt);
        lineInhalt.setName("Inhalt");

        // x achse fuer das frontend
        XAxis xAxis = new XAxis(DataType.DATE);
        //xAxis.setDivisions(24);// 24 stunden
        xAxis.setName("Tag"); // da nur ein Tag angezeigt
        // y achse im frontend
        YAxis yAxis = new YAxis(DataType.NUMBER);
        yAxis.setName("Wassermenge");
        // rechtwinklige achsen
        RectangularCoordinate rc = new RectangularCoordinate(xAxis, yAxis);
        // line chart im rechtwinkligen koordinatensystem zeichnen
        lineAbgabe.plotOn(rc);
        lineZufluss.plotOn(rc);
        lineInhalt.plotOn(rc);

        // line charts der umfassenden Eltern Componente hinzufuegen
        soChart.add(lineAbgabe);
        soChart.add(lineZufluss);
        soChart.add(lineInhalt);

        return  soChart;
    }

}
