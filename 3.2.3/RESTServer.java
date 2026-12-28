import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

public class RESTServer {

    record Inlagg(long id, String name, String epost, String homepage, String comment) {}

    private final Map<Long, Inlagg> inlagg = new ConcurrentHashMap<>();

    private final AtomicLong nextId = new AtomicLong(1);

    public static void main (String[] args) {

        int port;

        if (args.length == 1) {
            port = Integer.parseInt(args[0]);   
        }
            
        RESTServer program = new RESTServer();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/inlagg", exchange -> {
            try {
                String method = exchange.getRequestMethod();
                String[] parts = exchange.getRequestURI().getPath().split("/");  // ["", "inlagg", "{id}"]

                //exchange.getResponseHeaders().set("Allow", "GET", "DELETE"); för 405

                if (parts[1].equals(program.inlagg)) //|| parts[2].//kolla om det är ett tal
                {
                    if (parts.length == 2 && method.equals("GET")) {
                        program.answer(exchange, 200, gson.toJson(program.getAll()));
                    } else if (parts.length == 2 && method.equals("POST")) {
                        program.create(exchange);
                    } else if (parts.length == 3 && method.equals("GET")) {
                        program.getById(exchange, parts[2]);
                    } else if (parts.length == 3 && method.equals("DELETE")) {
                        program.delete(exchange, parts[2]);
                    } else {
                        program.answer(exchange, 405, "{\"fel\": \"Metoden stöds inte\"}");
                    }
                } else {
                    //svara med 404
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
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(code, data.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(data);
        } catch (IOException e) {
                
        }
        //för 204
        //exchange.sendResponseHeaders(204, -1);
            
    }

    //GET/inlagg - returnerar alla inlägg
    public Map<Long, Inlagg> getAll () {
        return inlagg;
    }

    //POST/inlagg - skapar ett nytt inlägg utifrån JSON i anropet och returnerar det med sitt nya id
    public void create (HttpExchange exchange) {
        long id = nextId.getAndIncrement();
        exchange.getResponseHeaders().set("Location", "/inlagg" + id);
        //svara med 200
    }

    //GET/inlagg/{id} - returnerar ett inlägg
    public void getById (HttpExchange exchange, String parts) {
        
    }

    //DELETE/inlagg/{id} - tar bort ett inlägg
    public void delete (HttpExchange exchange, String parts) {
        
    }
  
}
