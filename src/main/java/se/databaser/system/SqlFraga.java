package se.databaser.system;

/** En SQL-fråga som visas på sidan tillsammans med sitt resultat. */
public record SqlFraga(String nummer, String rubrik, String forklaring, String sql, SqlKorning.Resultat resultat) {
}
