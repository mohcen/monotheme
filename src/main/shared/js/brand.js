(() => {
  const script = document.querySelector('script[src*="/js/brand.js"]');
  const realm = window.location.pathname.match(/\/(?:realms|admin)\/([^/]+)\//);
  if (!script) {
    return;
  }
  const client = new URLSearchParams(window.location.search).get("client_id");
  const query = client ? `?client=${encodeURIComponent(client)}` : "";
  const base = `${script.src.split("/resources/")[0]}/realms/${realm ? realm[1] : "master"}/monotheme`;

  const style = document.createElement("link");
  style.rel = "stylesheet";
  style.href = `${base}/brand.css${query}`;
  style.setAttribute("blocking", "render");

  document.querySelectorAll('link[rel~="icon"]').forEach((icon) => icon.remove());
  const icon = document.createElement("link");
  icon.rel = "icon";
  icon.href = `${base}/icon${query}`;
  document.head.append(style, icon);
})();
