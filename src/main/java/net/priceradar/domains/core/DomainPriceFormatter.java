package net.priceradar.domains.core;

import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import net.priceradar.PriceRadarException;
import net.priceradar.domains.core.domain.Domain;
import net.priceradar.domains.ports.outbound.DomainRepository;
import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.regex.Pattern;

@Singleton
@RequiredArgsConstructor
public class DomainPriceFormatter {
    private static final Pattern MAJOR_CURRENCIES_PATTERN = Pattern.compile("[\\$€£¥₣C\\$A\\$₽₹R\\$₩₺₦฿]");

    private final DomainRepository repository;

    public boolean isValid(@NonNull String price) {
        return NumberUtils.isCreatable(cleanCurrency(price));
    }

    public BigDecimal format(@NonNull String price, @NonNull String domainId) throws PriceRadarException {
        final var domain = repository.findById(domainId)
                .orElseThrow(() -> new PriceRadarException(String.format("Unable to locate domain by id %s", domainId), null));
        return format(price, domain);
    }

    public BigDecimal format(@NonNull String rawPrice, @NonNull @Valid Domain domain) throws PriceRadarException {

        var price = cleanCurrency(rawPrice).trim();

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

    public String cleanCurrency(@NonNull String price) {
        return MAJOR_CURRENCIES_PATTERN.matcher(price).replaceAll("");
    }
}
