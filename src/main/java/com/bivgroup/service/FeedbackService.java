package com.bivgroup.service;

import com.bivgroup.mapper.FeedbackMapper;
import com.bivgroup.model.Feedback;
import com.bivgroup.model.FeedbackDto;
import com.bivgroup.repository.FeedbackRepository;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final JavaMailSender mailSender;
    private final FeedbackMapper feedbackMapper;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public FeedbackService(FeedbackRepository feedbackRepository,
                           JavaMailSender javaMailSender,
                           FeedbackMapper feedbackMapper) {
        this.feedbackRepository = feedbackRepository;
        this.mailSender = javaMailSender;
        this.feedbackMapper = feedbackMapper;
    }

    @Value("${admin.email:admin@company.com}")
    private String adminEmail;

    public String processFeedback(FeedbackDto feedbackDto) {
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
                logger.error("Failed to send email: {}", e.getMessage());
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
                logger.error("Failed to send thank you email: {}", e.getMessage());
            }
        }

        return "SUCCESS: Feedback saved with ID: " + savedFeedback.getId();
    }

    public List<FeedbackDto> getAllFeedbacks() {
        return feedbackRepository.findAll()
                .stream()
                .map(feedbackMapper::toFeedbackDto)
                .toList();
    }

    public FeedbackDto getFeedbackById(Long id) {
        return feedbackRepository.findById(id)
                .map(feedbackMapper::toFeedbackDto)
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
