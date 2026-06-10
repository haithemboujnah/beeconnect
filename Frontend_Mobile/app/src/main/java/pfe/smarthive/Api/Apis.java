package pfe.smarthive.Api;

public class Apis {
    private static final String URL="http://192.168.1.8:8080";
    public static Service getService(){
        return Client.getRetrofit(URL).create(Service.class);
    }

    private static final String URL2="https://api.thingspeak.com";
    public static Service getService2(){
        return Client.getRetrofit(URL2).create(Service.class);
    }
}
