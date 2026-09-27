package cc.asylum.forgery.model;

import java.util.Objects;

public record Javadoc(String text) {

  public Javadoc {
    Objects.requireNonNull(text, "text");
  }
}
