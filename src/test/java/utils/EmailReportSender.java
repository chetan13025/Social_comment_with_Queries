//package utils;
//
//import jakarta.mail.*;
//import jakarta.mail.internet.*;
//import jakarta.activation.*;
//
//import java.io.File;
//import java.util.Properties;
//
//public class EmailReportSender {
//
//    // Outlook SMTP configuration
//    private static final String SMTP_HOST = "smtp.office365.com";
//    private static final int SMTP_PORT = 587;
//
//    // Sender details
//    private static final String FROM_EMAIL = "chetan.patil@dharbor.com";
//    private static final String FROM_PASSWORD = "Athanidhi@2025"; // ⚠️ use app password if MFA enabled
//    
//    public static void sendReport(String toEmail, String versionText) {
//        // find latest complete html report (ReportUtils default waits & has min size)
//        String reportPath = ReportUtils.getLatestReportFile("target", ".html");
//        if (reportPath == null) {
//            System.err.println("⚠️ No HTML report found under target/. Email not sent.");
//            return;
//        }
//
//        sendReportWithPath(toEmail, reportPath, versionText);
//    }
//
//    /**
//     * Send a specific file path as attachment.
//     */
//    public static void sendReportWithPath(String toEmail, String reportPath, String versionText) {
//        if (reportPath == null || !(new File(reportPath).exists())) {
//            System.err.println("⚠️ Report file missing: " + reportPath);
//            return;
//        }
//        if (FROM_PASSWORD == null || FROM_PASSWORD.isEmpty()) {
//            System.err.println("⚠️ SMTP password not provided. Set OUTLOOK_PASS env var or update code.");
//            return;
//        }
//
//        Properties props = new Properties();
//        props.put("mail.smtp.auth", "true");
//        props.put("mail.smtp.starttls.enable", "true");
//        props.put("mail.smtp.host", SMTP_HOST);
//        props.put("mail.smtp.port", String.valueOf(SMTP_PORT));
//        props.put("mail.smtp.ssl.trust", SMTP_HOST);
//
//        Session session = Session.getInstance(props, new Authenticator() {
//            @Override
//            protected PasswordAuthentication getPasswordAuthentication() {
//                return new PasswordAuthentication(FROM_EMAIL, FROM_PASSWORD);
//            }
//        });
//
//        try {
//            Message message = new MimeMessage(session);
//            message.setFrom(new InternetAddress(FROM_EMAIL));
//            // support comma-separated recipients
//            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
//            // optional CC
//            message.setRecipients(Message.RecipientType.CC, InternetAddress.parse("prashanth.kumar@dharbor.com"));
//
//            String subject = "Automation Report for Messaging-Persistence with";
//            if (versionText != null && !versionText.isBlank()) subject += " - Version " + versionText;
//            message.setSubject(subject);
//
//            MimeBodyPart textPart = new MimeBodyPart();
//            StringBuilder body = new StringBuilder();
//            body.append("Hi Team,\n\nPlease find attached the latest automation report.\n");
//            if (versionText != null && !versionText.isBlank()) {
//                body.append("Persistence Version: ").append(versionText).append("\n");
//            }
//            body.append("\nRegards,\nAutomation Bot");
//            textPart.setText(body.toString());
//
//            MimeBodyPart attachmentPart = new MimeBodyPart();
//            DataSource source = new FileDataSource(reportPath);
//            attachmentPart.setDataHandler(new DataHandler(source));
//            attachmentPart.setFileName(new File(reportPath).getName());
//
//            Multipart multipart = new MimeMultipart();
//            multipart.addBodyPart(textPart);
//            multipart.addBodyPart(attachmentPart);
//            message.setContent(multipart);
//
//            Transport.send(message);
//            System.out.println("📧 Email sent with attachment: " + reportPath);
//
//        } catch (MessagingException e) {
//            e.printStackTrace();
//            System.err.println("❌ Failed to send email: " + e.getMessage());
//        }
//    }
//}
