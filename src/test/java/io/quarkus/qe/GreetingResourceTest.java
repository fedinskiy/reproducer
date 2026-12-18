package io.quarkus.qe;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class GreetingResourceTest {

    @Test
    public void testHelloEndpoint() {
        given()
          .when().get("/hello")
          .then()
             .statusCode(200)
             .body(is("Hello from RESTEasy Reactive"));
    }

    @Test
    public void sendInvalidJSONPayload() {
        String jsonPayload =getInvalidJSONPayload();
        Response response = given()
                .contentType(ContentType.JSON)
                .body(jsonPayload)
                .when()
                .post("/football/upload-football-json");
        Assertions.assertEquals(500, response.statusCode(),
                "Body is " + response.body().asString());
        System.out.println(response.body().asString());
        response
                .then()
                .body(containsString("Invalid token=CURLYOPEN"),
                        containsString("Expected tokens are: [COMMA]"));
    }

    @Test
    public void sendJSONPayLoadWithNullIntegerField() {
        String jsonPayload = getNullJsonPayload();
        given()
                .contentType(ContentType.JSON)
                .body(jsonPayload)
                .when()
                .post("/football/upload-football-json")
                .then()
                .statusCode(500)
                .body(containsString("Unable to deserialize property 'euroCups' "));
    }

    @Test
    public void sendASingleJSONObject() {
        FootballTeam teamX = new FootballTeam(
                "Single Team",
                "Pink",
                3,
                LocalDate.of(1900, 1, 1),
                "A",
                Arrays.asList("You", "You"));

        Response response = given()
                .contentType(ContentType.JSON)
                .body(teamX)
                .when()
                .post("/football/upload-football-json");

        assertEquals(500, response.statusCode(), response.body().asString());
        assertTrue(response.body().asString().contains(
                "Incorrect position for processing type: interface java.util.List. Received event: START_OBJECT Allowed: [START_ARRAY]"));
    }

    @Test
    public void sendASingleJSONDirectly() {
        Response response = given()
                .contentType(ContentType.JSON)
                .body("""
                  {
                    "name": "Single Team",
                    "colorTShirt": "Pink",
                    "euroCups": 3,
                    "foundationDate": "1900-01-01",
                    "stadium": "A",
                    "keyPlayers": [
                      "You",
                      "You"
                    ]
                  }
""")
                .when()
                .post("/football/upload-football-json");

        assertEquals(500, response.statusCode(), response.body().asString());
        assertTrue(response.body().asString().contains(
                "Incorrect position for processing type: interface java.util.List. Received event: START_OBJECT Allowed: [START_ARRAY]"));
    }

    private String getNullJsonPayload() {
        return """
                [
                  {
                    "name": null,
                    "colorTShirt": "White",
                    "euroCups": 3
                  },
                  {
                    "name": "France",
                    "colorTShirt": "Blue",
                    "euroCups":null
                  },
                  {
                    "name": "Czechia",
                    "colorTShirt": "White",
                    "euroCups": 0
                  }
                ]
                """;
    }

    private String getInvalidJSONPayload() {
        return """
[
  {
    "name": "Germany",
    "colorTShirt": "White",
    "euroCups": 3
  }
  {
    "name": "Spain",
    "colorTShirt": "Red",
    "euroCups": 3
  }
  invalid
  {
    "name": "France",
    "colorTShirt": "Blue",
    "euroCups":
  },
  {
    "name": "Denmark",
    "colorTShirt": "White",
    "euroCups": 1
  }
  ]
                """;
    }

}