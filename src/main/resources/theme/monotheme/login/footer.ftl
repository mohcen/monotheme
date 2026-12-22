<#macro link key>
  <#local target = msg(key + "Url")>
  <#if target?starts_with("https://")>
    <a href="${target}" target="_blank" rel="noopener noreferrer">${msg(key)}</a>
  </#if>
</#macro>
<#macro content>
  <noscript>
    <link rel="stylesheet" href="${url.resourcesPath?keep_before_last("/resources/")}/realms/${realm.name?url('UTF-8')}/monotheme/brand.css">
  </noscript>
  <nav class="mono-footer" aria-label="${msg("monoFooter")}">
    <@link key="monoImprint"/>
    <@link key="monoPrivacy"/>
    <@link key="monoHelp"/>
  </nav>
</#macro>
