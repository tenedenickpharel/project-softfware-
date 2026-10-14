package de.ostfalia.application.data.service;

import com.influxdb.query.FluxTable;
import de.ostfalia.application.data.querybuilder.TalsperreQuery;
import de.ostfalia.application.data.entity.Talsperre;
import de.ostfalia.application.data.records.TalsperreRecord;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class TalsperrenService {

    public Talsperre past14Days(String talsperrenName){
        List<TalsperreRecord> inflow = new TalsperreQuery().reservoirName(talsperrenName)
                .start("-14d").inflow().create();
        List<TalsperreRecord> outflow = new TalsperreQuery().reservoirName(talsperrenName)
                .start("-14d").outflow().create();
        List<TalsperreRecord> storage = new TalsperreQuery().reservoirName(talsperrenName)
                .start("-14d").storage().create();
        Talsperre talsperre = new Talsperre(talsperrenName);
        talsperre.setInflowValues(inflow);
        talsperre.setOutflowValues(outflow);
        talsperre.setStorageValues(storage);
        return talsperre;
    }

    public List<Talsperre> getAll(){
        List<FluxTable> sperren = TalsperreQuery.influxDBClient.getQueryApi().query(
                "from(bucket: \"Harzerwasserwerke\")\n" +
                        "|> range(start: -30d)\n" +
                        "|> keyValues(keyColumns: [\"reservoir\"])\n" +
                        "|> group()\n" +
                        "|> keep(columns: [\"reservoir\"])\n" +
                        "|> distinct(column: \"reservoir\")");

        ArrayList<Talsperre> result = new ArrayList<>();
        for (FluxTable table: sperren) {
            table.getRecords().forEach(fluxRecord -> {
                result.add(new Talsperre(fluxRecord.getValue().toString()));
            });
        }
        return result;
    }

    public Talsperre getByDateRange(String talsperrenName, LocalDate start, LocalDate end) {
        ZoneId zoneId = ZoneId.of("Europe/Berlin");

        String startStr = start.atStartOfDay(zoneId).toInstant().toString();
        String endStr = end.atTime(23, 59, 59).atZone(zoneId).toInstant().toString();

        List<TalsperreRecord> inflow = new TalsperreQuery().reservoirName(talsperrenName)
                .start(startStr).stop(endStr).inflow().create();
        List<TalsperreRecord> outflow = new TalsperreQuery().reservoirName(talsperrenName)
                .start(startStr).stop(endStr).outflow().create();
        List<TalsperreRecord> storage = new TalsperreQuery().reservoirName(talsperrenName)
                .start(startStr).stop(endStr).storage().create();

        Talsperre talsperre = new Talsperre(talsperrenName);
        talsperre.setInflowValues(inflow);
        talsperre.setOutflowValues(outflow);
        talsperre.setStorageValues(storage);
        return talsperre;
    }
}