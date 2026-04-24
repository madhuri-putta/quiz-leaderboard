package com.quiz;

import okhttp3.*;
import org.json.*;
import java.util.*;

public class Main {

    static final String REG_NO   = "AP23110010504";
    static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";

    public static void main(String[] args) throws Exception {

        OkHttpClient client = new OkHttpClient();

        Set<String> seen = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();

        System.out.println("Starting quiz polling for regNo: " + REG_NO);
        System.out.println("==============================================");

        for (int poll = 0; poll <= 9; poll++) {
            System.out.println("\n[Poll " + poll + "] Fetching...");

            String url = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + poll;
            Request request = new Request.Builder().url(url).get().build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    System.out.println("  ERROR: HTTP " + response.code());
                    continue;
                }

                String body = response.body().string();
                System.out.println("  Raw response: " + body);

                JSONObject json   = new JSONObject(body);
                JSONArray  events = json.getJSONArray("events");

                for (int i = 0; i < events.length(); i++) {
                    JSONObject event = events.getJSONObject(i);

                    String roundId     = event.getString("roundId");
                    String participant = event.getString("participant");
                    int    score       = event.getInt("score");

                    String key = roundId + "|" + participant;

                    if (seen.contains(key)) {
                        System.out.println("  DUPLICATE skipped: " + key);
                        continue;
                    }

                    seen.add(key);
                    scores.merge(participant, score, Integer::sum);
                    System.out.println("  Added: " + participant + " +" + score + " (key=" + key + ")");
                }
            }

            if (poll < 9) {
                System.out.println("  Waiting 5 seconds...");
                Thread.sleep(5000);
            }
        }

        List<Map.Entry<String, Integer>> leaderboard = new ArrayList<>(scores.entrySet());
        leaderboard.sort((a, b) -> b.getValue() - a.getValue());

        System.out.println("\n==============================================");
        System.out.println("FINAL LEADERBOARD:");
        leaderboard.forEach(e -> System.out.println("  " + e.getKey() + " -> " + e.getValue()));

        JSONArray leaderboardJson = new JSONArray();
        for (Map.Entry<String, Integer> entry : leaderboard) {
            JSONObject obj = new JSONObject();
            obj.put("participant", entry.getKey());
            obj.put("totalScore",  entry.getValue());
            leaderboardJson.put(obj);
        }

        JSONObject submitBody = new JSONObject();
        submitBody.put("regNo",       REG_NO);
        submitBody.put("leaderboard", leaderboardJson);

        System.out.println("\nSubmitting: " + submitBody.toString(2));

        RequestBody body = RequestBody.create(
            submitBody.toString(),
            MediaType.parse("application/json")
        );

        Request submitRequest = new Request.Builder()
            .url(BASE_URL + "/quiz/submit")
            .post(body)
            .build();

        try (Response submitResponse = client.newCall(submitRequest).execute()) {
            String result = submitResponse.body().string();
            System.out.println("\n==============================================");
            System.out.println("SUBMIT RESPONSE:");
            System.out.println(result);
        }
    }
}
