package net.priceradar;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import static java.lang.String.format;
import static net.priceradar.PriceRadarException.Operation.*;

@Slf4j
public class PriceRadarException extends RuntimeException {

  public PriceRadarException(Throwable t) {
    super(t);
    log.error("", t);
  }

  public PriceRadarException(@NonNull String msg, Throwable t) {
    super(msg, t);
    log.error(msg, t);
  }

  public PriceRadarException(@NonNull Operation operation, @NonNull String msg, Throwable t) {
    this(format("[%s] %s", operation, msg),  t);
  }

  public static PriceRadarException onCreate(@NonNull String msg) {
    return onCreate(msg, null);
  }

  public static PriceRadarException onCreate(@NonNull String msg, Throwable t) {
    return new PriceRadarException(CREATE, msg, t);
  }

  public static PriceRadarException onRead(@NonNull String msg) {
    return onCreate(msg, null);
  }

  public static PriceRadarException onRead(@NonNull String msg, Throwable t) {
    return new PriceRadarException(READ, msg, t);
  }

  public static PriceRadarException onUpdate(@NonNull String msg) {
    return onCreate(msg, null);
  }

  public static PriceRadarException onUpdate(@NonNull String msg, Throwable t) {
    return new PriceRadarException(CREATE, msg, t);
  }

  public static PriceRadarException onDelete(@NonNull String msg) {
    return onCreate(msg, null);
  }

  public static PriceRadarException onDelete(@NonNull String msg, Throwable t) {
    return new PriceRadarException(DELETE, msg, t);
  }

  public enum Operation {
    CREATE, READ, UPDATE, DELETE
  }

}
