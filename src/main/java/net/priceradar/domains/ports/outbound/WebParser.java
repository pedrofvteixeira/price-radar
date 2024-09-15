package net.priceradar.domains.ports.outbound;

import java.util.Optional;

public interface WebParser {

    Optional<String> getText(String url, String xpath);

    Optional<String> getImageUrl(String url, String xpath);
}
