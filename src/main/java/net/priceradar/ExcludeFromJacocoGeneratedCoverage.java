package net.priceradar;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface ExcludeFromJacocoGeneratedCoverage {}

  // https://www.baeldung.com/jacoco-report-exclude#excluding-with-custom-annotation
  // Starting from JaCoCo 0.8.2, we can exclude classes and methods by annotating them
  // with a custom annotation with the following properties:
  // - the name of the annotation should include Generated.
  // - the retention policy of annotation should be runtime or class.
