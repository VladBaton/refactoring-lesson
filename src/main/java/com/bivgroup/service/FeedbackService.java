package com.bivgroup.service;

import com.bivgroup.mapper.FeedbackMapper;
import com.bivgroup.model.Feedback;
import com.bivgroup.model.FeedbackDto;
import com.bivgroup.repository.FeedbackRepository;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private FeedbackMapper feedbackMapper;

//    @Value("${admin.email:admin@company.com}")
    private String adminEmail = "admin@company.com";

    public String processFeedback(FeedbackDto feedbackDto) {

        if (feedbackDto.getUserEmail() == null || feedbackDto.getUserEmail().isEmpty()) {
            return "ERROR: Email is required";
        }

        if (!feedbackDto.getUserEmail().contains("@")) {
            return "ERROR: Invalid email format";
        }

        if (feedbackDto.getMessage() == null || feedbackDto.getMessage().trim().isEmpty()) {
            return "ERROR: Message is required";
        }

        if (feedbackDto.getMessage().length() > 1000) {
            return "ERROR: Message too long";
        }

        Feedback feedback = feedbackMapper.createNewFeedbackFromDto(feedbackDto);
        Feedback savedFeedback = feedbackRepository.save(feedback);

        // Отправка email
        if (savedFeedback.getUrgent() || savedFeedback.getRating() != null && savedFeedback.getRating() < 3) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true);
                helper.setTo(adminEmail);
                helper.setSubject("URGENT Feedback from: " + savedFeedback.getUserEmail());

                String emailContent = "<h1>New Feedback</h1>" +
                        "<p><strong>From:</strong> " + savedFeedback.getUserEmail() + "</p>" +
                        "<p><strong>Message:</strong> " + savedFeedback.getMessage() + "</p>" +
                        "<p><strong>Rating:</strong> " + (savedFeedback.getRating() != null ? savedFeedback.getRating() : "N/A") + "</p>" +
                        "<p><strong>Urgent:</strong> " + savedFeedback.getUrgent() + "</p>";

                helper.setText(emailContent, true);
                mailSender.send(message);
            } catch (Exception e) {
                System.out.println("Failed to send email: " + e.getMessage());
            }
        }

        // Дополнительная бизнес-логика
        if (savedFeedback.getRating() != null && savedFeedback.getRating() == 5) {
            // Отправка благодарственного письма
            try {
                MimeMessage thankYouMessage = mailSender.createMimeMessage();
                MimeMessageHelper thankYouHelper = new MimeMessageHelper(thankYouMessage, true);
                thankYouHelper.setTo(savedFeedback.getUserEmail());
                thankYouHelper.setSubject("Thank you for your feedback!");
                thankYouHelper.setText("We appreciate your 5-star rating!", true);
                mailSender.send(thankYouMessage);
            } catch (Exception e) {
                System.out.println("Failed to send thank you email: " + e.getMessage());
            }
        }

        return "SUCCESS: Feedback saved with ID: " + savedFeedback.getId();
    }

    public List<FeedbackDto> getAllFeedbacks() {
        return feedbackRepository.findAll()
                .stream()
                .map(feedback -> feedbackMapper.toFeedbackDto(feedback))
                .toList();
    }

    public FeedbackDto getFeedbackById(Long id) {
        return feedbackRepository.findById(id)
                .map(feedback -> feedbackMapper.toFeedbackDto(feedback))
                .orElse(null);
    }

    public String updateFeedbackStatus(Long id, String status) {
        Optional<Feedback> feedbackOpt = feedbackRepository.findById(id);
        if (feedbackOpt.isPresent()) {
            Feedback feedback = feedbackOpt.get();
            feedback.setStatus(status);
            feedbackRepository.save(feedback);
            return "Status updated to: " + status;
        }
        return "Feedback not found";
    }
}
