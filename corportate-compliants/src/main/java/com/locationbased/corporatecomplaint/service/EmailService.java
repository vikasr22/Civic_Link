package com.locationbased.corporatecomplaint.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EmailService {
	private JavaMailSender mailSender;
	
	public EmailService(JavaMailSender mailSender) {
		super();
		this.mailSender = mailSender;
	}

	// mail for under investigation
	public void sendComplaintConfirmation(String toEmail, String fullName) {
		log.info("toEmail: " + toEmail + "fullName: " + fullName);

		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(toEmail);
		message.setSubject("Complaint Status Update: Under Investigation");
		message.setText("Dear " + fullName + ",\n\n" +
				"Thank you for bringing your concern to our attention.\n\n" +
				"We are writing to inform you that your submitted complaint "
				+ "has been reviewed and is now under investigation. " +
				"Our team is diligently working to address the matter, and "
				+ "you will be updated as soon as there is progress or "
				+ "further actions required on your part.\n\n" +
				"If you have any additional information or questions, "
				+ "please do not hesitate to contact us.\n\n" +
				"We appreciate your cooperation and understanding.\n\n" +
				"Best regards,\n" +
				"Crime Report Team");
		mailSender.send(message);
	}
	
	// mail for rejected complaint
	public void sendComplaintRejection(String toEmail, String fullName) {
	    log.info("toEmail: " + toEmail + " fullName: " + fullName);

	    SimpleMailMessage message = new SimpleMailMessage();
	    message.setTo(toEmail);
	    message.setSubject("Complaint Status Update: Rejected");
	    message.setText("Dear " + fullName + ",\n\n" +
	            "Thank you for taking the time to report your concern.\n\n" +
	            "After careful review of your submitted complaint, we regret to inform you "
	            + "that it does not meet the criteria required for further investigation at this time. "
	            + "Therefore, the complaint has been marked as rejected.\n\n" +
	            "This decision may be due to insufficient information, lack of jurisdiction, "
	            + "or the matter being outside the scope of our authority.\n\n" +
	            "If you believe this decision was made in error or if you have additional "
	            + "information to provide, you are welcome to submit a new complaint "
	            + "with the relevant details.\n\n" +
	            "Thank you for your understanding and cooperation.\n\n" +
	            "Best regards,\n" +
	            "Crime Report Team");

	    mailSender.send(message);
	}

	// mail for closed complaint
	public void sendComplaintClosed(String toEmail, String fullName) {
		log.info("toEmail: " + toEmail + "fullName: " + fullName);

		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(toEmail);
		message.setSubject("Complaint Status Update: Case Closed");
		message.setText("Dear " + fullName + ",\n\n" +
				"We are writing to inform you that the investigation into "
				+ "your submitted complaint has been completed. " +
				"After a thorough review and necessary actions, "
				+ "the case is now closed.\n\n" +
				"We appreciate your patience and cooperation "
				+ "throughout the process. " +
				"If you have any additional questions or require further "
				+ "assistance, please do not hesitate to reach out to us.\n\n" +
				"Thank you for bringing this matter to our attention and "
				+ "contributing to a safer community.\n\n" +
				"Best regards,\n" +
				"Crime Report Team");
		mailSender.send(message);
	}
}
