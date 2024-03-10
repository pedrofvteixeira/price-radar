package net.priceradar.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.confluent.kafka.serializers.jackson.Jackson;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.experimental.UtilityClass;
import net.priceradar.PriceRadarException;
import net.priceradar.items.core.domain.Item;

import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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

    public static Item removeAllButLatestPrice(@NonNull @Valid Item item) {
        var itemWithSortedPrices = sortPricesAscending(item);
        var latestPrice = itemWithSortedPrices.getPrices()!=null ? itemWithSortedPrices.getPrices().getLast():null;
        item.setPrices(latestPrice!=null ? List.of(latestPrice):List.of());
        return item;
    }

    public static Item sortPricesAscending(@NonNull @Valid Item item) {
        var allPrices = new ArrayList<>(item.getPrices()!=null ? item.getPrices():List.of());
        allPrices.sort(Comparator.comparing(price -> price.getId().getCreatedAt()));
        item.setPrices(allPrices);
        return item;
    }
}
