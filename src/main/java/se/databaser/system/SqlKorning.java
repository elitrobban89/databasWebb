package se.databaser.system;

import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Kör en FAST SQL-fråga (aldrig text från besökaren) med JDBC och PreparedStatement, och
 * returnerar kolumner och rader så att sidan kan visa dem som en tabell. Värden från besökaren
 * skickas bara som parametrar (?).
 */
@Component
public class SqlKorning {

    /** numeriska: per kolumn, sant för tal (högerjusteras i tabellen) */
    public record Resultat(List<String> kolumner, List<Boolean> numeriska, List<List<Object>> rader, long millis) {
    }

    private final JdbcTemplate jdbc;

    public SqlKorning(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** @param databas bilverkstad eller vetclinic: frågan körs som efter USE databas */
    public Resultat kor(String databas, String sql, Object... parametrar) {
        return jdbc.execute((ConnectionCallback<Resultat>) con -> {
            String tidigare = con.getCatalog();
            con.setCatalog(databas);
            long start = System.nanoTime();
            // Semikolonet i slutet visas på sidan men skickas inte: JDBC tar en sats i taget
            try (PreparedStatement ps = con.prepareStatement(sql.strip().replaceAll(";$", ""))) {
                for (int i = 0; i < parametrar.length; i++) {
                    ps.setObject(i + 1, parametrar[i]);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    List<String> kolumner = new ArrayList<>();
                    List<Boolean> numeriska = new ArrayList<>();
                    for (int k = 1; k <= meta.getColumnCount(); k++) {
                        kolumner.add(meta.getColumnLabel(k));
                        numeriska.add(arTal(meta.getColumnType(k)));
                    }
                    List<List<Object>> rader = new ArrayList<>();
                    while (rs.next()) {
                        List<Object> rad = new ArrayList<>();
                        for (int k = 1; k <= kolumner.size(); k++) {
                            rad.add(rs.getObject(k));
                        }
                        rader.add(rad);
                    }
                    return new Resultat(kolumner, numeriska, rader, (System.nanoTime() - start) / 1_000_000);
                }
            } finally {
                con.setCatalog(tidigare);
            }
        });
    }

    private static boolean arTal(int sqlTyp) {
        return switch (sqlTyp) {
            case Types.TINYINT, Types.SMALLINT, Types.INTEGER, Types.BIGINT, Types.DECIMAL, Types.NUMERIC,
                 Types.FLOAT, Types.REAL, Types.DOUBLE -> true;
            default -> false;
        };
    }
}
