package no.catenda.authz.contract.consumer;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hltech.pact.gen.PactGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/**
 * Auto-generates Pact files from {@code @FeignClient} interfaces using pact-gen,
 * then publishes them to the Judge-d server.
 *
 * <p>Each generated Pact file describes what this service ({@code authz-service-service}) expects
 * from an external provider (e.g. {@code greeting-service}).
 */
// important - disabled by default 'mvn test' invocations, enable with: -Dtest.contract.enabled=true
@EnabledIfSystemProperty(named = "test.contract.enabled", matches = "true")
class PublishConsumerExpectationsTest extends ConsumerContractTestParent {

  private final PactGenerator pactGenerator = new PactGenerator();

  @Test
  void should_publish_auto_generated_expectations_to_judge_d(@TempDir Path tempDir) throws IOException {
    // given — generate Pact files from @FeignClient annotations
    pactGenerator.writePactFiles(
        "no.catenda.authz.infrastructure.rest",
        SERVICE_NAME,
        new ObjectMapper(),
        tempDir.toFile()
    );

    // then — verify at least one pact file was generated
    var pactFiles = tempDir.toFile().listFiles((dir, name) -> name.endsWith(".json"));
    assertThat(pactFiles).isNotEmpty();

    // when — publish each generated pact to Judge-d
    for (File pactFile : pactFiles) {
      var pactJson = Files.readString(pactFile.toPath());
      var providerName = extractProviderName(pactFile.getName());
      judgeDClient().publishExpectations(SERVICE_NAME, resolveJugetDServiceVersion(), providerName, pactJson);
    }
  }
}
