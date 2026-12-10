public class RESTserver {

  public static void main (String[] args) {

    HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
    server.createContext("/inlagg", utbyte -> { //OBS döp om "utbyte"
    try {
        String method = utbyte.getRequestMethod();
        String[] parts = utbyte.getRequestURI().getPath().split("/");  // ["", "inlagg", "{id}"]

        //utbyte.getResponseHeaders().set("Allow", "GET", "DELETE"); för 405

      if (parts[1].equals(inlagg" || parts[2].//kolla om det är ett tal) {
        if (parts.length == 2 && method.equals("GET")) {
            awnser(utbyte, 200, gson.toJson(getAll()));
        } else if (parts.length == 2 && method.equals("POST")) {
            create(utbyte);
        } else if (parts.length == 3 && method.equals("GET")) {
            getById(utbyte, delar[2]);
        } else if (parts.length == 3 && method.equals("DELETE")) {
            delete(utbyte, parts[2]);
        } else {
            awnser(utbyte, 405, "{\"fel\": \"Metoden stöds inte\"}");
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

  public void awnser (HttpExchange utbyte, int code, String json) {
      byte[] data = json.getBytes(StandardCharsets.UTF_8);
      utbyte.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
      utbyte.sendResponseHeaders(kod, data.length);
      try (OutputStream ut = utbyte.getResponseBody()) {
          ut.write(data);
      } catch (IOException e) {
      
      }
      
  }

  //GET/inlagg - returnerar alla inlägg
  public void getAll () {}

  //POST/inlagg - skpar ett nytt inlägg utigtån JSON i anropet och returnerar det med sitt nya id
  public void create () {}

  //GET/inlagg/{id} - returnerar ett inlägg
  public void getById () {}

  //DELETE/inlagg/{id} - tar bort ett inlägg
  public void delete () {}
  
  //svara med JSON och rätt statuskoder (200, 201, 204, 400, 404, 405)

  
  
}
