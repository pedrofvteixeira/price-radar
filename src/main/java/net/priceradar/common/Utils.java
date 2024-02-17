package net.priceradar.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.confluent.kafka.serializers.jackson.Jackson;
import lombok.NonNull;
import lombok.experimental.UtilityClass;
import net.priceradar.PriceRadarException;

import java.net.URI;
import java.net.URL;

import static org.apache.commons.lang3.StringUtils.containsAnyIgnoreCase;

@UtilityClass
public class Utils {

    public static final ObjectMapper JSON_MAPPER = Jackson.newObjectMapper();

    public static String parseHostFromUrl(@NonNull URL url) {
        return url.getHost().startsWith("www.") ? url.getHost().substring(4):url.getHost();
    }

    public static String getStringUrl(@NonNull URI uri) {
        try {
            return uri.toURL().toString();
        } catch (Exception e) {
            throw new PriceRadarException(e);
        }
    }

    public static boolean containsSqlReservedKeywords(@NonNull String s) {
        return containsAnyIgnoreCase(s, "select", "from", "where", "drop", "insert", "update", "commit", "delete");
    }
}
