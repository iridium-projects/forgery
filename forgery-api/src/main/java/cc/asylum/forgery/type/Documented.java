package cc.asylum.forgery.type;

public interface Documented<This extends Documented<This>> {

  This javadoc(final String text);
}
