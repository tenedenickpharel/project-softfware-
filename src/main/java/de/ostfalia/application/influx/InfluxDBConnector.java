package de.ostfalia.application.influx;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;

public class InfluxDBConnector {
    private String token;
    private String bucket;
    private String org;
    private String url;

    public InfluxDBClient buildConnection(String url, String token, String org, String bucket) {
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Set the INFLUX_TOKEN environment variable before starting the application.");
        }
        this.token = token;
        this.bucket = bucket;
        this.org = org;
        this.url = url;
        return InfluxDBClientFactory.create(this.url, this.token.toCharArray(), this.org, this.bucket);
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getBucket() { return bucket; }
    public void setBucket(String bucket) { this.bucket = bucket; }
    public String getOrg() { return org; }
    public void setOrg(String org) { this.org = org; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}
