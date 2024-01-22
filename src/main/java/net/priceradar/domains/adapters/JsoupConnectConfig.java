package net.priceradar.domains.adapters;

import io.micronaut.context.annotation.ConfigurationProperties;

import java.util.Map;

@ConfigurationProperties("jsoup.connect")
public record JsoupConnectConfig(
  Integer timeout, // millis
  String agent,
  Boolean redirects,
  String referrer,
  Map<String, String> headers
){
}
