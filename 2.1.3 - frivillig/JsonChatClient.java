
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import java.io.OutputStreamWriter;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class JsonChatClient {

    record Protokoll (String type, String version, String command) {}
    record Avsandare (String name, String email, String homepage, String host) {}
    record Meddelande (Protokoll protocol, Avsandare id, String body) {}

    Gson gson = new Gson();
    String host = "127.0.0.1";

    public static void main(String[] args) {
        JsonChatClient program = new JsonChatClient();

        int port = 2000;

        if (args.length == 1) {
            program.host = args[0];
            port = 2000;
        } else if (args.length == 2) {
            program.host = args[0];
            port = Integer.parseInt(args[1]);
        }

        try (Socket socket = new Socket(program.host, port)) {
            System.out.println("Ansluten till servern lyckades: " + program.host + ":" + port);

            try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
                    program.handleMessage(writer, reader);
                } catch (IOException e) {
                    System.out.println("Error: Misslyckades med att ta emot meddelande från servern");
                    e.printStackTrace();
                }
            } catch (IOException e) {
                System.out.println("Error: Misslyckades med att skicka meddelande till servern");
                e.printStackTrace();
            }

        } catch (IOException e) {
            System.out.println("Error: Misslyckades med att ansluta till servern");
            return;
        }

    }

    //bygg json meddelande och skicka till chattservern
    public void handleMessage(PrintWriter writer, BufferedReader reader) {

        //tar emot meddelande från servern i en egen tråd
        Thread messageThread = new Thread(() -> {
            try {
                String receiveMessage;
                while ((receiveMessage = reader.readLine()) != null) {
                    parseReceiveMessage(receiveMessage);
                }
            } catch (IOException e) {
                System.out.println("Error: Misslyckades med att ta emot meddelande från servern");
                e.printStackTrace();
            }
        });

        messageThread.start();

        //AI användes för att förstå hur man kan läsa in från tangentbordet med en bufferedreader
        BufferedReader keyboardReader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

        //skickar meddelande till servern
        try {

            System.out.println("Namn: ");
            String name = keyboardReader.readLine().trim();

            System.out.println("Epost: ");
            String email = keyboardReader.readLine().trim();

            System.out.println("Hemsida: ");
            String homepage = keyboardReader.readLine().trim();

            System.out.println("Skriv ditt meddelande: ");
            String message;
            while ((message = keyboardReader.readLine()) != null) {

                Protokoll protokoll = new Protokoll("CTTP", "1.0", "MESS");
                Avsandare avsandare = new Avsandare(name, email, homepage, host);
                Meddelande meddelande = new Meddelande(protokoll, avsandare, message);

                Gson gson = new Gson();
                String json = gson.toJson(meddelande);

                writer.println(json);

                Gson formatted = new GsonBuilder().setPrettyPrinting().create();
                System.out.println(formatted.toJson(meddelande));
            }

        } catch (IOException e) {
            System.out.println("Error: Misslyckades med att skicka meddelandet");
            e.printStackTrace();
        }

    }

    
    //tolka json meddelande, kontrollera att det följer protokollet och visa för användaren (<namn> (<epost>): <meddelande>)
    public void parseReceiveMessage (String line) {

        try {

            int jsonStart = line.indexOf("{");

            line = line.substring(jsonStart);

            Gson gson = new Gson();

            Meddelande m = gson.fromJson(line, Meddelande.class);

            //hitta jsonsträng och börja därifrån

            if (m == null || m.protocol() == null || m.id() == null || m.id().name() == null || m.body == null) {
                throw new IllegalArgumentException("Meddelandet följer inte protokollet");
            }

            Gson formatted = new GsonBuilder().setPrettyPrinting().create();
            System.out.println(formatted.toJson(m));

            System.out.println(m.id.name + "(" + m.id.email + ") : " + m.body());

        } catch (JsonSyntaxException e) {
            System.out.println("KUNDE INTE PARSA ETT MEDDELANDE: Meddelandet är inte giltig JSON");
        } catch (IllegalArgumentException e) {
            System.out.println("KUNDE INTE PARSA ETT MEDDELANDE: Meddelandet följer inte protokollet");
        }

    }

}