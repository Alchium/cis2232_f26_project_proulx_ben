package ca.hccis.fortnite.controllers;

import ca.hccis.fortnite.entity.ShopItemView;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
/**
 * Controller to display shop items from api.
 *
 * @author Claude
 * @since 20261207
 */
@Controller
@RequestMapping("/shop")
public class ShopController {

    private static final Logger logger = LoggerFactory.getLogger(ShopController.class);
    private static final String SHOP_URL = "https://fortnite-api.com/v2/shop";

    // One reusable client for the whole controller
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @RequestMapping("")
    public String shop(Model model) {

        List<ShopItemView> items = new ArrayList<>();

        try {
            String key = ResourceBundle.getBundle("secret").getString("key_fortnite_api");

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SHOP_URL))
                    .timeout(Duration.ofSeconds(20))
                    .header("x-api-key", key)      // confirm header name on your dashboard
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                logger.error("Shop API returned " + response.statusCode());
                model.addAttribute("error", "Shop API returned status " + response.statusCode());
                return "externalapi/shop";
            }

            JSONObject root = new JSONObject(response.body());

            // STEP 1: look at the real structure in your console, then adjust parsing below
            logger.info(root.toString(2));

            JSONArray entries = root.getJSONObject("data").optJSONArray("entries");
            if (entries != null) {
                for (int i = 0; i < entries.length(); i++) {
                    items.add(toView(entries.getJSONObject(i)));
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            model.addAttribute("error", "Request was interrupted.");
        } catch (Exception e) {
            logger.error("Error loading shop", e);
            model.addAttribute("error", "Could not load the item shop: " + e);
        }

        items.sort(Comparator.comparingInt(ShopItemView::getSectionRank).reversed());

        Map<String, List<ShopItemView>> sections = new LinkedHashMap<>();
        for (ShopItemView item : items) {
            sections.computeIfAbsent(item.getSection(), k -> new ArrayList<>()).add(item);
        }

        model.addAttribute("sections", sections);
        return "externalapi/shop";
    }

    private ShopItemView toView(JSONObject entry) {
        ShopItemView view = new ShopItemView();
        view.setPrice(entry.optInt("finalPrice", 0));
        view.setRegularPrice(entry.optInt("regularPrice", 0));

        JSONObject banner = entry.optJSONObject("banner");
        if (banner != null) {
            view.setBanner(banner.optString("value", null));
        }

        JSONObject layout = entry.optJSONObject("layout");
        if (layout != null) {
            view.setSection(layout.optString("name", "Featured").trim());
            view.setSectionRank(layout.optInt("rank", 0));
        } else {
            view.setSection("Featured");
            view.setSectionRank(-1);   // entries with no layout go first; change if you'd rather they go last
        }

        JSONArray brItems = entry.optJSONArray("brItems");
        JSONArray tracks = entry.optJSONArray("tracks");
        JSONObject bundle = entry.optJSONObject("bundle");

        JSONArray cars = entry.optJSONArray("cars");
        boolean hasCars = cars != null && cars.length() > 0;
        view.setWide(hasCars);

        if (bundle != null) {
            view.setName(bundle.optString("name", "Bundle"));
            view.setType("Bundle");
            view.setImageUrl(bundle.optString("image", null));

            List<String> names = new ArrayList<>();
            collectNames(brItems, names);
            collectNames(cars, names);
            if (!names.isEmpty()) {
                String text = String.join(", ", names.subList(0, Math.min(6, names.size())));
                if (names.size() > 6) {
                    text += " and " + (names.size() - 6) + " more";
                }
                view.setIncludes(text);
            }

        } else if (brItems != null && brItems.length() > 0) {
            JSONObject first = brItems.getJSONObject(0);
            view.setName(first.optString("name", "Unknown item"));
            view.setDescription(first.optString("description", ""));
            JSONObject typeObj = first.optJSONObject("type");
            if (typeObj != null) {
                view.setType(typeObj.optString("displayValue", null));
            }
            JSONObject images = first.optJSONObject("images");
            if (images != null) {
                view.setImageUrl(images.optString("icon", null));
            }

        } else if (tracks != null && tracks.length() > 0) {
            JSONObject track = tracks.getJSONObject(0);
            view.setName(track.optString("title", "Jam Track"));
            view.setType("Jam Track");
            view.setDescription(track.optString("artist", "") + " (" + track.optInt("releaseYear") + ")");
            view.setImageUrl(track.optString("albumArt", null));

        } else if (hasCars) {
            JSONObject car = cars.getJSONObject(0);
            view.setName(car.optString("name", "Vehicle"));
            view.setDescription(car.optString("description", ""));
            JSONObject carType = car.optJSONObject("type");
            if (carType != null) {
                view.setType(carType.optString("displayValue", null));
            }
            JSONObject images = car.optJSONObject("images");
            if (images != null) {
                view.setImageUrl(images.optString("large", null));
            }

        } else {
            view.setName(entry.optString("devName", "Unknown item"));
        }

        // Fallback image from the display asset
        if (view.getImageUrl() == null) {
            JSONObject asset = entry.optJSONObject("newDisplayAsset");
            if (asset != null) {
                JSONArray renders = asset.optJSONArray("renderImages");
                if (renders != null && renders.length() > 0) {
                    view.setImageUrl(renders.getJSONObject(0).optString("image", null));
                }
            }
        }
        return view;
    }

    private void collectNames(JSONArray array, List<String> out) {
        if (array == null) return;
        for (int i = 0; i < array.length(); i++) {
            out.add(array.getJSONObject(i).optString("name", "?"));
        }
    }
}