(function () {
    var root = document.documentElement;

    function applyTheme(theme) {
        root.setAttribute("data-theme", theme);
        localStorage.setItem("cnap-theme", theme);
        var old = document.getElementById("theme-switch");
        if (old) old.setAttribute("aria-pressed", theme === "dark" ? "true" : "false");
        var btn = document.getElementById("ew-theme-toggle");
        if (btn) btn.setAttribute("aria-checked", theme === "dark" ? "true" : "false");
    }

    function applyContrast(on) {
        root.setAttribute("data-contrast", on ? "high" : "normal");
        localStorage.setItem("cnap-contrast", on ? "on" : "off");
        var sw = document.getElementById("contrast-switch");
        if (sw) {
            sw.classList.toggle("on", on);
            sw.setAttribute("aria-pressed", on ? "true" : "false");
            sw.setAttribute("aria-checked", on ? "true" : "false");
        }
    }

    function applyFont(size) {
        root.classList.remove("font-lg", "font-xl");
        if (size === "lg") root.classList.add("font-lg");
        if (size === "xl") root.classList.add("font-xl");
        localStorage.setItem("cnap-font", size);
    }

    function preferredTheme() {
        var saved = localStorage.getItem("cnap-theme");
        if (saved === "light" || saved === "dark") return saved;
        return window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
    }

    window.toggleTheme = function () {
        applyTheme(root.getAttribute("data-theme") === "dark" ? "light" : "dark");
    };

    window.toggleContrast = function () {
        applyContrast(root.getAttribute("data-contrast") !== "high");
    };

    window.changeFont = function (dir) {
        var now = localStorage.getItem("cnap-font") || "md";
        var order = ["md", "lg", "xl"];
        var i = order.indexOf(now);
        i = dir === "+" ? Math.min(i + 1, 2) : Math.max(i - 1, 0);
        applyFont(order[i]);
    };

    window.toggleA11y = function () {
        var panel = document.getElementById("a11y-panel");
        var btn = document.getElementById("a11y-btn");
        if (!panel || !btn) return;
        var open = panel.classList.toggle("open");
        btn.setAttribute("aria-expanded", open ? "true" : "false");
    };

    window.focusSearch = function () {
        var field = document.querySelector("input[name='q']");
        if (field) {
            field.focus();
            field.scrollIntoView({ behavior: "smooth", block: "center" });
        } else {
            window.location.href = "/locations";
        }
    };

    applyTheme(preferredTheme());
    applyContrast(localStorage.getItem("cnap-contrast") === "on");
    applyFont(localStorage.getItem("cnap-font") || "md");

    var themeBtn = document.getElementById("ew-theme-toggle");
    if (themeBtn) {
        themeBtn.addEventListener("click", function () {
            toggleTheme();
        });
    }

    document.addEventListener("click", function (e) {
        var panel = document.getElementById("a11y-panel");
        var btn = document.getElementById("a11y-btn");
        if (!panel || !btn) return;
        if (!panel.contains(e.target) && !btn.contains(e.target)) {
            panel.classList.remove("open");
            btn.setAttribute("aria-expanded", "false");
        }
    });
    window.setGoogleLang = function (lang) {
        var value = lang === "en" ? "/uk/en" : "/uk/uk";
        document.cookie = "googtrans=" + value + ";path=/";
        document.cookie = "googtrans=" + value + ";path=/;domain=" + location.hostname;
        location.reload();
    };

    if (!document.getElementById("google_translate_element")) {
        var box = document.createElement("div");
        box.id = "google_translate_element";
        box.style.display = "none";
        document.body.appendChild(box);
        var s = document.createElement("script");
        s.src = "https://translate.google.com/translate_a/element.js?cb=googleTranslateElementInit";
        document.body.appendChild(s);
    }

    window.googleTranslateElementInit = function () {
        if (!window.google || !google.translate) return;
        new google.translate.TranslateElement({
            pageLanguage: "uk",
            includedLanguages: "uk,en",
            autoDisplay: false
        }, "google_translate_element");
    };
})();