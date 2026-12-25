package com.ads.analytics.service.util;


public final class ReportEmailTemplate {

  private static final String DASHBOARD_URL = "https://dashboard.example.com/";

  private ReportEmailTemplate() {
  }

  public static String subject(String reportName) {
    return reportName;
  }

  public static String tooHeavySubject(String reportName) {
    return reportName + " | Report too large to email";
  }

  public static String html(String reportName, String dateFrom, String dateTo, String fileName) {
    String period = escape(dateFrom) + " to " + escape(dateTo);
    String file = escape(fileName);
    String preheader = "Your scheduled report for " + period + " is attached as a CSV file. "
        + "Download it to view the report data.";
    String paragraph = "Please find attached your report for the period " + period
        + " (<strong style=\"color:#ffffff;\">" + file + "</strong>).";
    return shell(preheader, paragraph);
  }

  /**
   * Notification body used when a scheduled report was generated but is too large to deliver by
   * email (too many rows or an oversized attachment). {@code reason} is a short human-readable
   * phrase, e.g. "it has too many rows to attach to an email".
   */
  public static String tooHeavyHtml(String reportName, String dateFrom, String dateTo,
      String reason) {
    String period = escape(dateFrom) + " to " + escape(dateTo);
    String preheader = "Your scheduled report for " + period
        + " could not be emailed because it is too large.";
    String paragraph = "Your report for the period " + period
        + " could not be delivered by email because " + escape(reason)
        + ". Please open the dashboard to run and download this report directly.";
    return shell(preheader, paragraph);
  }

  private static String shell(String preheader, String bodyParagraph) {
    return "<!DOCTYPE html>\n"
        + "<html lang=\"en\">\n"
        + "<head>\n"
        + "  <meta charset=\"UTF-8\" />\n"
        + "  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" />\n"
        + "  <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\" />\n"
        + "  <title>Your Report</title>\n"
        + "</head>\n"
        + "<body style=\"margin:0;padding:0;background-color:transparent;"
        + "font-family:Arial,Helvetica,sans-serif;\">\n"

        + "  <div style=\"display:none;font-size:1px;color:#0f1117;line-height:1px;max-height:0;"
        + "max-width:0;opacity:0;overflow:hidden;mso-hide:all;\">\n"
        + "    " + preheader + "\n"
        + "  </div>\n"

        + "  <table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" "
        + "border=\"0\" style=\"background-color:transparent;padding:40px 0;\">\n"
        + "    <tr><td align=\"center\">\n"
        + "      <table role=\"presentation\" width=\"600\" cellpadding=\"0\" cellspacing=\"0\" "
        + "border=\"0\" style=\"max-width:600px;width:100%;background-color:#1a1d27;"
        + "border-radius:12px;overflow:hidden;\">\n"

        // Body
        + "        <tr>\n"
        + "          <td style=\"padding:36px 40px 32px;\" align=\"center\">\n"
        + "            <p style=\"margin:0;color:#c4c8dc;font-size:15px;line-height:1.7;\">"
        + bodyParagraph + "</p>\n"

        // CTA
        + "            <table role=\"presentation\" width=\"100%\" cellpadding=\"0\" "
        + "cellspacing=\"0\" border=\"0\" style=\"margin-top:24px;\">\n"
        + "              <tr><td align=\"center\">\n"
        + "                <a href=\"" + DASHBOARD_URL + "\" style=\"display:inline-block;"
        + "background:linear-gradient(135deg,#6c47ff 0%,#3ecfcf 100%);color:#ffffff;font-size:15px;"
        + "font-weight:700;text-decoration:none;padding:14px 36px;border-radius:8px;"
        + "letter-spacing:0.3px;\">Open Dashboard →</a>\n"
        + "              </td></tr>\n"
        + "            </table>\n"

        + "          </td>\n"
        + "        </tr>\n"

        + "      </table>\n"
        + "    </td></tr>\n"
        + "  </table>\n"
        + "</body>\n"
        + "</html>";
  }

  private static String escape(String value) {
    if (value == null) {
      return "";
    }
    return value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;");
  }
}
