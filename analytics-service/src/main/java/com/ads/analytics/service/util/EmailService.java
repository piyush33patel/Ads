package com.ads.analytics.service.util;

import com.ads.analytics.service.ReportExecutionResult.RecipientResult;
import com.ads.analytics.service.miscellaneous.ProjectSecretService;
import jakarta.activation.DataHandler;
import jakarta.mail.Message.RecipientType;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.Body;
import software.amazon.awssdk.services.ses.model.Content;
import software.amazon.awssdk.services.ses.model.Destination;
import software.amazon.awssdk.services.ses.model.Message;
import software.amazon.awssdk.services.ses.model.RawMessage;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;
import software.amazon.awssdk.services.ses.model.SendRawEmailRequest;
import software.amazon.awssdk.services.ses.model.SesException;

@Service
@Slf4j
public class EmailService {

  private final ProjectSecretService secretService;
  private final SesClient sesClient;

  public EmailService(ProjectSecretService secretService, SesClient sesClient) {
    this.secretService = secretService;
    this.sesClient = sesClient;
  }

  public void sendEmail(String subject, String bodyText, String[] recipients) {
    try {
      SendEmailRequest request = SendEmailRequest.builder()
          .destination(Destination.builder()
              .toAddresses(recipients)
              .build())
          .message(Message.builder()
              .subject(Content.builder().data(subject).build())
              .body(Body.builder()
                  .text(Content.builder().data(bodyText).build())
                  .build())
              .build())
          .source(secretService.getSenderEmail())
          .build();

      sesClient.sendEmail(request);
      log.info("Email sent successfully to={}", (Object) recipients);

    } catch (SesException e) {
      log.error("Failed to send email={} ", e.awsErrorDetails().errorMessage());
    }
  }

  /**
   * Sends an email with an HTML body and a single file attachment to each recipient
   * <em>individually</em>, returning the per-recipient delivery outcome. SES only supports
   * attachments through the raw (MIME) email API, so the message is assembled with jakarta.mail and
   * dispatched via {@code sendRawEmail}.
   *
   * <p>Recipients are sent to one at a time on purpose: SES rejects the <em>entire</em>
   * {@code sendRawEmail} call if a single destination identity fails its check (e.g. an unverified
   * address while the account is in the SES sandbox). Sending per recipient isolates that failure
   * so a bad address does not block delivery to everyone else, and so the caller learns exactly who
   * did and did not receive the report.
   *
   * @param subject        email subject
   * @param htmlBody       HTML body
   * @param recipients     recipient addresses
   * @param attachment     raw attachment bytes
   * @param attachmentName file name shown to the recipient (e.g. {@code report.csv})
   * @param contentType    MIME type of the attachment (e.g. {@code text/csv})
   * @return one {@link RecipientResult} per recipient describing whether it was delivered
   */
  public List<RecipientResult> sendEmailWithAttachment(String subject, String htmlBody,
      String[] recipients, byte[] attachment, String attachmentName, String contentType) {
    List<RecipientResult> results = new ArrayList<>();
    if (recipients == null || recipients.length == 0) {
      return results;
    }

    String sender = secretService.getSenderEmail();
    for (String recipient : recipients) {
      try {
        byte[] rawMime = buildRawMessage(sender, recipient, subject, htmlBody, attachment,
            attachmentName, contentType);

        SendRawEmailRequest request = SendRawEmailRequest.builder()
            .destinations(recipient)
            .rawMessage(RawMessage.builder().data(SdkBytes.fromByteArray(rawMime)).build())
            .build();

        sesClient.sendRawEmail(request);
        log.info("Email with attachment={} sent successfully to={}", attachmentName, recipient);
        results.add(new RecipientResult(recipient, true, null));

      } catch (SesException e) {
        String reason = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage()
            : e.getMessage();
        log.error("Failed to send email with attachment={} to={} reason={}", attachmentName,
            recipient, reason);
        results.add(new RecipientResult(recipient, false, reason));
      } catch (Exception e) {
        log.error("Failed to build/send email with attachment={} to={}", attachmentName, recipient,
            e);
        results.add(new RecipientResult(recipient, false, e.getMessage()));
      }
    }
    return results;
  }

  /**
   * Sends an HTML email (no attachment) to each recipient individually, returning the per-recipient
   * delivery outcome. Used for notifications such as "your report is too large to email", where we
   * still want the same per-recipient isolation as {@link #sendEmailWithAttachment}.
   */
  public List<RecipientResult> sendHtmlEmail(String subject, String htmlBody, String[] recipients) {
    List<RecipientResult> results = new ArrayList<>();
    if (recipients == null || recipients.length == 0) {
      return results;
    }

    String sender = secretService.getSenderEmail();
    for (String recipient : recipients) {
      try {
        byte[] rawMime = buildRawMessage(sender, recipient, subject, htmlBody, null, null, null);

        SendRawEmailRequest request = SendRawEmailRequest.builder()
            .destinations(recipient)
            .rawMessage(RawMessage.builder().data(SdkBytes.fromByteArray(rawMime)).build())
            .build();

        sesClient.sendRawEmail(request);
        log.info("Notification email sent successfully to={}", recipient);
        results.add(new RecipientResult(recipient, true, null));

      } catch (SesException e) {
        String reason = e.awsErrorDetails() != null ? e.awsErrorDetails().errorMessage()
            : e.getMessage();
        log.error("Failed to send notification email to={} reason={}", recipient, reason);
        results.add(new RecipientResult(recipient, false, reason));
      } catch (Exception e) {
        log.error("Failed to build/send notification email to={}", recipient, e);
        results.add(new RecipientResult(recipient, false, e.getMessage()));
      }
    }
    return results;
  }

  private byte[] buildRawMessage(String sender, String recipient, String subject, String htmlBody,
      byte[] attachment, String attachmentName, String contentType) throws Exception {
    Session session = Session.getDefaultInstance(new Properties());
    MimeMessage message = new MimeMessage(session);
    message.setSubject(subject, "UTF-8");
    message.setFrom(new InternetAddress(sender));
    message.addRecipients(RecipientType.TO, InternetAddress.parse(recipient));

    MimeBodyPart textPart = new MimeBodyPart();
    textPart.setContent(htmlBody, "text/html; charset=UTF-8");

    MimeMultipart multipart = new MimeMultipart("mixed");
    multipart.addBodyPart(textPart);

    if (attachment != null) {
      MimeBodyPart attachmentPart = new MimeBodyPart();
      ByteArrayDataSource dataSource = new ByteArrayDataSource(attachment, contentType);
      attachmentPart.setDataHandler(new DataHandler(dataSource));
      attachmentPart.setFileName(attachmentName);
      multipart.addBodyPart(attachmentPart);
    }

    message.setContent(multipart);

    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    message.writeTo(outputStream);
    return outputStream.toByteArray();
  }
}
