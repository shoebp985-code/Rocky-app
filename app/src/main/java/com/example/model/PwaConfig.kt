package com.example.model

import androidx.compose.ui.graphics.Color

enum class RockyNavTab(val labelResName: String) {
    HOME("home"),
    CONFIG("config"),
    FILES("files"),
}

enum class DisplayMode(val value: String, val label: String, val subtitle: String) {
    STANDALONE("standalone", "Standalone", "App window, no browser bar"),
    FULLSCREEN("fullscreen", "Fullscreen", "Hides system bars too"),
    MINIMAL_UI("minimal-ui", "Minimal UI", "Shows subtle back button"),
}

enum class AppOrientation(val value: String, val label: String) {
    PORTRAIT("portrait", "Portrait"),
    ANY("any", "Any"),
    LANDSCAPE("landscape", "Landscape"),
}

enum class PwaFileTab(val fileName: String, val assetPath: String) {
    MANIFEST("manifest.json", "app/src/main/assets/pwa/manifest.json"),
    SERVICE_WORKER("sw.js", "app/src/main/assets/pwa/sw.js"),
    INDEX_HTML("index.html", "app/src/main/assets/pwa/index.html"),
}

data class ThemeSwatch(
    val id: String,
    val label: String,
    val themeHex: String,
    val accentHex: String,
    val themeColor: Color,
    val accentColor: Color,
)

val RockyThemeSwatches = listOf(
    ThemeSwatch(
        id = "obsidian_coral",
        label = "Obsidian Coral",
        themeHex = "#0F172A",
        accentHex = "#FF6B35",
        themeColor = Color(0xFF0F172A),
        accentColor = Color(0xFFFF6B35),
    ),
    ThemeSwatch(
        id = "slate_amber",
        label = "Slate Amber",
        themeHex = "#171F32",
        accentHex = "#FBBF24",
        themeColor = Color(0xFF171F32),
        accentColor = Color(0xFFFBBF24),
    ),
    ThemeSwatch(
        id = "carbon_emerald",
        label = "Carbon Emerald",
        themeHex = "#0A1A16",
        accentHex = "#34D399",
        themeColor = Color(0xFF0A1A16),
        accentColor = Color(0xFF34D399),
    ),
    ThemeSwatch(
        id = "indigo_sky",
        label = "Indigo Sky",
        themeHex = "#111633",
        accentHex = "#38BDF8",
        themeColor = Color(0xFF111633),
        accentColor = Color(0xFF38BDF8),
    ),
    ThemeSwatch(
        id = "crimson_noir",
        label = "Crimson Noir",
        themeHex = "#1C1017",
        accentHex = "#FB7185",
        themeColor = Color(0xFF1C1017),
        accentColor = Color(0xFFFB7185),
    ),
)

data class PwaChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val passed: Boolean,
)

