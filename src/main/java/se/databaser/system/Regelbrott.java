package se.databaser.system;

/** En regel som appen själv kontrollerar, till exempel att en tid är fullbokad. */
public class Regelbrott extends RuntimeException {

    public Regelbrott(String meddelande) {
        super(meddelande);
    }
}
