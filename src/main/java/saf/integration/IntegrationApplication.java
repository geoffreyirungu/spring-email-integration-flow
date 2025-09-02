package saf.integration;

import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import saf.integration.dto.EmailDto;

@Slf4j
@RequiredArgsConstructor
@SpringBootApplication
public class IntegrationApplication {

	private final MessageChannel csvChannel;

	public static void main(String[] args) {
		SpringApplication.run(IntegrationApplication.class, args);
	}

	@Bean
	CommandLineRunner postCsv(){
		return args -> {

			EmailDto report = new EmailDto(Arrays.asList(
                new String[]{"Value1", "Value2"},
                new String[]{"Value3", "Value4"}
        	),EmailDto.Type.REPORT);

			EmailDto dataDump = new EmailDto(500,EmailDto.Type.DATA_DUMP);

			EmailDto client = new EmailDto(4,EmailDto.Type.CLIENT);
			
			csvChannel.send(MessageBuilder.withPayload(report)
			.build());
			 
			csvChannel.send(MessageBuilder.withPayload(dataDump)
			.build());
			
			csvChannel.send(MessageBuilder.withPayload(client)
			.build());
			
		};
			
		
	}

}
