package com.example.study;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;

/** 세션은 언제 만들어지나? HttpSession 파라미터와 getSession(false). */
class Q5SessionTest extends PostgresTest {

    @Value("${local.server.port}") int port;

    @Test
    void HttpSession을_파라미터로_받으면_로그인에_실패해도_세션이_생긴다() throws Exception {
        var response = post("/login", "{\"email\":\"nobody@test.com\",\"password\":\"secret1\"}");

        System.out.println("[Q5] login " + response.statusCode() + " " + response.headers().firstValue("set-cookie"));
        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.headers().firstValue("set-cookie")).hasValueSatisfying(c -> assertThat(c).startsWith("JSESSIONID="));
    }

    @Test
    void getSession_false는_세션이_없으면_만들지_않는다() throws Exception {
        var response = post("/logout", "");

        System.out.println("[Q5] logout " + response.statusCode() + " " + response.headers().firstValue("set-cookie"));
        assertThat(response.statusCode()).isEqualTo(204);
        assertThat(response.headers().firstValue("set-cookie")).isEmpty();
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/users" + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }
}
