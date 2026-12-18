package api;

import java.net.http.HttpClient;

public class ApiClient {

    public static final String BASE_URL = "https://gestcafe-backend.onrender.com/";

    public static final HttpClient CLIENT = HttpClient.newHttpClient();

}