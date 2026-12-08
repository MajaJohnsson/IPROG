import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class Webbserverkopplingar {
    public static void main(String[] args) {

        Webbserverkopplingar program = new Webbserverkopplingar();

        //ange webbplats
        try {

            BufferedReader keyboardReader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

            System.out.println("Skriv en adress: ");
            String adress = keyboardReader.readLine();

            if (adress != null && !adress.isEmpty()) {
                program.getWebsiteInfo(adress);
            } else {
                System.out.println("Fel: angav ingen adress");
            }
            
        } catch (IOException e) {
            System.out.println("Fel: kunde läsa från tangentbordet");
        }

    }

    //hämta information
    //presentera informationen
    //felmedellande om addressen är felaktig, servern inte svara, om den svarar med felkod
    public void getWebsiteInfo (String adress) {

        try {

            HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(10)).build();

            HttpRequest question = HttpRequest.newBuilder(URI.create(adress)).GET().build();

            HttpResponse<String> anwser = client.send(question, HttpResponse.BodyHandlers.ofString());

            if (anwser.statusCode() != 200) {
                System.out.println("Fel: servern svarade med felkod " + anwser.statusCode());
            } else {
                System.out.println(anwser.body());
            }
 
        } catch (IllegalArgumentException e) {
            System.out.println("Fel: ogiltig adress");
        } catch (InterruptedException e) {
            System.out.println("Fel: avbröt anslutningen");
        } catch (IOException e) {
            System.out.println("Fel: kunde inte ansluta till servern");
        }
    
    }

}