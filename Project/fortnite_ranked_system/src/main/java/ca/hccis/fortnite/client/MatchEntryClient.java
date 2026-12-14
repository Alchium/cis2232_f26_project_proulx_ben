package ca.hccis.fortnite.client;

import ca.hccis.fortnite.util.CisUtility;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Console client which calls the Fortnite match REST service. Start the
 * application first, then run the main method of this class.
 *
 * The get all service is secured, so it needs a Google id_token. Paste it with
 * option T, or set the FORTNITE_TOKEN environment variable before starting.
 *
 * @author BP
 * @since 20261213
 */
public class MatchEntryClient {

    private static final String BASE_URL = "http://localhost:8080/api/MatchEntryService/v1/matchEntries";

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static String token = System.getenv("FORTNITE_TOKEN");

    /**
     * Show the menu until the user chooses to exit.
     *
     * @param args not used
     * @since 20261213
     */
    public static void main(String[] args) {
        boolean done = false;
        while (!done) {
            CisUtility.display("""

                    Fortnite Match Client
                    A) View all matches (secured, needs a token)
                    B) View one match
                    C) Add a match
                    D) Delete a match
                    T) Set the Google id_token
                    X) Exit""");
            String choice = CisUtility.getInputString("Choice:");
            choice = choice == null ? "X" : choice.trim().toUpperCase();

            try {
                switch (choice) {
                    case "A" -> viewAll();
                    case "B" -> viewOne();
                    case "C" -> addMatch();
                    case "D" -> deleteMatch();
                    case "T" -> token = CisUtility.getInputString("Paste the id_token:");
                    case "X" -> done = true;
                    default -> CisUtility.display("Please choose A, B, C, D, T or X");
                }
            } catch (Exception e) {
                CisUtility.display("Could not call the service (is the application running?): " + e.getMessage());
            }
        }
    }

    /**
     * Call the secured get all service and show every match.
     */
    private static void viewAll() throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder(URI.create(BASE_URL)).GET(), true);
        showStatus(response.statusCode());

        if (response.statusCode() == 200) {
            JSONArray matches = new JSONArray(response.body());
            for (int i = 0; i < matches.length(); i++) {
                printMatch(matches.getJSONObject(i));
            }
            CisUtility.display(matches.length() + " matches");
        }
    }

    /**
     * Ask for an id, call the get one service and show the match.
     */
    private static void viewOne() throws Exception {
        Integer id = askForId();
        if (id == null) {
            return;
        }
        HttpResponse<String> response = send(HttpRequest.newBuilder(URI.create(BASE_URL + "/" + id)).GET(), false);
        showStatus(response.statusCode());

        if (response.statusCode() == 200) {
            printMatch(new JSONObject(response.body()));
        }
    }

    /**
     * Ask for the values of a match and post it to the service. The values
     * are sent as typed so the service does the validating; a 400 response
     * lists every value which was not accepted.
     */
    private static void addMatch() throws Exception {
        JSONObject body = new JSONObject();
        body.put("playerName", CisUtility.getInputString("Player name:"));
        body.put("currentRank", CisUtility.getInputString("Current rank (e.g. Gold II):"));
        body.put("rankProgress", CisUtility.getInputString("Rank progress (0 to 100):"));
        body.put("eliminations", CisUtility.getInputString("Eliminations:"));
        body.put("placement", CisUtility.getInputString("Placement:"));
        body.put("win", CisUtility.getInputString("Win (true/false):"));
        body.put("matchDate", CisUtility.getInputString("Match date (yyyy-mm-dd):"));
        body.put("matchTime", CisUtility.getInputString("Match time (HH:MM:SS):"));

        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(BASE_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()));
        HttpResponse<String> response = send(builder, false);
        showStatus(response.statusCode());

        if (response.statusCode() == 201) {
            printMatch(new JSONObject(response.body()));
        } else if (response.statusCode() == 400) {
            showErrors(response.body());
        }
    }

    /**
     * Ask for an id and delete that match.
     */
    private static void deleteMatch() throws Exception {
        Integer id = askForId();
        if (id == null) {
            return;
        }
        HttpResponse<String> response = send(HttpRequest.newBuilder(URI.create(BASE_URL + "/" + id)).DELETE(), false);
        showStatus(response.statusCode());
    }

    /**
     * Send a request. The token is added when the service is secured.
     */
    private static HttpResponse<String> send(HttpRequest.Builder builder, boolean secured) throws Exception {
        builder.header("Accept", "application/json").timeout(Duration.ofSeconds(15));
        if (secured && token != null && !token.isBlank()) {
            builder.header("Authorization", "Bearer " + token.trim());
        }
        return HTTP_CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static Integer askForId() {
        try {
            return CisUtility.getInputInt("Match id:");
        } catch (NumberFormatException e) {
            CisUtility.display("The id must be a number");
            return null;
        }
    }

    private static void showStatus(int code) {
        String meaning = switch (code) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 204 -> "No content";
            case 400 -> "Bad request (invalid values)";
            case 401 -> "Unauthorized (missing or invalid token)";
            case 403 -> "Forbidden (account not allowed)";
            case 404 -> "Not found";
            default -> "Other";
        };
        CisUtility.display("Response code: " + code + " - " + meaning);
    }

    private static void printMatch(JSONObject m) {
        CisUtility.display("Match " + m.optInt("matchId")
                + " | player = " + m.optString("playerName")
                + " | rank = " + m.optString("currentRank")
                + " | progress = " + m.optDouble("rankProgress")
                + " | eliminations = " + m.optInt("eliminations")
                + " | placement = " + m.optInt("placement")
                + " | win = " + m.optBoolean("win")
                + " | date = " + m.optString("matchDate")
                + " | time = " + m.optString("matchTime"));
    }

    private static void showErrors(String responseBody) {
        JSONObject error = new JSONObject(responseBody);
        CisUtility.display(error.optString("message"));
        JSONObject fields = error.optJSONObject("fieldErrors");
        if (fields != null) {
            for (String field : fields.keySet()) {
                CisUtility.display("  " + field + ": " + fields.getString(field));
            }
        }
    }
}