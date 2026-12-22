package pl.hellopolandticket.service;

import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.internet.MimeUtility;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.*;

public class TicketAttachmentsTest {
  @Rule public TemporaryFolder folder = new TemporaryFolder();

  private MimeMultipart compose(Map<String, String> files) throws Exception {
    var content = new MimeMultipart("related");
    var qr = new MimeBodyPart();
    qr.setContent(new byte[]{1, 2, 3}, "image/png");
    qr.setContentID("<image1>");
    qr.setDisposition(Part.INLINE);
    content.addBodyPart(qr);
    new EmailSenderService().addOptionalPdfs(content, files);
    return content;
  }

  private MimeMultipart serialize(MimeMultipart content) throws Exception {
    var session = Session.getInstance(new Properties());
    var message = new MimeMessage(session);
    message.setContent(content);
    var out = new ByteArrayOutputStream();
    message.writeTo(out);
    var copy = new MimeMessage(session, new ByteArrayInputStream(out.toByteArray()));
    var parts = (MimeMultipart) copy.getContent();
    assertArrayEquals(new byte[]{1, 2, 3}, parts.getBodyPart(0).getInputStream().readAllBytes());
    assertEquals("<image1>", parts.getBodyPart(0).getHeader("Content-ID")[0]);
    return parts;
  }

  @Test public void missingFileDoesNotPreventSerializingQrAndOtherPdf() throws Exception {
    var good = folder.newFile("stored.pdf").toPath();
    byte[] data = "%PDF-1.4 test".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
    Files.write(good, data);
    var files = new LinkedHashMap<String, String>();
    files.put(good.resolveSibling("missing.pdf").toString(), "Missing");
    files.put(good.toString(), "Załącznik");
    var message = compose(files);
    Files.delete(good); // simulate removal after composing, before writing to SMTP
    var parts = serialize(message);
    assertEquals(2, parts.getCount());
    assertEquals("Załącznik.pdf", MimeUtility.decodeText(parts.getBodyPart(1).getFileName()));
    assertArrayEquals(data, parts.getBodyPart(1).getInputStream().readAllBytes());
  }

  @Test public void noReadableAttachmentsStillLeavesQr() throws Exception {
    var files = new LinkedHashMap<String, String>();
    files.put(null, null);
    files.put("bad\u0000path", "invalid.pdf");
    files.put(folder.newFolder().toString(), "directory.pdf");
    files.put(folder.newFile().toString(), "empty.pdf");
    assertEquals(1, serialize(compose(files)).getCount());
    assertEquals(1, serialize(compose(null)).getCount());
  }

  @Test public void originalNameMayBeMissing() throws Exception {
    var file = folder.newFile("stored.pdf").toPath();
    Files.writeString(file, "%PDF-1.4");
    var parts = serialize(compose(java.util.Collections.singletonMap(file.toString(), null)));
    assertEquals("stored.pdf", parts.getBodyPart(1).getFileName());
  }
}
