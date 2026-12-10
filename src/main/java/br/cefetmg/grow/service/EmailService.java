
package br.cefetmg.grow.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remetente;

    public void enviarHtml(String para, String assunto, String html) {
        try {
            MimeMessage mensagem = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(mensagem, true, "UTF-8");

            helper.setFrom(remetente, "BioGrow");
            helper.setTo(para);
            helper.setSubject(assunto);
            helper.setText(html, true);

            mailSender.send(mensagem);

            System.out.println("✅ Email enviado para: " + para);

        } catch (MessagingException | UnsupportedEncodingException e) {
            System.err.println(
                    "❌ Erro ao preparar email para " + para + ": " + e.getMessage()
            );

        } catch (MailException e) {
            System.err.println(
                    "⚠️ Não foi possível enviar email para " + para
                    + ". O cadastro continuará normalmente. Motivo: "
                    + e.getMessage()
            );
        }
    }

    public void enviarAlertaPlanta(
            String para,
            String nomeUsuario,
            String apelido,
            int saude
    ) {
        String assunto = "🌱 " + apelido + " precisa de cuidados!";

        String html = montarTemplate(
                "Sua planta precisa de água!",
                "Oi " + nomeUsuario + "!",
                "A planta <strong>" + apelido + "</strong> está com a saúde em "
                        + "<strong>" + saude + "%</strong>. "
                        + "Se você não cuidar dela logo, ela pode murchar. 💧",
                "Cuidar agora",
                "https://biogrow.app/minhas-plantas"
        );

        enviarHtml(para, assunto, html);
    }

    public void enviarReengajamento(
            String para,
            String nomeUsuario,
            int diasSemEntrar
    ) {
        String assunto = "🌱 Sentimos sua falta no Grow!";

        String html = montarTemplate(
                "Volte a cultivar seu conhecimento",
                "Oi " + nomeUsuario + "!",
                "Faz <strong>" + diasSemEntrar + " dias</strong> que você não entra "
                        + "no BioGrow. Suas plantas sentem sua falta! "
                        + "Que tal dar uma olhada? 🌿",
                "Abrir BioGrow",
                "https://biogrow.app/home"
        );

        enviarHtml(para, assunto, html);
    }

    public void enviarBoasVindas(String para, String nomeUsuario) {
        String assunto = "🌱 Bem-vindo ao Grow!";

        String html = montarTemplate(
                "Sua jornada começa agora!",
                "Olá, " + nomeUsuario + "!",
                "Estamos muito felizes em ter você com a gente. "
                        + "Adote sua primeira planta, entre em turmas e comece "
                        + "a ganhar XP. Boa sorte! 🍀",
                "Começar agora",
                "https://biogrow.app/home"
        );

        enviarHtml(para, assunto, html);
    }

    private String montarTemplate(
            String titulo,
            String saudacao,
            String corpo,
            String ctaTexto,
            String ctaUrl
    ) {
        return "<!DOCTYPE html>"
                + "<html>"
                + "<head>"
                + "<meta charset='UTF-8'>"
                + "<style>"
                + "body{font-family:Arial,sans-serif;background:#f4f8f5;"
                + "padding:20px;color:#183d2e;}"
                + ".container{max-width:600px;margin:auto;background:#fff;"
                + "padding:30px;border-radius:12px;}"
                + "h1{color:#2D6A4F;}"
                + ".botao{display:inline-block;background:#2D6A4F;color:#fff;"
                + "padding:12px 24px;text-decoration:none;border-radius:8px;"
                + "margin-top:20px;}"
                + ".rodape{font-size:12px;color:#777;margin-top:30px;}"
                + "</style>"
                + "</head>"
                + "<body>"
                + "<div class='container'>"
                + "<h1>" + titulo + "</h1>"
                + "<p>" + saudacao + "</p>"
                + "<p>" + corpo + "</p>"
                + "<a class='botao' href='" + ctaUrl + "'>"
                + ctaTexto
                + "</a>"
                + "<p class='rodape'>BioGrow - Cultivando conhecimento 🌱</p>"
                + "</div>"
                + "</body>"
                + "</html>";
    }
    public void testarEmail(String para) {
    enviarHtml(
        para,
        "Teste de envio - BioGrow",
        "<h1>Teste de email</h1><p>Se recebeu esta mensagem, o Gmail SMTP está funcionando!</p>"
    );
}
}
