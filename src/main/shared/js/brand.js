(() => {
  const script = document.querySelector('script[src*="/js/brand.js"]');
  const realm = window.location.pathname.match(/\/(?:realms|admin)\/([^/]+)\//);
  if (!script || !realm) {
    return;
  }
  const base = script.src.split("/resources/")[0];
  const link = document.createElement("link");
  link.rel = "stylesheet";
  link.href = `${base}/realms/${realm[1]}/monotheme/brand.css`;
  link.setAttribute("blocking", "render");
  document.head.append(link);
})();
