(function () {
  const theme = document.documentElement.dataset.theme === "dark" ? "dark" : "light";
  document.querySelectorAll("[data-theme-set]").forEach((button) => {
    button.setAttribute("aria-pressed", button.dataset.themeSet === theme ? "true" : "false");
  });

  document.addEventListener("click", (event) => {
    const themeButton = event.target.closest("[data-theme-set]");
    if (themeButton) {
      const next = themeButton.dataset.themeSet;
      document.documentElement.dataset.theme = next;
      localStorage.setItem("marky-field-theme", next);
      document.querySelectorAll("[data-theme-set]").forEach((button) => {
        button.setAttribute("aria-pressed", button.dataset.themeSet === next ? "true" : "false");
      });
      return;
    }
    const row = event.target.closest(".check-row[data-live='true']");
    if (row) {
      row.classList.toggle("is-checked");
      row.setAttribute("aria-pressed", row.classList.contains("is-checked") ? "true" : "false");
      return;
    }
    const taskCheck = event.target.closest(".task-check[data-live='true']");
    if (taskCheck) {
      const taskRow = taskCheck.closest(".task-row");
      const done = taskRow.classList.toggle("is-done");
      taskCheck.setAttribute("aria-pressed", done ? "true" : "false");
      taskCheck.setAttribute("aria-label", done ? "Mark not done" : "Mark done");
      return;
    }
    const link = event.target.closest(".md a");
    if (link) event.preventDefault();
  });
})();
