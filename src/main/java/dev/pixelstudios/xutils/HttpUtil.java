package dev.pixelstudios.xutils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.experimental.UtilityClass;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/** Asynchronous HTTP helpers for JSON requests. */
@UtilityClass
public class HttpUtil {

    /**
     * Sends an asynchronous GET request without additional headers.
     *
     * @return a future completed with the HTTP response, or exceptionally if the request fails
     */
    public static CompletableFuture<Response> get(String url) {
        return get(url, Collections.emptyMap());
    }


    /**
     * Sends an asynchronous GET request with the supplied headers.
     *
     * @return a future completed with the HTTP response, or exceptionally if the request fails
     */
    public static CompletableFuture<Response> get(String url, Map<String, String> headers) {
        return request("GET", url, null, headers);
    }

    /**
     * Sends an asynchronous JSON POST request without additional headers.
     *
     * @return a future completed with the HTTP response, or exceptionally if the request fails
     */
    public static CompletableFuture<Response> post(String url, JsonObject body) {
        return post(url, body, Collections.emptyMap());
    }

    /**
     * Sends an asynchronous JSON POST request with the supplied headers.
     *
     * @return a future completed with the HTTP response, or exceptionally if the request fails
     */
    public static CompletableFuture<Response> post(String url, JsonObject body, Map<String, String> headers) {
        return request("POST", url, body.toString().getBytes(StandardCharsets.UTF_8), headers);
    }

    private static CompletableFuture<Response> request(String method, String url, byte[] body, Map<String, String> headers) {
        return CompletableFuture.supplyAsync(() -> {
            HttpURLConnection connection = null;

            try {
                connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
                connection.setRequestMethod(method);
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setRequestProperty("User-Agent", "XUtils/1.0");

                for (Map.Entry<String, String> header : headers.entrySet()) {
                    connection.setRequestProperty(header.getKey(), header.getValue());
                }

                if (body != null) {
                    connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    connection.setDoOutput(true);
                    connection.setFixedLengthStreamingMode(body.length);

                    try (OutputStream output = connection.getOutputStream()) {
                        output.write(body);
                    }
                }

                int code = connection.getResponseCode();
                InputStream input = code >= 400 ? connection.getErrorStream() : connection.getInputStream();

                return new Response(code, input == null ? "" : read(input));
            } catch (IOException e) {
                throw new CompletionException(e);
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private static String read(InputStream inputStream) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
            StringBuilder builder = new StringBuilder();
            char[] buffer = new char[4096];

            int count;
            while ((count = reader.read(buffer)) != -1) {
                builder.append(buffer, 0, count);
            }

            return builder.toString();
        }
    }

    /**
     * Holds the status code and response body returned by an HTTP request.
     *
     * @param code HTTP status code
     * @param body response body text
     */
    public record Response(int code, String body) {

        /** Response representing a not-found status with an empty body. */
        public static final Response EMPTY = new Response(404, "");

        /**
         * Parses the response body as a JSON object.
         *
         * @throws com.google.gson.JsonSyntaxException if the body is not valid JSON
         * @throws IllegalStateException if the parsed JSON value is not an object
         */
        public JsonObject json() {
            return JsonParser.parseString(body).getAsJsonObject();
        }

        /** Returns whether the HTTP status code indicates success. */
        public boolean success() {
            return code >= 200 && code < 300;
        }

    }

}
