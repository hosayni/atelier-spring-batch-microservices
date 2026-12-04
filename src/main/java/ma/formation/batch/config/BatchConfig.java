package ma.formation.batch.config;

import ma.formation.batch.model.Client;
import ma.formation.batch.processor.ClientItemProcessor;
import org.springframework.batch.core.*;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
public class BatchConfig {

    @Bean
    public FlatFileItemReader<Client> clientReader() {
        BeanWrapperFieldSetMapper<Client> mapper = new BeanWrapperFieldSetMapper<>();
        mapper.setTargetType(Client.class);

        return new FlatFileItemReaderBuilder<Client>()
                .name("clientReader")
                .resource(new ClassPathResource("clients.csv"))
                .delimited()
                .names("id", "nom", "email", "age")
                .fieldSetMapper(mapper)
                .linesToSkip(1)
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<Client> clientWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Client>()
                .dataSource(dataSource)
                .sql("INSERT INTO CLIENT (ID, NOM, EMAIL, AGE) VALUES (:id, :nom, :email, :age)")
                .beanMapped()
                .build();
    }

    @Bean
    public StepExecutionListener stepMetricsListener() {
        return new StepExecutionListener() {
            @Override
            public ExitStatus afterStep(StepExecution stepExecution) {
                System.out.printf("[METRICS %s] lues=%d | écrites=%d | rejetées(filtrées)=%d%n",
                        stepExecution.getStepName(),
                        stepExecution.getReadCount(),
                        stepExecution.getWriteCount(),
                        stepExecution.getFilterCount());
                return stepExecution.getExitStatus();
            }
        };
    }

    @Bean
    public Step importClientsStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<Client> clientReader,
            ClientItemProcessor processor,
            JdbcBatchItemWriter<Client> clientWriter,
            StepExecutionListener stepMetricsListener) {

        return new StepBuilder("importClientsStep", jobRepository)
                .<Client, Client>chunk(3, transactionManager)
                .reader(clientReader)
                .processor(processor)
                .writer(clientWriter)
                .listener(stepMetricsListener)
                .build();
    }

    @Bean
    public JdbcCursorItemReader<Client> validClientsDbReader(DataSource dataSource) {
        return new JdbcCursorItemReaderBuilder<Client>()
                .name("validClientsDbReader")
                .dataSource(dataSource)
                .sql("SELECT ID, NOM, EMAIL, AGE FROM CLIENT ORDER BY ID")
                .rowMapper((rs, rowNum) -> new Client(
                        rs.getInt("ID"),
                        rs.getString("NOM"),
                        rs.getString("EMAIL"),
                        rs.getInt("AGE")))
                .build();
    }

    @Bean
    public FlatFileItemWriter<Client> validClientsCsvWriter() {
        return new FlatFileItemWriterBuilder<Client>()
                .name("validClientsCsvWriter")
                .resource(new FileSystemResource("clients-valides.csv"))
                .headerCallback(w -> w.write("id,nom,email,age"))
                .delimited()
                .delimiter(",")
                .names("id", "nom", "email", "age")
                .build();
    }

    @Bean
    public Step exportValidClientsStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            JdbcCursorItemReader<Client> validClientsDbReader,
            FlatFileItemWriter<Client> validClientsCsvWriter) {

        return new StepBuilder("exportValidClientsStep", jobRepository)
                .<Client, Client>chunk(3, transactionManager)
                .reader(validClientsDbReader)
                .writer(validClientsCsvWriter)
                .build();
    }

    @Bean
    public Job importClientsJob(
            JobRepository jobRepository,
            Step importClientsStep,
            Step exportValidClientsStep) {
        return new JobBuilder("importClientsJob", jobRepository)
                .start(importClientsStep)
                .next(exportValidClientsStep)
                .build();
    }
}
