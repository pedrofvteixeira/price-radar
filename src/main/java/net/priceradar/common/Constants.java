package net.priceradar.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.confluent.kafka.serializers.jackson.Jackson;
import lombok.experimental.UtilityClass;

@UtilityClass
public class Constants {

  public static final ObjectMapper JSON_MAPPER = Jackson.newObjectMapper();

}
