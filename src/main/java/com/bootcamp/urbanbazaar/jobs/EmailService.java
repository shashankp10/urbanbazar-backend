package com.bootcamp.urbanbazaar.jobs;

import com.bootcamp.urbanbazaar.entity.product.Product;
import com.bootcamp.urbanbazaar.entity.user.Seller;
import com.bootcamp.urbanbazaar.exception.customException.ResourceNotFoundException;
import com.bootcamp.urbanbazaar.repository.user.TokenRepo;
import com.bootcamp.urbanbazaar.repository.user.UserRepo;
import com.bootcamp.urbanbazaar.security.JwtService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JwtService jwtService;
    private final JavaMailSender mailSender;
    private final TokenRepo tokenRepo;
    private final UserRepo userRepo;

    @Async
    public void sendAccountActivationEmail(String email, String activationToken) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(email);
            helper.setSubject("Action Required: Activate Your Account Now");
            String emailContent = "<p>Use the token below to activate your account:</p>"
                    + "<p><strong><a href=\"http://localhost:8080/api/auth/customer/activate?token=" + activationToken + "\">"
                    + "http://localhost:8080/api/auth/customer/activate?token=" + activationToken + "</a></strong></p>"
                    + "<p>Use this URL to activate the user where required.</p>";
            helper.setText(emailContent, true);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Async
    public void sendAccountActivationConfirmationEmail(String email) {
        try {
            String userFirstName = userRepo.findFirstNameByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("FirstName not found for this email!"));
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(email);
            helper.setSubject(String.format("Hey %s! Welcome to UrbanBazaar", userFirstName));

            String emailContent = "<h2>🎉 Welcome to UrbanBazaar, " + userFirstName + "!</h2>"
                    + "<p>Your account has been <b>successfully activated</b>. You're now ready to explore amazing deals and offers!</p>"
                    + "<p>Get started by logging into your account.</p>";
            helper.setText(emailContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Async
    public void sendForgotPasswordEmail(String email, String resetToken) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(email);
            helper.setSubject("Forgot Password: Reset Your Password");
            String emailContent = "<p>Use the token below to reset your password:</p>"
                    + "<p><strong><a href=\"http://localhost:8080/api/auth/customer/reset-password?token=" + resetToken + "\">"
                    + "http://localhost:8080/api/auth/customer/reset-password?token=" + resetToken + "</a></strong></p>"
                    + "<p>This token will expire in 15 minutes.</p>";


            helper.setText(emailContent, true);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Async
    public void sendPasswordResetConfirmationEmail(String email) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(email);
            helper.setSubject("Your Password Has Been Successfully Reset");

            String emailContent = "<h2>✅ Password Reset Successful</h2>"
                    + "<p>Your password has been successfully updated. You can now log in using your new password.</p>"
                    + "<p>If you did not request this change, please contact our support team immediately.</p>";

            helper.setText(emailContent, true);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Async
    public void sendAccountRegisteredConfirmationMailToSeller(Seller seller) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(seller.getEmail());
            helper.setSubject(String.format("Hey %s! Welcome to UrbanBazaar", seller.getFirstName()));

            String emailContent = "<h2>🎉 Welcome to UrbanBazaar, " + seller.getFirstName() + "!</h2>"
                    + "<p>Your account has been <b>successfully registered</b>."
                    + "<p>You will receive confirmation email from our team once your account is activated!</p>";
            helper.setText(emailContent, true);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Async
    public void sendAccountBlockedEmail(String email) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(email);
            helper.setSubject("Account Locked: Your account has been locked");

            String emailContent = "<h2>You have exceed the maximum number of attempts!</h2>"
                    + "<p>Write an email to our team at admin@urbanbazaar.com to reactivate your account!</p>";
            helper.setText(emailContent, true);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Async
    public void sendAccountDeActivationEmail(String email) {
        try {
            String userFirstName = userRepo.findFirstNameByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("FirstName not found for this email!"));
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(email);
            helper.setSubject(String.format("Hey %s! Welcome to UrbanBazaar", userFirstName));

            String emailContent = "<h2>Hi,, " + userFirstName + "!</h2>"
                    + "<p>Your account has been <b>deactivated</b></p>"
                    + "<p>Contact your team to re-active your account</p>";
            helper.setText(emailContent, true);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Async
    public void sendProductActivationRequestToAdmin(Product product, Seller seller) {
        try {
            String adminEmail = "shashank.pandey@tothenew.com";
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(adminEmail);
            helper.setSubject("New Product Activation Request");

            String emailContent = "<p><strong>New Product Submitted for Activation</strong></p>"
                    + "<p><strong>Product Name:</strong> " + product.getName() + "</p>"
                    + "<p><strong>Brand:</strong> " + product.getBrand() + "</p>"
                    + "<p><strong>Category:</strong> " + product.getCategory().getName() + "</p>"
                    + "<p><strong>Description:</strong> " + product.getDescription() + "</p>"
                    + "<p><strong>Seller Email:</strong> " + seller.getEmail() + "</p>"
                    + "<p><strong>Is Cancellable:</strong> " + product.isCancellable() + "</p>"
                    + "<p><strong>Is Returnable:</strong> " + product.isReturnable() + "</p>"
                    + "<br>"
                    + "<p>To activate the product, please <a href=\"http://localhost:8080/api/admin/product/activate/" + product.getId() + "\">click here</a>.</p>";

            helper.setText(emailContent, true);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send product activation email: " + e.getMessage());
        }
    }

    @Async
    public void sendProductActivationStatusToSeller(Product product, Seller seller, boolean isActivated) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(seller.getEmail());
            helper.setSubject(isActivated ? "Your Product Has Been Activated" : "Your Product Has Been Deactivated");

            String emailContent = "<p><strong>Your product has been " + (isActivated ? "activated" : "deactivated") + ".</strong></p>"
                    + "<p><strong>Product Name:</strong> " + product.getName() + "</p>"
                    + "<p><strong>Brand:</strong> " + product.getBrand() + "</p>"
                    + "<p><strong>Category:</strong> " + product.getCategory().getName() + "</p>"
                    + "<p><strong>Description:</strong> " + product.getDescription() + "</p>"
                    + (isActivated ?
                    ("<p><strong>Is Cancellable:</strong> " + product.isCancellable() + "</p>"
                            + "<p><strong>Is Returnable:</strong> " + product.isReturnable() + "</p>") : "");

            helper.setText(emailContent, true);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send " + (isActivated ? "activation" : "deactivation") +
                    " email to seller: " + e.getMessage());
        }
    }

}
