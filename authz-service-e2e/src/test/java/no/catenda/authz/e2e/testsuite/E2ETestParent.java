package no.catenda.authz.e2e.testsuite;

import io.restassured.RestAssured;
import no.catenda.authz.e2e.E2EProperties;
import no.catenda.authz.e2e.persistence.JdbiConnection;
import no.catenda.authz.systemtest.TestApiClient;
import no.catenda.authz.utils.DefaultObjectMapperFactory;
import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;


@Tag("e2e")
public class E2ETestParent {

  //IMPORTANT - configuration properties for the targeted environment are red here
  protected final static E2EProperties.EnvironmentProps envProps = E2EProperties.getEnvProps();

  //tool for interaction with API/main
  protected final TestApiClient.MainResourceCli apiCliMain = new TestApiClient.MainResourceCli(
      DefaultObjectMapperFactory.create(),
      envProps.getJwtProvider()
  );

  //tool for interacting with database
  protected final JdbiConnection jdbi = JdbiConnection.connect(envProps.getDatabaseUrl());

  @BeforeAll
  public static void pointRestAssuredToServiceApiBaseUrl(){
    RestAssured.baseURI = envProps.getBaseApiUrl();
  }

  protected Jdbi database() {
    return jdbi.getJdbi();
  }
}