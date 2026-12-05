package ma.fstt.atelier6;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class Atelier6ApplicationTests {

    @Autowired
    private TestRestTemplate rest;

    private String login(String username, String password) {
        ResponseEntity<Map> res = rest.postForEntity("/api/auth/login",
                Map.of("username", username, "password", password), Map.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        return (String) res.getBody().get("token");
    }

    private HttpHeaders bearer(String token) {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    @Test
    void loginWithBadPasswordIsRejected() {
        ResponseEntity<Map> res = rest.postForEntity("/api/auth/login",
                Map.of("username", "admin", "password", "wrong"), Map.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void protectedEndpointRequiresToken() {
        ResponseEntity<String> res = rest.getForEntity("/api/roles", String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void adminCanListRolesWithJersey() {
        String token = login("admin", "admin123");
        ResponseEntity<List> res = rest.exchange("/api/roles", HttpMethod.GET,
                new HttpEntity<>(bearer(token)), List.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody()).hasSize(3);
    }

    @Test
    void simpleUserCannotListRoles() {
        String token = login("user", "user123");
        ResponseEntity<String> res = rest.exchange("/api/roles", HttpMethod.GET,
                new HttpEntity<>(bearer(token)), String.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @SuppressWarnings("unchecked")
    void graphqlUserManagement() {
        String token = login("admin", "admin123");
        String create = "mutation { createUser(input: {username: \"test1\", email: \"t1@x.ma\", password: \"secret1\", roleIds: [\"2\"]}) { id username roles { name } } }";
        ResponseEntity<Map> res = rest.exchange("/graphql", HttpMethod.POST,
                new HttpEntity<>(Map.of("query", create), bearer(token)), Map.class);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody().get("errors")).isNull();

        ResponseEntity<Map> list = rest.exchange("/graphql", HttpMethod.POST,
                new HttpEntity<>(Map.of("query", "{ users { username permissions } }"), bearer(token)), Map.class);
        List<Map<String, Object>> users = (List<Map<String, Object>>) ((Map<String, Object>) list.getBody().get("data")).get("users");
        assertThat(users).extracting(u -> u.get("username")).contains("admin", "test1");

        // un utilisateur simple n'a pas le droit USERS_READ
        String userToken = login("user", "user123");
        ResponseEntity<Map> denied = rest.exchange("/graphql", HttpMethod.POST,
                new HttpEntity<>(Map.of("query", "{ users { username } }"), bearer(userToken)), Map.class);
        assertThat(denied.getBody().get("errors")).isNotNull();
    }

    @Test
    void corsPreflightIsAllowedForFrontend() {
        HttpHeaders h = new HttpHeaders();
        h.setOrigin("http://localhost:5173");
        h.setAccessControlRequestMethod(HttpMethod.POST);
        h.setAccessControlRequestHeaders(List.of("Authorization", "Content-Type"));
        ResponseEntity<String> res = rest.exchange("/api/auth/login", HttpMethod.OPTIONS, new HttpEntity<>(h), String.class);
        assertThat(res.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(res.getHeaders().getAccessControlAllowOrigin()).isEqualTo("http://localhost:5173");
    }
}
