package no.catenda.authz.systemtest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalManagementPort;


class ManagementApiSystemTest extends SystemTestParent {

  private static int managementPort;

  @BeforeAll
  static void setManagementPort(@LocalManagementPort int port) {
    managementPort = port;
  }

  @Test
  void management_api__actuator_root__should_return_links_to_available_endpoints() {
    RestAssured.given()
        .port(managementPort)
        .get("/actuator")
        .then()
        .statusCode(200)
        .body("_links", hasKey("health"))
        .body("_links", hasKey("metrics"))
        .body("_links", hasKey("info"));
  }

  @Test
  void management_api__health__should_return_status_up() {
    RestAssured.given()
        .port(managementPort)
        .get("/actuator/health")
        .then()
        .statusCode(200)
        .body("status", is("UP"));
  }

  @Test
  void management_api__health_liveness__should_return_status_up() {
    RestAssured.given()
        .port(managementPort)
        .get("/actuator/health/liveness")
        .then()
        .statusCode(200)
        .body("status", is("UP"));
  }

  @Test
  void management_api__health_readiness__should_return_status_up() {
    RestAssured.given()
        .port(managementPort)
        .get("/actuator/health/readiness")
        .then()
        .statusCode(200)
        .body("status", is("UP"));
  }

  @Test
  void management_api__health__should_contain_db_and_diskspace_details() {
    RestAssured.given()
        .port(managementPort)
        .get("/actuator/health")
        .then()
        .statusCode(200)
        .body("components.db.status", is("UP"))
        .body("components.diskSpace.status", is("UP"));
  }

  @Test
  void management_api__info__should_return_ok() {
    RestAssured.given()
        .port(managementPort)
        .get("/actuator/info")
        .then()
        .statusCode(200);
  }

  @Test
  void management_api__metrics__should_return_available_metric_names() {
    RestAssured.given()
        .port(managementPort)
        .get("/actuator/metrics")
        .then()
        .statusCode(200)
        .body("names", notNullValue());
  }

  @Test
  void management_api__liquibase__should_return_ok() {
    RestAssured.given()
        .port(managementPort)
        .get("/actuator/liquibase")
        .then()
        .statusCode(200);
  }
}
