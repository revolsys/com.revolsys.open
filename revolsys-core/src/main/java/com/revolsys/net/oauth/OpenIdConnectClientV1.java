package com.revolsys.net.oauth;

<<<<<<< HEAD
import java.util.function.Function;

import org.apache.hc.core5.http.io.support.ClassicRequestBuilder;

import com.revolsys.net.http.apache5.ApacheHttp;
import com.revolsys.record.io.format.json.JsonObject;
import com.revolsys.record.io.format.json.JsonParser;
=======
import com.revolsys.collection.json.JsonObject;
import com.revolsys.http.HttpRequestBuilder;
import com.revolsys.record.io.format.json.JsonIo;
>>>>>>> origin/main
import com.revolsys.spring.resource.Resource;

public class OpenIdConnectClientV1 extends OpenIdConnectClient {

  public static OpenIdConnectClientV1 microsoftV1(final String tenantId) {
    final String url = String
      .format("https://login.microsoftonline.com/%s/.well-known/openid-configuration", tenantId);
    return newClientV1(url);
  }

  public static OpenIdConnectClientV1 microsoftV1Common() {
    return microsoftV1("common");
  }

  private static OpenIdConnectClientV1 newClientV1(final String url) {
    final Resource resource = Resource.getResource(url);
    final JsonObject config = JsonIo.read((Object)resource);
    if (config == null || config.isEmpty()) {
      throw new IllegalArgumentException("Not a valid .well-known/openid-configuration");
    } else {
      final OpenIdConnectClientV1 client = new OpenIdConnectClientV1(config);
      client.setUrl(url);
      return client;
    }
  }

  public OpenIdConnectClientV1(final JsonObject config) {
    super(config);
  }

  public BearerTokenRefresher newTokenRefresh(
    final OpenIdScope resource) {
    return bearerToken -> tokenClientCredentials(resource);
  }

<<<<<<< HEAD
  private OpenIdBearerToken getOpenIdBearerToken(final ClassicRequestBuilder requestBuilder,
    final OpenIdResource resource) {
    final JsonObject response = ApacheHttp.getJson(requestBuilder);
    return new OpenIdBearerToken(this, response, resource);
  }

  public OpenIdBearerToken tokenClientCredentials(final OpenIdResource resource) {
    final ClassicRequestBuilder requestBuilder = tokenBuilder("client_credentials", true);
=======
  private OpenIdBearerToken getOpenIdBearerToken(final HttpRequestBuilder requestBuilder,
    final OpenIdScope resource) {
    final var response = requestBuilder.responseAsJson();
    return new OpenIdBearerToken(this, response, resource);
  }

  public OpenIdBearerToken tokenClientCredentials(final OpenIdScope resource) {
    final var requestBuilder = tokenBuilder("client_credentials", true);
>>>>>>> origin/main
    if (resource != null) {
      requestBuilder.addParameter("resource", resource.getScope());
    }
    return getOpenIdBearerToken(requestBuilder, resource);
  }

<<<<<<< HEAD
  public OpenIdBearerToken tokenRefresh(final String refreshToken, final OpenIdResource resource) {
    final ClassicRequestBuilder requestBuilder = tokenBuilder("refresh_token", true);
=======
  public OpenIdBearerToken tokenRefresh(final String refreshToken, final OpenIdScope resource) {
    final var requestBuilder = tokenBuilder("refresh_token", true);
>>>>>>> origin/main
    requestBuilder.addParameter("refresh_token", refreshToken);
    if (resource != null) {
      requestBuilder.addParameter("resource", resource.getScope());
    }
    return getOpenIdBearerToken(requestBuilder, resource);
  }
}
