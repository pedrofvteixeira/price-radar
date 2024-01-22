package net.priceradar.domains.core;

import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import net.priceradar.PriceRadarException;
import net.priceradar.domains.core.domain.Domain;
import net.priceradar.domains.ports.inbound.DomainPriceService;
import net.priceradar.domains.ports.outbound.DomainRepository;
import net.priceradar.domains.ports.outbound.WebParser;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Optional;
import java.util.regex.Pattern;

import static net.priceradar.PriceRadarException.onRead;
import static org.apache.commons.lang3.math.NumberUtils.isCreatable;

@Singleton
@RequiredArgsConstructor
public class DomainPriceServiceImpl implements DomainPriceService {

    static final Pattern MAJOR_CURRENCIES_REGEX = Pattern.compile("[\\$€£¥₣C\\$A\\$₽₹R\\$₩₺₦฿]");

    private final WebParser webParser;
    private final DomainRepository repository;

    public Optional<BigDecimal> fetchPriceFromUrl(@NonNull String url, @NonNull String domainId) {
        var domain = repository.findById(domainId)
                .orElseThrow(() -> new PriceRadarException(String.format("Unable to locate domain by id %s", domainId), null));
        return fetchPriceFromUrl(url, domain);
    }

    @Override
    public Optional<BigDecimal> fetchPriceFromUrl(@NonNull String url, @NonNull @Valid Domain domain) {
        try {
            var optionalPrice = webParser.getText(url, domain.getPriceXpath());
            if (optionalPrice.isEmpty() || !isCreatable(maskDecimalsSymbol(sanitize(optionalPrice.get(), domain), domain))) {
                return Optional.empty();
            }

            var price = sanitize(optionalPrice.get(), domain);
            if (domain.isDecimalsAreSeparate() && domain.getDecimalsPriceXpath()!=null) {
                var decimals = webParser.getText(url, domain.getDecimalsPriceXpath()).orElse("0");
                price = price + domain.getPriceDecimalSymbol() + decimals;
            }
            return Optional.of(format(price, domain));
        } catch (Exception ex) {
            throw onRead("", ex);
        }
    }

    private BigDecimal format(@NonNull String price, @NonNull Domain domain) throws PriceRadarException {
        try {
            DecimalFormatSymbols dfs = DecimalFormatSymbols.getInstance();
            dfs.setDecimalSeparator(domain.getPriceDecimalSymbol());
            dfs.setGroupingSeparator(domain.getPriceGroupSymbol());
            DecimalFormat df = new DecimalFormat();
            df.setDecimalFormatSymbols(dfs);
            return BigDecimal.valueOf(df.parse(price).floatValue()).setScale(2, RoundingMode.HALF_EVEN);
        } catch (Exception e) {
            throw new PriceRadarException(String.format("Unable to parse price %s for domain %s", price, domain), e);
        }
    }

    private String sanitize(@NonNull String price, @NonNull Domain domain) {
        return MAJOR_CURRENCIES_REGEX.matcher(price).replaceAll("")
                .replace(String.valueOf(domain.getPriceGroupSymbol()), "")
                .trim();
    }

    private String maskDecimalsSymbol(@NonNull String price, @NonNull Domain domain) {
        // NumberUtils is hardcoded to only work with '.' (dot) as decimal symbol
        // If we happen to come across a valid price that uses ',' (comma) as decimal symbol,
        // NumberUtils will flag it as invalid, despite being quite valid
        var decimalSymbol = String.valueOf(domain.getPriceDecimalSymbol());
        return ".".equals(decimalSymbol) ? price:price.replace(decimalSymbol, ".");
    }
}
