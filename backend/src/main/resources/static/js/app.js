/**
 * SmartHire lightweight frontend utilities.
 */
document.addEventListener("DOMContentLoaded", function () {
    // Auto-dismiss flash alerts after 5 seconds
    const alerts = document.querySelectorAll(".alert-dismissible");
    alerts.forEach(function (alertEl) {
        setTimeout(function () {
            if (typeof bootstrap !== "undefined" && bootstrap.Alert) {
                const instance = bootstrap.Alert.getOrCreateInstance(alertEl);
                instance.close();
            }
        }, 5000);
    });

    // Helper for quick-add skill chips on student profile page
    const skillInput = document.getElementById("skillsText");
    document.querySelectorAll("[data-add-skill]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            if (!skillInput) return;
            const skill = btn.getAttribute("data-add-skill");
            const current = skillInput.value
                .split(",")
                .map(s => s.trim())
                .filter(Boolean);
            const exists = current.some(s => s.toLowerCase() === skill.toLowerCase());
            if (!exists) {
                current.push(skill);
                skillInput.value = current.join(", ");
            }
        });
    });

    // Confirmation prompts on destructive actions
    document.querySelectorAll("form[data-confirm]").forEach(function (form) {
        form.addEventListener("submit", function (e) {
            const msg = form.getAttribute("data-confirm");
            if (!window.confirm(msg)) {
                e.preventDefault();
            }
        });
    });
});
