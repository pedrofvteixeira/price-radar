package net.priceradar.domains.adapters;

import io.micronaut.cache.annotation.CacheConfig;
import io.micronaut.cache.annotation.Cacheable;
import io.micronaut.cache.interceptor.CacheKeyGenerator;
import io.micronaut.core.annotation.AnnotationMetadata;
import io.micronaut.core.annotation.Introspected;
import jakarta.inject.Singleton;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.priceradar.PriceRadarException;
import net.priceradar.domains.ports.outbound.WebParser;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Slf4j
@Singleton
@RequiredArgsConstructor
@CacheConfig(value = "local", keyGenerator = JsoupDomainParser.KeyGenerator.class)
public class JsoupDomainParser implements WebParser {

    private final JsoupConnectConfig config;

    @Override
    public Optional<String> getText(@NonNull String url, @NonNull String xpath) {
        var doc = getDocument(url);
        return Optional.ofNullable(doc!=null ? doc.selectXpath(xpath).text() : null);
    }

    @Override
    public Optional<String> getImageUrl(@NonNull String url, @NonNull String xpath) {
        return getAttribute(url, xpath, "src");
    }

    public Optional<String> getAttribute(@NonNull String url, @NonNull String xpath, @NonNull String attributeName) {
        var doc = getDocument(url);
        return Optional.ofNullable(doc!=null ? doc.selectXpath(xpath).attr(attributeName) : null);
    }

    @Cacheable
    Document getDocument(@NonNull String url) throws PriceRadarException {
        try {
            return Jsoup.parse(new URI(url).toURL().openStream(), StandardCharsets.UTF_8.name(), url);
        } catch (Exception ex) {
            // fallback approach
            try {
                return Jsoup.connect(url)
                        .headers(config.headers())
                        .userAgent(config.agent())
                        .timeout(config.timeout())
                        .referrer(config.referrer())
                        .followRedirects(config.redirects())
                        .get();
            } catch (Exception ex2) {
                throw new PriceRadarException(ex2);
            }
        }
    }

    @Introspected
    static class KeyGenerator implements CacheKeyGenerator {
        @Override
        public Object generateKey(final AnnotationMetadata metadata, final Object... params) {
            return "url#" + StringUtils.join(params, "#"); // StringUtils.join() is NPE-safe
        }
    }
}
