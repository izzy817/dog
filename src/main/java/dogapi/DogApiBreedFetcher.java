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

    private static final String STATUS = "status";
    private static final String MESSAGE = "message";
    private static final String SUCCESS = "success";

    /**
     * Fetch the list of sub breeds for the given breed from the dog.ceo API.
     * @param breed the breed to fetch sub breeds for
     * @return list of sub breeds for the given breed
     * @throws BreedNotFoundException if the breed does not exist (or if the API call fails for any reason)
     */
    @Override
    //task 1
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        if (breed == null || breed.isBlank()) {
            throw new BreedNotFoundException("Breed is empty");
        }

        okhttp3.HttpUrl url = okhttp3.HttpUrl.parse("https://dog.ceo")
                .newBuilder()
                .addPathSegments("api/breed")
                .addPathSegment(breed)
                .addPathSegment("list")
                .build();

        Request request = new okhttp3.Request.Builder()
                .url(url)
                .build();

        try (okhttp3.Response resp = client.newCall(request).execute()) {
            if (resp.body() == null) {
                throw new BreedNotFoundException("Empty response body");
            }

            final String response = resp.body().string();
            final JSONObject responseBody = new JSONObject(response);

            if (SUCCESS.equals(responseBody.getString(STATUS))) {
                JSONArray subBreeds = responseBody.getJSONArray(MESSAGE);
                List<String> result = new ArrayList<>(subBreeds.length());
                for (int i = 0; i < subBreeds.length(); i++) {
                    result.add(subBreeds.getString(i));
                }
                return result;
            }
            else {
                throw new BreedNotFoundException(responseBody.getString(MESSAGE));
            }

        } catch (java.io.IOException | org.json.JSONException e) {
            throw new BreedNotFoundException("Failed to fetch sub-breeds: " + e.getMessage());
        }
        //task1 finish
    }
}