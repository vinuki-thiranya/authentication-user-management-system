<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Password Reset</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <style>
        li {
            text-indent: -1em;
        }

        @media only screen and (max-width: 600px) {
            .button-table {
                width: 100% !important;
            }

            .button__td a {
                font-size: 16px !important;
                padding: 12px !important;
            }
        }
    </style>
</head>
<body style="margin: 0; padding: 0; background-color: #F7F8FA; font-family: sans-serif;">

<div style="display: none; max-height: 0; overflow: hidden; font-size: 1px; color: #ffffff; line-height: 1px;">
    You requested a password reset for your Spare Part App account.
</div>

<table role="presentation" border="0" cellpadding="0" cellspacing="0" width="100%" style="background-color: #F7F8FA;">
    <tr>
        <td align="center" style="padding: 20px;">
            <table role="presentation" border="0" cellpadding="0" cellspacing="0" width="600" style="background: #ffffff; border-radius: 8px; overflow: hidden;">

                <tr>
                    <td align="center" style="background-color: #336f85; padding: 20px; color: #ffffff;">
                        <h2 style="margin: 0; font-size: 22px;">Password Reset Link</h2>
                    </td>
                </tr>

                <tr>
                    <td style="padding: 30px; color: #474747; font-size: 16px;">
                        <h1 style="margin-top: 0;">Hello ${userName},</h1>
                        <p>
                            Please click the button below to change your password for <strong>Spare Part App</strong>.
                            The link will be valid for the next <strong>${expirationTime}</strong> minutes.
                        </p>

                        <table class="button-table" role="presentation" border="0" cellpadding="0" cellspacing="0" width="100%" style="margin: 30px 0;">
                            <tr>
                                <td align="center">
                                    <a href="${userResetPasswordLink}" target="_blank"
                                       style="background-color: #008bcb; color: #ffffff; padding: 14px 24px; font-size: 18px; text-decoration: none; border-radius: 6px; display: inline-block;">
                                        Reset Password
                                    </a>
                                </td>
                            </tr>
                        </table>

                        <p>
                            If you didn’t request this password reset, you can safely ignore this email.
                        </p>

                        <p>
                            Contact our support team if you have any questions or concerns.
                            <a href="mailto:support@example.com" style="color: #316fea; text-decoration: none;">Ask us any question</a>.
                        </p>

                        <p style="margin-top: 40px;">
                            Best regards,<br>
                            The Spare Part App team
                        </p>
                    </td>
                </tr>

            </table>
        </td>
    </tr>
</table>
</body>
</html>
