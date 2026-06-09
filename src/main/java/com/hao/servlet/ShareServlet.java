package com.hao.servlet;

import com.hao.dao.ShareDAO;
import com.hao.dao.VideoDAO;
import com.hao.dao.impl.ShareDAOImpl;
import com.hao.dao.impl.VideoDAOImpl;
import com.hao.entity.Share;
import com.hao.entity.User;
import com.hao.entity.Video;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.mail.Authenticator;
import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.SendFailedException;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.SneakyThrows;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

@WebServlet("/share/send")
public class ShareServlet extends HttpServlet {
    private ShareDAO shareDAO = new ShareDAOImpl();
    private VideoDAO videoDAO = new VideoDAOImpl();
    private static final String MAIL_USERNAME = "tranhuuhaovtap5@gmail.com";
    private static final String MAIL_PASSWORD = "hixe eppe zyzb ayrr";

    public void setShareDAO(ShareDAO shareDAO) {
        this.shareDAO = shareDAO;
    }

    public void setVideoDAO(VideoDAO videoDAO) {
        this.videoDAO = videoDAO;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = (User) req.getSession().getAttribute("user");
        String videoId = trim(req.getParameter("videoId"));
        String emails = trim(req.getParameter("emails"));
        String returnUrl = trim(req.getParameter("returnUrl"));

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=" + url("Vui lòng đăng nhập để chia sẻ video"));
            return;
        }

        if (emails.isBlank()) {
            redirectBack(req, resp, returnUrl, "Vui lòng nhập ít nhất một email để chia sẻ.", true);
            return;
        }

        Video video = videoDAO.findById(videoId);
        if (video == null) {
            redirectBack(req, resp, returnUrl, "Không tìm thấy video cần chia sẻ.", true);
            return;
        }

        try {
            sendShareMail(req, user, video, emails);
        } catch (AddressException ex) {
            redirectBack(req, resp, returnUrl, "Email không hợp lệ: " + ex.getRef(), true);
            return;
        } catch (SendFailedException ex) {
            String invalidEmails = extractInvalidEmails(ex.getInvalidAddresses());
            String message = invalidEmails.isBlank()
                    ? "Một số email không tồn tại hoặc từ chối nhận thư."
                    : "Không gửi được tới email: " + invalidEmails;
            redirectBack(req, resp, returnUrl, message, true);
            return;
        } catch (MessagingException ex) {
            redirectBack(req, resp, returnUrl, "Gửi email thất bại: " + ex.getMessage(), true);
            return;
        }

        Share share = new Share();
        share.setUser(user);
        share.setVideo(video);
        share.setEmails(emails);
        shareDAO.create(share);

        redirectBack(req, resp, returnUrl, "Đã lưu thông tin chia sẻ video.", false);
    }

    private void redirectBack(HttpServletRequest req, HttpServletResponse resp, String returnUrl, String message, boolean error) throws IOException {
        String base = (returnUrl == null || returnUrl.isBlank()) ? "/index" : returnUrl;
        String separator = base.contains("?") ? "&" : "?";
        String encodedMessage = url(message);
        String target = req.getContextPath() + base + separator + (error ? "error=" : "message=") + encodedMessage;
        resp.sendRedirect(target);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String url(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @SneakyThrows
    protected void sendShareMail(HttpServletRequest req, User user, Video video, String emails) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(MAIL_USERNAME, MAIL_PASSWORD);
            }
        });

        InternetAddress[] recipients = parseAndValidateRecipients(emails);

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(MAIL_USERNAME, "FPT Polytechnic"));
        message.setRecipients(Message.RecipientType.TO, recipients);
        message.setSubject(user.getFullname() + " đã chia sẻ video cho bạn", "UTF-8");

        String videoLink = buildVideoLink(req, video.getId());
        String body = "<h3>Video được chia sẻ</h3>"
                + "<p><b>Người gửi:</b> " + escapeHtml(user.getFullname()) + " (" + escapeHtml(user.getEmail()) + ")</p>"
                + "<p><b>Video:</b> " + escapeHtml(video.getTitle()) + "</p>"
                + "<p><b>Link:</b> <a href='" + videoLink + "'>" + videoLink + "</a></p>"
                + "<p>Hãy mở link để xem video.</p>";

        message.setContent(body, "text/html; charset=UTF-8");
        Transport.send(message);
    }

    private InternetAddress[] parseAndValidateRecipients(String emails) throws AddressException {
        InternetAddress[] recipients = InternetAddress.parse(emails.replace(";", ","), false);
        for (InternetAddress recipient : recipients) {
            recipient.validate();
        }
        return recipients;
    }

    private String extractInvalidEmails(Address[] invalidAddresses) {
        if (invalidAddresses == null || invalidAddresses.length == 0) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        for (Address address : invalidAddresses) {
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(address.toString());
        }
        return builder.toString();
    }

    private String buildVideoLink(HttpServletRequest req, String videoId) {
        return "https://www.youtube.com/watch?v=" + videoId;
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}