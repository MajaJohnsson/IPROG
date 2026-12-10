import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class RESTClient {

    //väderprognoser (Open-Meteo / SMHI)
    record Current(namn, namn) {}
    record Forecast(Current current) {}
    
    public static void main(String[] args) {
        
    }

    public String getUserSearchWord () {
        String text = "test";
        String test = URLEncoder.encode(text, StandardCharsets.UTF_8);
        return test;
    }

    //hämta data från öppen webbtjänst
    //låta användaren påverka vad som hämtas (ex ort, datum, sökord)
    //hämta i HttpClient och göra om svaret i JSOn till egna klasser
    public void getData (String place) {

        String coordinates = "https://geocoding-api.open-meteo.com/v1/search?name=(place)&count=5&language=sv";

        coordinates = String.format(Locale.ROOT, coordinates);

        coordinates = URLEncoder.encode(coordinates, StandardCharsets.UTF_8);

        String adress = "https://api.open-meteo.com/v1/forecast" + "" + "";

        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        HttpRequest question = HttpRequest.newBuilder(URI.create(adress)).header("Accept", "application/json").timeout(Duration.ofSeconds(10)).GET().build();
        HttpResponse<String> anwser = client.send(question, HttpResponse.BodyHandlers.ofString());

        if (anwser.statusCode() == 200 || anwser.statusCode() == 201 || anwser.statusCode() == 204) {
            System.out.println("Lyckades");
            changeResponseToGson(anwser);
        } else {

            //if (anwser.statusCode() == 400 || anwser.statusCode() == 401 || anwser.statusCode() == 404 || anwser.statusCode() == 429 || anwser.statusCode() == 500)

            System.out.println("Misslyckades med att hämta info: " + anwser.statusCode());

        }

    }

    //visa data från webbtjänst
    //visa resultatet på ett begripligt sätt (ex tabell elle lista)
    //kontrollera statuskod
    //begripligt meddelande om:
    // - servern inte svarar
    // - servern svarar med fel
    // - svaret inte går att tolka

    public void changeResponseToGson (String response) {
        try {

            Forecast f = new Gson().fromJson(response.body(), Forecast.class);
            System.out.println(f.current().namn() + " Ändra utifrån JSON");

        } catch (JsonSyntaxException e) {
            System.out.println("Fel: svaret var inte giltig JSON");
        }

    }

}