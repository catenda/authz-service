package no.catenda.authz.infrastructure.rest.greetingservice;

import com.hltech.pact.gen.domain.client.feign.InteractionInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "greeting-service",
    url = "${infrastructure.rest.greeting-service.base-url}"
)
interface GreetingServiceFeignClient {

  String URL_PATH_GREETING = "/greeting/";

  @GetMapping(URL_PATH_GREETING)
  @InteractionInfo(responseStatus = HttpStatus.OK)
  GreetingResponseDTO getGreeting(@RequestParam("name") String name);
}
