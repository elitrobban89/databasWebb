package se.databaser.system;

import java.net.ConnectException;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;

/**
 * Översätter ett fel från databasen till svenska. Felkoderna är MySQL:s egna, så att sidan kan
 * säga vilken regel i tabellen som stoppade ändringen.
 */
public final class DatabasFel {

    /** Text till besökaren och MySQL:s eget meddelande (null om felet kom från appen). */
    public record Meddelande(String text, String mysql) {
    }

    private DatabasFel() {
    }

    /** Sant om databasen inte går att nå, t.ex. för att MySQL fortfarande startar. */
    public static boolean arAnslutningsfel(Throwable fel) {
        for (Throwable t = fel; t != null; t = t.getCause()) {
            if (t instanceof SQLTransientConnectionException || t instanceof ConnectException) {
                return true;
            }
            if (t instanceof SQLException sql && sql.getSQLState() != null && sql.getSQLState().startsWith("08")) {
                return true;
            }
            if (t.getClass().getSimpleName().equals("CommunicationsException")) {
                return true;
            }
            if (t.getCause() == t) {
                break;
            }
        }
        return false;
    }

    public static Meddelande tolka(Throwable fel) {
        if (fel instanceof Regelbrott) {
            return new Meddelande(fel.getMessage(), null);
        }
        SQLException sql = sqlOrsak(fel);
        if (sql == null) {
            return new Meddelande("Något gick fel: " + fel.getClass().getSimpleName(), fel.getMessage());
        }
        String text = switch (sql.getErrorCode()) {
            case 1062 -> sql.getMessage() != null && sql.getMessage().contains("PRIMARY")
                    ? "PRIMARY KEY stoppade ändringen: nyckeln finns redan i en annan rad."
                    : "UNIQUE stoppade ändringen: värdet finns redan i en annan rad.";
            case 3819 -> "CHECK stoppade ändringen: värdet bryter mot ett villkor i tabellen.";
            case 1451 -> "FOREIGN KEY stoppade ändringen: andra rader pekar fortfarande på den här raden.";
            case 1452 -> "FOREIGN KEY stoppade ändringen: raden pekar på något som inte finns.";
            case 1406 -> "Texten är längre än kolumnen tillåter (VARCHAR).";
            case 1048 -> "NOT NULL stoppade ändringen: ett obligatoriskt fält är tomt.";
            case 1264 -> "Talet är för stort för kolumnen (DECIMAL).";
            default -> "Databasen sa nej.";
        };
        return new Meddelande(text, sql.getMessage());
    }

    private static SQLException sqlOrsak(Throwable fel) {
        SQLException hittad = null;
        for (Throwable t = fel; t != null; t = t.getCause()) {
            if (t instanceof SQLException sql) {
                hittad = sql;
            }
            if (t.getCause() == t) {
                break;
            }
        }
        return hittad;
    }
}
