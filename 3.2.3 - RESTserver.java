public class RESTserver {

  record Inlagg(long id, String name, String epost, String homepage, String comment) {}

  private final Map<Long, Inlagg> inlagg = new ConcurrentHashMap<>();
  private final AtomicLong nextId = new AtomicLong(1);

  public static void main (String[] args) {

    RESTserver program = new RESTserver();

    HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
    server.createContext("/inlagg", utbyte -> { //OBS döp om "utbyte"
    try {
        String method = utbyte.getRequestMethod();
        String[] parts = utbyte.getRequestURI().getPath().split("/");  // ["", "inlagg", "{id}"]

        //utbyte.getResponseHeaders().set("Allow", "GET", "DELETE"); för 405

      if (parts[1].equals(inlagg" || parts[2].//kolla om det är ett tal) {
        if (parts.length == 2 && method.equals("GET")) {
            program.awnser(utbyte, 200, gson.toJson(program.getAll()));
        } else if (parts.length == 2 && method.equals("POST")) {
            program.create(utbyte);
        } else if (parts.length == 3 && method.equals("GET")) {
            program.getById(utbyte, delar[2]);
        } else if (parts.length == 3 && method.equals("DELETE")) {
            program.delete(utbyte, parts[2]);
        } else {
            program.awnser(utbyte, 405, "{\"fel\": \"Metoden stöds inte\"}");
        }
      } else {
        //svara med 404
      }
    } finally {
        utbyte.close();   // Avslutar anropet, även om ett undantag har kastats
    }
  });
  server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
  server.start();
    
  }

  //svara med JSON och rätt statuskoder (200, 201, 204, 400, 404, 405)
  public void awnser (HttpExchange utbyte, int code, String json) {
      byte[] data = json.getBytes(StandardCharsets.UTF_8);
      utbyte.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
      utbyte.sendResponseHeaders(code, data.length);
      try (OutputStream out = utbyte.getResponseBody()) {
          out.write(data);
      } catch (IOException e) {
      
      }
    //för 204
    //utbyte.sendResponseHeaders(204, -1);
      
  }

  //GET/inlagg - returnerar alla inlägg
  public void getAll () {}

  //POST/inlagg - skpar ett nytt inlägg utigtån JSON i anropet och returnerar det med sitt nya id
  public void create () {
    long id = nextId.getAndIncrement();
    utbyte.getResponseHeaders().set("Location", "/inlagg" + id);
    //svara med 200
  }

  //GET/inlagg/{id} - returnerar ett inlägg
  public void getById () {}

  //DELETE/inlagg/{id} - tar bort ett inlägg
  public void delete () {}
  
}
