package ma.formation.batch.writer;

import ma.formation.batch.model.Client;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Component
public class RejectedClientWriter {

    private static final Path REJECT_FILE = Path.of("rejets.csv");
    private final JdbcTemplate jdbcTemplate;

    public RejectedClientWriter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void reject(Client client, String reason) {
        jdbcTemplate.update(
                "INSERT INTO REJET_CLIENT (CLIENT_ID, NOM, EMAIL, AGE, RAISON) VALUES (?, ?, ?, ?, ?)",
                client.getId(), client.getNom(), client.getEmail(), client.getAge(), reason
        );
        String line = String.format("%s,%s,%s,%s,%s%n",
                client.getId(), client.getNom(), client.getEmail(), client.getAge(), reason);
        try {
            if (!Files.exists(REJECT_FILE)) {
                Files.writeString(REJECT_FILE, "id,nom,email,age,raison\n");
            }
            Files.writeString(REJECT_FILE, line, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("[REJET] Erreur écriture rejets.csv : " + e.getMessage());
        }
        System.out.println("[REJET] Client id=" + client.getId() + " rejeté -> " + reason);
    }
}
