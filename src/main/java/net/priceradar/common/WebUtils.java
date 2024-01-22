package net.priceradar.common;

import java.net.URI;
import java.net.URL;
import lombok.NonNull;
import lombok.experimental.UtilityClass;
import net.priceradar.PriceRadarException;

@UtilityClass
public class WebUtils {

  public static String parseHostFromUrl(@NonNull URL url) {
    return url.getHost().startsWith("www.") ? url.getHost().substring(4) : url.getHost();
  }

  public static String getStringUrl(@NonNull URI uri) {
    try {
      return uri.toURL().toString();
    } catch (Exception e) {
      throw new PriceRadarException(e);
    }
  }
}