data class PwaConfig(
    val appName: String = "Rocky",
    val shortName: String = "Rocky",
    val startUrl: String = "./index.html",
    val cacheName: String = "rocky-pwa-v1",
    val displayMode: DisplayMode = DisplayMode.STANDALONE,
    val orientation: AppOrientation = AppOrientation.PORTRAIT,
    val themeSwatch: ThemeSwatch = RockyThemeSwatches.first(),
) {
    private fun escapeJson(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"")

    private fun escapeHtml(value: String): String =
        value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")

    fun generateManifestJson(): String {
        val safeName = escapeJson(appName.trim().ifEmpty { "Rocky" })
        val safeShort = escapeJson(shortName.trim().ifEmpty { safeName })
        val safeStart = escapeJson(startUrl.trim().ifEmpty { "./index.html" })
        return """
{
  "name": "$safeName",
  "short_name": "$safeShort",
  "description": "$safeName standalone installable Progressive Web App with offline support.",
  "start_url": "$safeStart",
  "scope": "./",
  "display": "${displayMode.value}",
  "orientation": "${orientation.value}",
  "background_color": "${themeSwatch.themeHex}",
  "theme_color": "${themeSwatch.themeHex}",
  "icons": [
    {
      "src": "./icons/icon-192.png",
      "sizes": "192x192",
      "type": "image/png",
      "purpose": "any"
    },
    {
      "src": "./icons/icon-512.png",
      "sizes": "512x512",
      "type": "image/png",
      "purpose": "any maskable"
    }
  ]
}
        """.trimIndent()
    }

    fun generateServiceWorkerJs(): String {
        val safeCache = cacheName.trim()
            .replace(Regex("[^a-zA-Z0-9._-]"), "-")
            .ifEmpty { "rocky-pwa-v1" }
        return """
const CACHE_NAME = '$safeCache';
const STATIC_ASSETS = [
  './',
  './index.html',
  './manifest.json',
  './icons/icon-192.png',
  './icons/icon-512.png'
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(STATIC_ASSETS))
  );
  self.skipWaiting();
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(
        keys
          .filter((key) => key !== CACHE_NAME)
          .map((key) => caches.delete(key))
      )
    )
  );
  self.clients.claim();
});

self.addEventListener('fetch', (event) => {
  if (event.request.method !== 'GET') return;

  event.respondWith(
    caches.match(event.request).then((cached) => {
      if (cached) return cached;

      return fetch(event.request)
        .then((response) => {
          if (!response || response.status !== 200 || response.type !== 'basic') {
            return response;
          }
          const copy = response.clone();
          caches.open(CACHE_NAME).then((cache) => cache.put(event.request, copy));
          return response;
        })
        .catch(() =>
          event.request.mode === 'navigate'
            ? caches.match('./index.html')
            : new Response('Offline', { status: 503 })
        );
    })
  );
});
        """.trimIndent()
    }

    fun generateIndexHtml(): String {
        val safeTitle = escapeHtml(appName.trim().ifEmpty { "Rocky" })
        return """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0, viewport-fit=cover">
  <title>$safeTitle</title>
  <meta name="theme-color" content="${themeSwatch.themeHex}">
  <meta name="mobile-web-app-capable" content="yes">
  <meta name="apple-mobile-web-app-capable" content="yes">
  <meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">
  <meta name="apple-mobile-web-app-title" content="$safeTitle">
  <link rel="manifest" href="./manifest.json">
  <link rel="icon" type="image/png" sizes="192x192" href="./icons/icon-192.png">
  <link rel="apple-touch-icon" href="./icons/icon-192.png">
</head>
<body style="background:${themeSwatch.themeHex};color:#F8FAFC;">
  <h1>$safeTitle</h1>
  <button id="installBtn" hidden>Install App</button>

  <script>
    if ('serviceWorker' in navigator) {
      window.addEventListener('load', () => {
        navigator.serviceWorker.register('./sw.js');
      });
    }

    let deferredPrompt = null;
    const installBtn = document.getElementById('installBtn');
    window.addEventListener('beforeinstallprompt', (e) => {
      e.preventDefault();
      deferredPrompt = e;
      installBtn.hidden = false;
    });
    installBtn.addEventListener('click', async () => {
      if (!deferredPrompt) return;
      deferredPrompt.prompt();
      await deferredPrompt.userChoice;
      deferredPrompt = null;
      installBtn.hidden = true;
    });
  </script>
</body>
</html>
        """.trimIndent()
    }

    fun contentFor(tab: PwaFileTab): String = when (tab) {
        PwaFileTab.MANIFEST -> generateManifestJson()
        PwaFileTab.SERVICE_WORKER -> generateServiceWorkerJs()
        PwaFileTab.INDEX_HTML -> generateIndexHtml()
    }

    fun buildShareBundle(): String = buildString {
        appendLine("=== ${appName.trim().ifEmpty { "Rocky" }} PWA Bundle ===")
        appendLine()
        appendLine("--- manifest.json ---")
        appendLine(generateManifestJson())
        appendLine()
        appendLine("--- sw.js ---")
        appendLine(generateServiceWorkerJs())
        appendLine()
        appendLine("--- index.html ---")
        appendLine(generateIndexHtml())
    }

    fun buildChecklist(): List<PwaChecklistItem> = listOf(
        PwaChecklistItem(
            id = "manifest",
            title = "Web App Manifest Linked",
            detail = "manifest.json configured for \"${appName.trim().ifEmpty { "Rocky" }}\"",
            passed = appName.isNotBlank() && shortName.isNotBlank(),
        ),
        PwaChecklistItem(
            id = "display",
            title = "Standalone Display Mode",
            detail = "display: \"${displayMode.value}\" hides Chrome address bar",
            passed = displayMode == DisplayMode.STANDALONE || displayMode == DisplayMode.FULLSCREEN,
        ),
        PwaChecklistItem(
            id = "icons",
            title = "192px & 512px Maskable Icons",
            detail = "Bundled in assets/pwa/icons/ with solid slate backdrop",
            passed = true,
        ),
        PwaChecklistItem(
            id = "sw",
            title = "Offline Service Worker",
            detail = "sw.js precaches shell inside cache '${cacheName.trim().ifEmpty { "rocky-pwa-v1" }}'",
            passed = cacheName.isNotBlank(),
        ),
        PwaChecklistItem(
            id = "theme",
            title = "Theme Color & Meta Tags",
            detail = "theme-color set to ${themeSwatch.themeHex} with Apple standalone tags",
            passed = true,
        ),
    )
}
