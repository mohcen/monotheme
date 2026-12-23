<#function hex value start>
  <#local digits = "0123456789abcdef">
  <#return digits?index_of(value[start]) * 16 + digits?index_of(value[start + 1])>
</#function>
<#macro emailLayout>
<#local primary = (properties.monoPrimary!"")?lower_case>
<#if primary?matches("#[0-9a-f]{3}")>
  <#local primary = "#" + primary[1] + primary[1] + primary[2] + primary[2] + primary[3] + primary[3]>
</#if>
<#if !primary?matches("#[0-9a-f]{6}")>
  <#local primary = "#3730a3">
</#if>
<#local onPrimary = ((hex(primary, 1) * 299 + hex(primary, 3) * 587 + hex(primary, 5) * 114) / 1000 > 150)?then("#1c1917", "#ffffff")>
<#local logo = properties.monoLogo!"">
<#local direction = (ltr)?then("ltr", "rtl")>
<!doctype html>
<html lang="${locale.language}" dir="${direction}">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
</head>
<body style="margin:0;padding:0;background:#f5f5f4;">
  <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="background:#f5f5f4;">
    <tr>
      <td align="center" style="padding:32px 16px;">
        <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="max-width:560px;background:#ffffff;border-radius:12px;overflow:hidden;">
          <tr>
            <td style="padding:24px 32px;background:${primary};color:${onPrimary};font:600 20px/1.3 system-ui,-apple-system,'Segoe UI',Roboto,Arial,sans-serif;">
              <#if logo?matches("https://[^\\s\"'<>]+")><img src="${logo}" alt="" height="36" style="display:block;height:36px;border:0;margin-bottom:12px;"></#if>
              ${realmName!}
            </td>
          </tr>
          <tr>
            <td dir="${direction}" style="padding:24px 32px 32px;color:#1c1917;font:16px/1.6 system-ui,-apple-system,'Segoe UI',Roboto,Arial,sans-serif;">
              <#nested>
            </td>
          </tr>
        </table>
      </td>
    </tr>
  </table>
</body>
</html>
</#macro>
