<#macro link key attribute>
  <#local name = "monotheme." + attribute>
  <#local target = ((client.attributes[name])!"")?has_content?then((client.attributes[name])!"", (realm.attributes[name])!"")>
  <#if !target?has_content>
    <#local target = msg(key + "Url")>
  </#if>
  <#if target?starts_with("https://")>
    <a href="${target}" target="_blank" rel="noopener noreferrer">${msg(key)}</a>
  </#if>
</#macro>
<#macro content>
  <noscript>
    <link rel="stylesheet" href="${url.resourcesPath?keep_before_last("/resources/")}/realms/${realm.name?url('UTF-8')}/monotheme/brand.css<#if (client.clientId)??>?client=${client.clientId?url('UTF-8')}</#if>">
  </noscript>
  <nav class="mono-footer" aria-label="${msg("monoFooter")}">
    <@link key="monoImprint" attribute="imprintUrl"/>
    <@link key="monoPrivacy" attribute="privacyUrl"/>
    <@link key="monoHelp" attribute="helpUrl"/>
  </nav>
</#macro>
