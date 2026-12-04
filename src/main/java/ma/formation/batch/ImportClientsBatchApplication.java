package ma.formation.batch;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class ImportClientsBatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImportClientsBatchApplication.class, args);
    }

    @Bean
    CommandLineRunner run(JobLauncher jobLauncher, Job importClientsJob, JdbcTemplate jdbcTemplate) {
        return args -> {
            JobParameters params = new JobParametersBuilder()
                    .addLong("run.id", System.currentTimeMillis())
                    .toJobParameters();

            var execution = jobLauncher.run(importClientsJob, params);
            System.out.println("Statut du Job : " + execution.getStatus());
            System.out.println("Exit status : " + execution.getExitStatus());

            Integer totalClients = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM CLIENT", Integer.class);
            System.out.println("Nombre de clients valides en base H2 : " + totalClients);
            jdbcTemplate.queryForList("SELECT * FROM CLIENT ORDER BY ID")
                    .forEach(row -> System.out.println("  CLIENT -> " + row));

            System.out.println("Lignes rejetées (REJET_CLIENT) :");
            jdbcTemplate.queryForList("SELECT * FROM REJET_CLIENT ORDER BY ID_LIGNE")
                    .forEach(row -> System.out.println("  REJET  -> " + row));
        };
    }
}
