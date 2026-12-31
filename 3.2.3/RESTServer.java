import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import com.sun.net.httpserver.HttpServer;
import com.google.gson.Gson;
import com.google.gson.JsonIOException;
import com.sun.net.httpserver.HttpExchange;

public class RESTServer {

    record Inlagg(long id, String name, String epost, String homepage, String comment) {}

    private final Map<Long, Inlagg> inlagg = new ConcurrentHashMap<>();

    private final AtomicLong nextId = new AtomicLong(1);

    Gson gson = new Gson();

    public static void main (String[] args) {

        int port;

        if (args.length == 1) {
            port = Integer.parseInt(args[0]);   
        } else {
            return;
        }
            
        RESTServer program = new RESTServer();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/inlagg", exchange -> {
            try {
                String method = exchange.getRequestMethod();
                String[] parts = exchange.getRequestURI().getPath().split("/");  // ["", "inlagg", "{id}"]

                boolean check;

                try {
                    Integer.parseInt(parts[2]);
                    check = true;
                } catch (NumberFormatException e) {
                    check = false;
                }
            
                if (parts[1].equals("inlagg") && check) {
                    if (parts.length == 2 && method.equals("GET")) {
                        program.answer(exchange, 200, program.gson.toJson(program.getAll()));
                    } else if (parts.length == 2 && method.equals("POST")) {
                        program.create(exchange);
                    } else if (parts.length == 3 && method.equals("GET")) {
                        program.getById(exchange, parts[2]);
                    } else if (parts.length == 3 && method.equals("DELETE")) {
                        program.delete(exchange, parts[2]);
                    } else {
                        exchange.getResponseHeaders().set("Allow", "GET, DELETE");
                        program.answer(exchange, 405, "{\"fel\": \"Metoden stöds inte\"}");
                    }
                } else {
                    exchange.sendResponseHeaders(404, -1);
                }

            } finally {
                exchange.close();   // Avslutar anropet, även om ett undantag har kastats
            }
        });
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();
        
    }

    //svara med JSON och rätt statuskoder (200, 201, 204, 400, 404, 405)
    public void answer (HttpExchange exchange, int code, String json) {
        try {
            if (code != 204) {
                byte[] data = json.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
                exchange.sendResponseHeaders(code, data.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(data);
                } catch (IOException e) {
                        
                }
            } else {
                //för 204
                exchange.sendResponseHeaders(204, -1);
            }
        } catch (IOException e) {
            System.out.println("Kunde inte skicka svar");
        }
            
    }

    //GET/inlagg - returnerar alla inlägg
    public Map<Long, Inlagg> getAll () {
        return inlagg;
    }

    //POST/inlagg - skapar ett nytt inlägg utifrån JSON i anropet och returnerar det med sitt nya id
    public void create (HttpExchange exchange) {

        try {

            String text = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Inlagg newPost = gson.fromJson(text, Inlagg.class);

            long id = nextId.getAndIncrement();

            inlagg.put(id, newPost);

            exchange.getResponseHeaders().set("Location", "/inlagg" + id);

            answer(exchange, 201, text);

        } catch (JsonIOException e) {
            System.out.println("Kunde inte skapa nytt inlägg");
        } catch (IOException e) {
            System.out.println("Kunde inte skapa nytt inlägg");
        }

    }

    //GET/inlagg/{id} - returnerar ett inlägg
    public void getById (HttpExchange exchange, Long part) {

        Inlagg i = inlagg.get(part);

        if (i != null) {
            answer(exchange, 200, gson.toJson(i));
        }
        
    }

    //DELETE/inlagg/{id} - tar bort ett inlägg
    public void delete (HttpExchange exchange, Long part) {
        
        inlagg.remove(part);

        answer(exchange, 204, "ta bort");

    }
  
}
