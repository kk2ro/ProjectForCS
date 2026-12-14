import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class WebServer {
    static Player player1 = new Player();
    static Map<String, Bar> barMenu = new HashMap<>();

    interface ApiHandler {
        void handle(HttpExchange ex) throws Exception; 
    }

    public static void main(String[] args) throws IOException {
        barMenu.put("vodka", new Bar("vodka", 40.0));
        barMenu.put("whiskey", new Bar("whiskey", 30.0));
        barMenu.put("rum", new Bar("rum", 20.0));
        barMenu.put("red wine", new Bar("redwine", 15.0));
        barMenu.put("white wine", new Bar("whitewine", 12.0));
        barMenu.put("beer", new Bar("beer", 4.0));

        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);
        server.createContext("/", WebServer::serveFile);

        api(server, "/api/state", ex -> reply(ex, ""));
        
        api(server, "/api/deposit", ex -> {
            double amount = Double.parseDouble(param(ex, "amount"));
            if(amount > 0){
                player1.addBalance(amount);
                reply(ex, "deposited $" + amount + ". New balance is $" + player1.getBalance() + ".");
            } else {
                reply(ex, "Invalid. Deposit should be more than 0.");
            }
        });

        api(server, "/api/drink", ex -> {
            Bar drink = barMenu.get(param(ex, "name"));
            if(drink == null){
                reply(ex, "Unknown drink.");
                return;
            }
            player1.increaseIntoxicationLevel(drink.getIntoxicationIncrease());
            if(player1.calcIntoxication()){
                player1.setZero();
                reply(ex, "You died. Your funds were siezed by the IRS and your family is now in generational debt. Congratulations.");
            } else {
                reply(ex, "You are still alive.");
            }
        });

        api(server, "/api/dice", ex -> {
            reply(ex, Casino.diceRolls(player1, number(ex, "bet"), (int) number(ex, "choice")));
        });

        api(server, "/api/coinflip", ex -> {
            reply(ex, Casino.coinFlip(player1, number(ex, "bet"), (int) number(ex, "choice")));
        });

        api(server, "/api/roulette", ex -> {
            reply(ex, Casino.playRoulette(player1, number(ex, "bet"), (int) number(ex, "choice")));
        });

        server.start();
        System.out.println("Server started. open http://localhost:8000 in your browser.");
    }

    static void api(HttpServer server, String path, ApiHandler handler){
        server.createContext(path, ex -> {
            try {
                handler.handle(ex);
            } catch (NumberFormatException e) {
                reply(ex, "enter a valid number.");
            } catch (Exception e){
                e.printStackTrace();
                reply(ex, "something is wrong");
            }
        });
    }

    static void reply(HttpExchange ex, String message) throws IOException{
        String json = "{\"balance\":" + player1.getBalance() 
            + ",\"intoxication\":" + player1.getIntoxicationLevel()
            + ",\"message\":\"" + message.replace("\"", "'") + "\"}";
        sendBytes(ex, 200, json.getBytes(StandardCharsets.UTF_8), "application/json; charset=utf-8");
    } 

    static String param(HttpExchange ex, String key){
        String query = ex.getRequestURI().getQuery();
        if(query == null) return "";
        for(String pair : query.split("&")){
            String[] parts = pair.split("=");
            if(parts[0].equals(key) && parts.length == 2){
                return parts[1];
            }
        }
        return "";
    }

    static void serveFile(HttpExchange ex) throws IOException{
        String path = ex.getRequestURI().getPath();
        if(path.equals("/")) path = "/main.html";

        Path base = Paths.get("frontend").toAbsolutePath().normalize();
        Path file = base.resolve(path.substring(1)).normalize();
        if(!file.startsWith(base) || !Files.isRegularFile(file)){
            sendBytes(ex, 404, "Not found".getBytes(StandardCharsets.UTF_8), "text/plain; charset=utf-8");
            return;
        }
        sendBytes(ex, 200, Files.readAllBytes(file), contentType(path));
    }

    static String contentType(String path){
        String p = path.toLowerCase();
        if(p.endsWith(".css")) return "text/css; charset=utf-8";
        if(p.endsWith(".js")) return "text/javascript; charset=utf-8";
        if(p.endsWith(".html")) return "text/html; charset=utf-8";
        if(p.endsWith(".jpg") || p.endsWith(".jpeg")) return "image/jpeg";
        if(p.endsWith(".png")) return "image/png";
        if(p.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream"; 
    }

    static double number(HttpExchange ex, String key){
        double value = Double.parseDouble(param(ex, key).trim());
        if(!Double.isFinite(value)){
            throw new NumberFormatException("not finite");
        }
        return value;
    }

    static void sendBytes(HttpExchange ex, int status, byte[] bytes, String type) throws IOException{
        ex.getResponseHeaders().add("Content-Type", type);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()){
            os.write(bytes);
        }
    }
}
