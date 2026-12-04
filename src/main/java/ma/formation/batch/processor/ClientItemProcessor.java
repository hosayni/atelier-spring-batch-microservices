package ma.formation.batch.processor;

import ma.formation.batch.model.Client;
import ma.formation.batch.writer.RejectedClientWriter;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ClientItemProcessor implements ItemProcessor<Client, Client> {

    private final RejectedClientWriter rejectedWriter;
    private final JdbcTemplate jdbcTemplate;

    public ClientItemProcessor(RejectedClientWriter rejectedWriter, JdbcTemplate jdbcTemplate) {
        this.rejectedWriter = rejectedWriter;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Client process(Client client) {
        if (client.getId() == null || client.getId() <= 0) {
            rejectedWriter.reject(client, "ID invalide ou manquant");
            return null;
        }
        if (client.getNom() == null || client.getNom().isBlank()) {
            rejectedWriter.reject(client, "Nom obligatoire vide");
            return null;
        }
        if (client.getEmail() == null ||
                !client.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            rejectedWriter.reject(client, "Format e-mail invalide");
            return null;
        }
        if (client.getAge() == null || client.getAge() < 16 || client.getAge() > 100) {
            rejectedWriter.reject(client, "Age hors intervalle [16..100]");
            return null;
        }
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM CLIENT WHERE ID = ?", Integer.class, client.getId());
        if (count != null && count > 0) {
            rejectedWriter.reject(client, "ID déjà présent en base (doublon)");
            return null;
        }

        client.setNom(client.getNom().trim().toUpperCase());
        client.setEmail(client.getEmail().trim().toLowerCase());
        return client;
    }
}
