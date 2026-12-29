/**
 * Google Apps Script (GRATIS) — Otomatis Kirim Email "Welcome" Bahasa Inggris via Gmail
 * Cara pakai:
 * 1. Buka https://script.google.com menggunakan Gmail pengembang (rakitwebstudio566@gmail.com)
 * 2. Klik "New project", tempel kode ini.
 * 3. Klik "Deploy" -> "New deployment" -> Type: "Web app"
 *    - Execute as: Me
 *    - Who has access: Anyone
 * 4. Salin Web App URL (https://script.google.com/macros/s/..../exec)
 * 5. Kirim POST JSON: {"email":"user@gmail.com","name":"Budi"}
 *
 * Aman: password Gmail / App Password TIDAK PERNAH disimpan di dalam APK!
 */
function doPost(e) {
  try {
    var data = JSON.parse(e.postData.contents || '{}');
    var email = String(data.email || '').trim();
    var name = String(data.name || 'Learner').trim();
    if (!email || email.indexOf('@') === -1) {
      return ContentService.createTextOutput(JSON.stringify({ ok: false, error: 'Invalid email' }))
        .setMimeType(ContentService.MimeType.JSON);
    }

    var subject = 'Welcome to Welcome Japanese! 🌸';
    var htmlBody =
      '<div style="font-family:Arial,sans-serif;max-width:520px;margin:auto;padding:24px;border:1px solid #e2e8f0;border-radius:16px;">' +
      '<h2 style="color:#0f172a;margin:0 0 8px;">Welcome, ' + name + '!</h2>' +
      '<p style="color:#334155;line-height:1.6;">Thank you for joining <strong>Welcome Japanese</strong>. Your account is now connected and ready to sync your progress across JLPT N5–N1, JFT-Basic, and SSW exams.</p>' +
      '<p style="color:#334155;line-height:1.6;">Keep practicing a little every day — your streak, vocabulary, and mock exam history are safely backed up to the cloud.</p>' +
      '<p style="color:#64748b;font-size:12px;margin-top:20px;">Best regards,<br/><strong>Welcome Japanese Team • RakitWeb Studio</strong></p>' +
      '</div>';

    GmailApp.sendEmail(email, subject, 'Welcome to Welcome Japanese, ' + name + '! Your account is ready to sync your learning progress.', {
      htmlBody: htmlBody,
      name: 'Welcome Japanese'
    });

    return ContentService.createTextOutput(JSON.stringify({ ok: true }))
      .setMimeType(ContentService.MimeType.JSON);
  } catch (err) {
    return ContentService.createTextOutput(JSON.stringify({ ok: false, error: String(err) }))
      .setMimeType(ContentService.MimeType.JSON);
  }
}
