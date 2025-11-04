<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Email Confirmation</title>
    <style type="text/css">
        li {
            text-indent: -1em;
        }
    </style>
</head>
<body style="margin: 0; padding: 0; background-color: #F7F8FA; font-family: sans-serif;">
<div style="display: none; font-size: 1px; line-height: 1px; max-height: 0; max-width: 0; opacity: 0; overflow: hidden;">
    &nbsp;
</div>

<table width="100%" bgcolor="#F7F8FA" cellpadding="0" cellspacing="0">
    <tr>
        <td align="center" style="padding: 15px;">
            <table width="600" bgcolor="#ffffff" cellpadding="0" cellspacing="0" style="border-radius: 4px;">
                <tr>
                    <td bgcolor="#336f85" align="center" style="color: #ffffff; padding: 15px; font-size: 18px; font-weight: 600;">
                        Confirm Your Spare Part App Email
                    </td>
                </tr>

                <tr><td style="height: 30px;"></td></tr>

                <tr>
                    <td style="padding: 0 35px; color: #6f6f6f; text-align: left;">
                        <h1 style="font-size: 24px; font-weight: bold; color: #474747; margin-bottom: 20px;">
                            Hello ${userName},
                        </h1>

                        <p style="font-size: 16px; line-height: 24px; margin-bottom: 20px;">
                            Thank you for signing up with <strong>Spare Part App</strong>, your trusted platform for all your vehicle part needs!
                            <br><br>
                            To activate your account and start shopping, please confirm your email address.
                        </p>

                        <table align="center" cellpadding="0" cellspacing="0" style="margin: 20px auto;">
                            <tr>
                                <td bgcolor="#008bcb" style="border-radius: 7px; text-align: center;">
                                    <a href="${userEmailTokenVerificationLink}"
                                       target="_blank"
                                       rel="noopener"
                                       style="display: inline-block; padding: 14px 24px; font-size: 18px; font-weight: bold; color: #ffffff; text-decoration: none; border-radius: 7px;">
                                        Confirm Email
                                    </a>
                                </td>
                            </tr>
                        </table>

                        <p style="font-size: 16px; line-height: 24px; margin-top: 30px;">
                            If you have any questions or need help, feel free to reach out to our support team.
                            <a href="javascript:void(0);" style="color: #316fea; text-decoration: none;">
                                Contact Support
                            </a>
                        </p>

                        <p style="font-size: 16px; line-height: 24px; margin-top: 45px;">
                            Best regards,<br>
                            The Spare Part App Team
                        </p>
                    </td>
                </tr>

                <tr><td style="height: 30px;"></td></tr>
            </table>
        </td>
    </tr>
</table>
</body>
</html>
