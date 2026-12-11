import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
//import java.util.Locale;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

public class RESTClient {

    //väderprognoser (Open-Meteo)
    record Daily(List<String> time, List<Double> rain_sum, List<Integer> precipitation_hours) {}
    record Forecast(Daily daily) {}

    record PlaceResult(double latitude, double longitude) {}
    record GeocodingResult(List<PlaceResult> results) {}
    
    public static void main(String[] args) {
        RESTClient program = new RESTClient();

        String place = program.getUserSearchWord();

        if (place != null && !place.isBlank()) {
            program.getData(place);
        }
        
    }

    public String getUserSearchWord () {

        try (BufferedReader keyboardReader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            System.out.println("Skriv en ort för att se mm regn de nästa 7 dagarna:");

            String text = keyboardReader.readLine();
            return text;

        } catch (IOException e) {
            System.out.println("Kunde inte läsa in svaret");
        }

        return null;
    }

    //hämta data från öppen webbtjänst
    //låta användaren påverka vad som hämtas (ex ort, datum, sökord)
    //hämta i HttpClient och göra om svaret i JSOn till egna klasser
    public void getData (String place) {

        try {

            place = URLEncoder.encode(place, StandardCharsets.UTF_8);

            String geoAdress = "https://geocoding-api.open-meteo.com/v1/search?name=" + place + "&count=5&language=sv";

            HttpClient geoClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
            HttpRequest geoQuestion = HttpRequest.newBuilder(URI.create(geoAdress)).header("Accept", "application/json").timeout(Duration.ofSeconds(10)).GET().build();
            HttpResponse<String> geoAnwser = geoClient.send(geoQuestion, HttpResponse.BodyHandlers.ofString());
            //kontrollera statuskod
            if (geoAnwser.statusCode() == 200) {

                GeocodingResult coordinates = new Gson().fromJson(geoAnwser.body(), GeocodingResult.class);

                //AI användes för att förstå vilka metoder man kan använda för att kolla att svaret inte är tomt
                if (coordinates != null && coordinates.results() != null && !coordinates.results().isEmpty()) {

                    double latitude = coordinates.results().get(0).latitude();
                    double longitude = coordinates.results().get(0).longitude();

                    //latitude = String.format(Locale.ROOT, latitude);
                    //longitude = String.format(Locale.ROOT, longitude);

                    String adress = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude + "&longitude=" + longitude + "&daily=rain_sum,precipitation_hours";

                    HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
                    HttpRequest question = HttpRequest.newBuilder(URI.create(adress)).header("Accept", "application/json").timeout(Duration.ofSeconds(10)).GET().build();
                    HttpResponse<String> anwser = client.send(question, HttpResponse.BodyHandlers.ofString());

                    //kontrollera statuskod
                    if (anwser.statusCode() == 200) {
                        //System.out.println("Lyckades: " + anwser.statusCode());
                        showResponse(anwser);
                    } else {

                        //if (anwser.statusCode() == 400 || anwser.statusCode() == 401 || anwser.statusCode() == 404 || anwser.statusCode() == 429 || anwser.statusCode() == 500)

                        System.out.println("Misslyckades med att hämta data från ort: " + anwser.statusCode());

                    }
                } else {
                    System.out.println("Kunde inte hitta ort");
                }

            } else {
                System.out.println("Misslyckades med att hämta data om ort: " + geoAnwser.statusCode());
            }
            
        } catch (InterruptedException e) {
            System.out.println("Fel: hämtningen avbröts från API");
        } catch (JsonSyntaxException e) {
            System.out.println("Fel: svaret var inte giltig JSON");
        } catch (IOException e) {
            System.out.println("Fel: kunde inte hämta data från API");
        }

    }

    //visa data från webbtjänst
    //visa resultatet på ett begripligt sätt (ex tabell elle lista)
    //begripligt meddelande om:
    // - servern inte svarar
    // - servern svarar med fel
    // - svaret inte går att tolka

    public void showResponse (HttpResponse<String> response) {
        try {

            //AI användes för att förstå varför fel kastades
            //Svaret är en lista men behandlades inte som det, därav felet
            Forecast f = new Gson().fromJson(response.body(), Forecast.class);
            Daily daily = f.daily();
            for (int i = 0; i < daily.time().size(); i++) {
                System.out.println(daily.time().get(i) + ": " + daily.rain_sum().get(i)
                        + " mm, " + daily.precipitation_hours().get(i) + " timmar");
            }

        } catch (JsonSyntaxException e) {
            System.out.println("Fel: svaret var inte giltig JSON");
        }

    }

}