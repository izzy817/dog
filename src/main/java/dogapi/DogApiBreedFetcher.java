package dogapi;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.*;

/**
 * BreedFetcher implementation that relies on the dog.ceo API.
 * Note that all failures get reported as BreedNotFoundException
 * exceptions to align with the requirements of the BreedFetcher interface.
 */
public class DogApiBreedFetcher implements BreedFetcher {
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Fetch the list of sub breeds for the given breed from the dog.ceo API.
     * @param breed the breed to fetch sub breeds for
     * @return list of sub breeds for the given breed
     * @throws BreedNotFoundException if the breed does not exist (or if the API call fails for any reason)
     */
    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        if (breed == null || breed.isBlank()) {
            throw new BreedNotFoundException("Breed is empty");
        }

        final String b = breed.trim().toLowerCase(java.util.Locale.ROOT);

        // https://dog.ceo/api/breed/{breed}/list
        okhttp3.HttpUrl url = okhttp3.HttpUrl.parse("https://dog.ceo/api/breed")
                .newBuilder()
                .addPathSegment(b)
                .addPathSegment("list")
                .build();

        okhttp3.Request request = new okhttp3.Request.Builder()
                .url(url)
                .get()
                .build();

        try (okhttp3.Response resp = client.newCall(request).execute()) {
            if (resp.body() == null) {
                throw new BreedNotFoundException("Empty response body");
            }

            String json = resp.body().string();
            org.json.JSONObject root = new org.json.JSONObject(json);

            // fail：{ "status":"error", "message":"Breed not found ...", "code":404 }
            if (!"success".equalsIgnoreCase(root.optString("status"))) {
                String msg = root.optString("message", "Breed not found");
                throw new BreedNotFoundException(msg);
            }

            org.json.JSONArray arr = root.getJSONArray("message");
            java.util.List<String> out = new java.util.ArrayList<>(arr.length());
            for (int i = 0; i < arr.length(); i++) {
                out.add(arr.getString(i));
            }
            return out;

        } catch (java.io.IOException | org.json.JSONException e) {
            throw new BreedNotFoundException("Failed to fetch sub-breeds: " + e.getMessage());
        }
    }
}