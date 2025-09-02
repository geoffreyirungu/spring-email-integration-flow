package saf.integration.config;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.FileSystemResource;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.MessageHandlerSpec;
import org.springframework.integration.mail.MailSendingMessageHandler;
import org.springframework.integration.mail.dsl.Mail;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.messaging.MessageChannel;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import saf.integration.dto.EmailDto;
import saf.integration.service.CsvService;

@Slf4j
@RequiredArgsConstructor
@Configuration
public class EmailIntegrationConfig {

    private final  CsvService csvService;
    private final EmailConfig emailConfig;
    private final String filename = filename();

    @Bean
    @Primary
    public MessageChannel csvOutputChannel() {
        return new DirectChannel();
    }

    private String filename(){
        SimpleDateFormat sdf = new SimpleDateFormat("dd_MM_yyyy HH_mm_ss");
        String fileNameSuffix = sdf.format(new Date());
        return String.format("Report %s.csv", fileNameSuffix);
    }

    @Bean
    public IntegrationFlow sendEmailFlow() {
        return IntegrationFlow.from("csvOutputChannel")
            .<EmailDto,String>route(
                message -> {
                    log.info("Routing... {}",message.getType().toString());
                    return message.getType().toString();
                },
                mapping -> 
                    mapping
                        .subFlowMapping("REPORT", r -> r.transform(this::reportMail)
                                                    .handle(emailSendingHandler()))
                        .subFlowMapping("DATA_DUMP", r -> r.transform(this::dataDumpMail)
                                                            .handle(emailSendingHandler()))
                        .subFlowMapping("CLIENT", r -> r.transform(this::clientMail)
                                                            .handle(emailSendingHandler()))
            )
            .get();
    }

    private MimeMessage reportMail(EmailDto message){
        List<String[]> data = (List<String[]>) message.getPayload();
        try {
            
            File file =  csvService.generateCsvFile(data, filename).toFile();

            JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
            MimeMessage mailMessage = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(mailMessage, true);
            helper.setSubject("Bandwidth Maxing Emails CSV Report");
            helper.setFrom(emailConfig.getUsername());
            helper.setTo(emailConfig.getRecipients());
            helper.setText(reportMailBody(),true); // Email body

            // Add attachment
            FileSystemResource fileResource = new FileSystemResource(file);
            helper.addAttachment(file.getName(), fileResource);

            return mailMessage;
        } catch (IOException e) {
            throw new RuntimeException("Error generating CSV file", e);
        }catch (MessagingException e) {
            throw new RuntimeException("Error creating email message", e);
        }
    }

    private MimeMessage dataDumpMail(EmailDto message){
        int records = (int) message.getPayload();
        try {

            JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
            MimeMessage mailMessage = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(mailMessage, true);
            helper.setSubject("Records of Bandwidth Maxing Inserted with Today's Date");
            helper.setFrom(emailConfig.getUsername());
            helper.setTo(emailConfig.getRecipients());
            helper.setText(dataDumpMailBody(records),true); // Email body

            return mailMessage;
        }catch (MessagingException e) {
            throw new RuntimeException("Error creating email message", e);
        }
    }

    private MimeMessage clientMail(EmailDto message){
        int maxTimes = (int) message.getPayload();
        try {

            JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
            MimeMessage mailMessage = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(mailMessage, true);
            helper.setSubject("Bandwidth Maxing Notification");
            helper.setFrom("business.support@safaricom.co.ke");
            helper.setTo(emailConfig.getRecipients());
            helper.setText(clientMailBody(maxTimes),true); // Email body

            return mailMessage;
        }catch (MessagingException e) {
            throw new RuntimeException("Error creating email message", e);
        }
    }

    private String reportMailBody(){
        return "<p>Hi Team,</p>" +
                    "<p>Please find attached CSV report for bandwidth maxing emails sent.</p>"+
                    "<br/>"+
                    "<p>Regards,</p>"+
                    "<p>Process Automation.</p>";
        
    }

    private String dataDumpMailBody(int records){
        return "<p>Hi Team,</p>" +
                    "<p>The number of records inserted with today's date is "+records+".</p>"+
                    "<br/>"+
                    "<p>Regards,</p>"+
                    "<p>Process Automation.</p>";
        
    }

    private String clientMailBody(int maxTimes){
        return "<p>Dear Customer,</p>" +
                    "<p>we note that your package has maxed "+maxTimes+" times in the past week.</p>" +
                    "<p>Please reach out to your account manager or business.support@safaricom.co.ke to get protocol breakdown or assistance on upgrading your service for better experience.</p>"+
                    "<p>Thank you for choosing us.<p>"+
                    "<br/>"+
                    "<p>Regards,</p>"+
                    "<p>Safaricom Business Support.</p>";
        
    }

    private MessageHandlerSpec<?, MailSendingMessageHandler> emailSendingHandler() {
        return Mail.outboundAdapter(emailConfig.getSmtpHost())
                .port(25)
                .credentials(emailConfig.getUsername(), emailConfig.getPassword())
                .protocol("smtp");
    }
}
