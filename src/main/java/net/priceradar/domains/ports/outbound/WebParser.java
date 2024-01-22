package net.priceradar.domains.ports.outbound;

import lombok.NonNull;

import java.util.Optional;

public interface WebParser {

  Optional<String> getText(@NonNull String url, @NonNull String xpath);
}
