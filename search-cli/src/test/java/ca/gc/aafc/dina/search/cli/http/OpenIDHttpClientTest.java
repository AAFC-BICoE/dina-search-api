package ca.gc.aafc.dina.search.cli.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

import ca.gc.aafc.dina.search.cli.config.ServiceEndpointProperties;
import ca.gc.aafc.dina.search.cli.exceptions.SearchApiException;

import java.util.Map;

@SpringBootTest(properties = { "spring.shell.interactive.enabled=false" })
@EnableAutoConfiguration(exclude={DataSourceAutoConfiguration.class})
public class OpenIDHttpClientTest {

  @Autowired
  private OpenIDHttpClient openIdClient;

  @Autowired
  private ServiceEndpointProperties serviceEndpointProperties;

  @DisplayName("Test Get Data from URL with Null EndpointDescriptor")
  @Test
  public void getDataFromUrlWithNullEndpointDescriptor() {

    assertNotNull(openIdClient);
    Exception exception = Assertions.assertThrows(
      SearchApiException.class, () -> {
        openIdClient.getDataFromUrl(null, null, null);
      });
    String expectedMessage = "Invalid endpoint descriptor, can not be null";
    assertEquals(expectedMessage, exception.getMessage());
  }

  @DisplayName("Test Get Data from URL with valid EndpointDescriptor")
  @Test
  public void getDataFromUrlWithPersonEndpointDescriptor() {

    assertNotNull(openIdClient);
    assertEquals("http://localhost:8082/api/v1/person", serviceEndpointProperties.getApiResourceDescriptorForType("person").url());

    Exception exception =
        Assertions.assertThrows(
            SearchApiException.class, () -> {
              openIdClient.getDataFromUrl(serviceEndpointProperties.getApiResourceDescriptorForType("person"),
                  serviceEndpointProperties.getIndexSettingDescriptorForType("person").relationships(),
                  Map.of()
              );
            });

    // validate that we et the proper exception
    // the exception is due to the fact that Keycloak url won't resolve but we know we got to the http request
    String expectedMessage = "Exception during retrieval from http://localhost:8082/api/v1/person?include=organizations";
    assertEquals(expectedMessage, exception.getMessage());
  }

  @DisplayName("Test collecting-event route keeps the site sparse fieldset")
  @Test
  public void getDataById_collectingEvent_siteSparseFieldsetKept() {
    String id = "01a2760f-3357-75c6-b0ca-95fac4933ac0";
    Exception exception = Assertions.assertThrows(SearchApiException.class,
        () -> openIdClient.getDataById(serviceEndpointProperties.getApiResourceDescriptorForType("collecting-event"),
            serviceEndpointProperties.getIndexSettingDescriptorForType("collecting-event").relationships(),
            Map.of(), id));

    // Keycloak url won't resolve but the message carries the route that was built
    assertTrue(exception.getMessage().startsWith(
        "Exception during retrieval from http://localhost:8085/api/v1/collecting-event/" + id + "?fields[site]=&include="),
        exception.getMessage());
  }

}
