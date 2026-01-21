package org.example.api;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.example.config.ConfigManager;
import org.example.models.AuthRequest;

import static io.restassured.RestAssured.given;
import static org.example.api.ApiPaths.LOGIN_PATH;
import static org.example.api.ApiPaths.LOGOUT_PATH;


public final class ApiClient {
    private static final AllureRestAssured ALLURE_FILTER = new AllureRestAssured();

    private final RequestSpecification requestSpec;

    public ApiClient() {
        var cfg = ConfigManager.getInstance();
        long timeoutMs = Long.parseLong(cfg.apiTimeoutMs());

        RestAssuredConfig raConfig = RestAssuredConfig.config().httpClient(
                HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", (int) timeoutMs)
                        .setParam("http.socket.timeout", (int) timeoutMs)
                        .setParam("http.connection-manager.timeout", (int) timeoutMs)
        );

        this.requestSpec = new RequestSpecBuilder()
                .setBaseUri(cfg.baseApiUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setConfig(raConfig)
                .build()
                .filter(ALLURE_FILTER);
    }

    public Response get(String path) {
        return given().spec(requestSpec).get(path);
    }

    public Response post(String path, Object body) {
        return given().spec(requestSpec).body(body).post(path);
    }

    public void assertStatus(Response resp, int expectedStatus) {
        resp.then().statusCode(expectedStatus);
    }

    private RequestSpecification withBearer(String token) {
        return new RequestSpecBuilder()
                .addRequestSpecification(requestSpec)
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    public Response getWithBearer(String path, String token) {
        return given().spec(withBearer(token)).get(path);
    }

    public Response postWithBearer(String path, Object body, String token) {
        return given().spec(withBearer(token)).body(body).post(path);
    }

    public Response postWithBearer(String path, String token) {
        return given().spec(withBearer(token)).post(path);
    }

    public Response login(AuthRequest body) {
        return given()
                .spec(requestSpec)
                .body(body)
                .post(LOGIN_PATH);
    }

    public Response logout(String token) {
        return postWithBearer(LOGOUT_PATH, token);
    }
}
