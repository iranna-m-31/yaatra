package com.yaatraa.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RestateRegistrationHelper {

  private static final Logger LOGGER = LoggerFactory.getLogger(RestateRegistrationHelper.class);

  private RestateRegistrationHelper() {}

  public static boolean registerDeployment(String restateServerUrl, String deployUri) {
    return registerDeployment(restateServerUrl, deployUri, 1, 0);
  }

  public static boolean registerDeployment(
      String restateServerUrl, String deployUri, int maxAttempts, long delayMs) {
    String base = restateServerUrl.replaceAll("/+$", "");
    String body = "{\"uri\":\"" + deployUri + "\"}";

    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      try {
        java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
        java.net.http.HttpRequest request =
            java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create(base + "/deployments"))
                .header("content-type", "application/json")
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(body))
                .build();
        java.net.http.HttpResponse<String> response =
            client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
        int status = response.statusCode();
        if (status >= 200 && status < 300) {
          return true;
        }
        LOGGER.debug(
            "Restate deployment register attempt {}/{} returned {}: {}",
            attempt,
            maxAttempts,
            status,
            response.body());
      } catch (Exception ex) {
        LOGGER.debug(
            "Restate deployment register attempt {}/{} failed: {}",
            attempt,
            maxAttempts,
            ex.getMessage());
      }

      if (attempt < maxAttempts && delayMs > 0) {
        try {
          Thread.sleep(delayMs);
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          return false;
        }
      }
    }
    return false;
  }
}
