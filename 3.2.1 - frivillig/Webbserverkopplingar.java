import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class Webbserverkopplingar {
    public static void main(String[] args) {


    }

    //ange webbplats

    //hämta information

    //presentera informationen

    //felmedellande om addressen är felaktig, servern inte svara, om den svarar med felkod

    HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(10)).build();

    HttpRequest question = HttpRequest.newBuilder(URI.create(adress)).GET().build();

    HttpResponse<String> anwser = client.send(question, HttpResponse.BodyHandlers.ofString());

    System.out.println("Statuskod: " + anwser.statusCode());

    System.out.println(anwser.body());



}