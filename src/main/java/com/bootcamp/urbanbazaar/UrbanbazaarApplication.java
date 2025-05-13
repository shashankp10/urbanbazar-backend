package com.bootcamp.urbanbazaar;

import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.sql.DataSource;
import java.sql.SQLException;

@SpringBootApplication
@EnableAsync
@EnableScheduling
@RequiredArgsConstructor
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
@Slf4j
public class UrbanbazaarApplication {

	private final DataSource dataSource;

	@Value("${spring.jpa.hibernate.ddl-auto}")
	private String ddlMode;

	public static void main(String[] args) {
		SpringApplication.run(UrbanbazaarApplication.class, args);
	}

	@Bean
	public ModelMapper modelMapper() {
		ModelMapper modelMapper = new ModelMapper();
		modelMapper.getConfiguration()
				.setSkipNullEnabled(true)
				.setPropertyCondition(Conditions.isNotNull());
		log.info("Model mapper bean created");
		return modelMapper;
	}

	// Bootstrap method to add data into the db
	@PostConstruct
	public void init() throws SQLException {
		if(ddlMode.equals("create")) {
			log.info("Started executing init-script.sql");
			ScriptUtils.executeSqlScript(
					dataSource.getConnection(),
					new ClassPathResource("init-script.sql")
			);
			log.info("Execution completed data insert into the db");
		}

	}


}
