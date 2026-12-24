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
  <#local primary = "#5b3df5">
</#if>
<#local onPrimary = ((hex(primary, 1) * 299 + hex(primary, 3) * 587 + hex(primary, 5) * 114) / 1000 > 150)?then("#1c1917", "#ffffff")>
<#local logo = properties.monoLogo!"">
<#local link = primary>
<#local darkLink = primary>
<#local radius = 12>
<#local showName = true>
<#if mono??>
  <#local primary = mono.primary>
  <#local onPrimary = mono.onPrimary>
  <#local link = mono.link>
  <#local darkLink = mono.darkLink>
  <#local radius = mono.radius>
  <#local logo = mono.logo>
  <#local showName = mono.showName || !logo?has_content>
</#if>
<#local direction = (ltr)?then("ltr", "rtl")>
<#local font = (ltr)?then("'Plus Jakarta Sans',Inter,system-ui,-apple-system,'Segoe UI',Roboto,Arial,sans-serif", "Vazirmatn,system-ui,-apple-system,'Segoe UI',Tahoma,Arial,sans-serif")>
<!doctype html>
<html lang="${locale.language}" dir="${direction}">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="color-scheme" content="light dark">
  <meta name="supported-color-schemes" content="light dark">
  <style>
    .mono-text p { margin: 0 0 18px; }
    .mono-text p:last-child { margin-bottom: 0; }
    .mono-text a { color: ${link}; }
    .mono-text p > a:only-child { display: inline-block; padding: 13px 24px; border-radius: ${radius?c}px; background: ${primary}; color: ${onPrimary}; font-weight: 600; text-decoration: none; }
    @media (prefers-color-scheme: dark) {
      .mono-page { background: #0c0c13 !important; }
      .mono-card { background: #16161f !important; border-color: #2a2a37 !important; }
      .mono-name, .mono-text { color: #f4f4f8 !important; }
      .mono-text a { color: ${darkLink}; }
      .mono-text p > a:only-child { color: ${onPrimary}; }
    }
  </style>
</head>
<body class="mono-page" style="margin:0;padding:0;background:#f4f4f9;">
  <table role="presentation" class="mono-page" width="100%" cellpadding="0" cellspacing="0" style="background:#f4f4f9;">
    <tr>
      <td align="center" style="padding:40px 16px;">
        <table role="presentation" width="100%" cellpadding="0" cellspacing="0" style="max-width:560px;">
          <tr>
            <td class="mono-name" align="center" style="padding:0 0 24px;color:#15151f;font:700 20px/1.4 ${font};">
              <#if logo?matches("https?://[^\\s\"'<>]+")><img src="${logo}" alt="${showName?then("", realmName!)}" height="40" style="display:block;height:40px;margin:0 auto 12px;border:0;"></#if>
              <#if showName>${realmName!}</#if>
            </td>
          </tr>
          <tr>
            <td class="mono-card" style="background:#ffffff;border:1px solid #e6e6ef;border-radius:${(radius * 2)?c}px;overflow:hidden;">
              <div class="mono-text" dir="${direction}" style="padding:34px 36px 38px;color:#15151f;font:16px/1.65 ${font};">
                <#nested>
              </div>
            </td>
          </tr>
        </table>
      </td>
    </tr>
  </table>
</body>
</html>
</#macro>
