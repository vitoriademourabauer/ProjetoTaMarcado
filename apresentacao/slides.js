const slides = Array.from(document.querySelectorAll(".slide"));
const counter = document.querySelector("#counter");
const previous = document.querySelector("#prev");
const next = document.querySelector("#next");
const themeToggle = document.querySelector("#theme-toggle");
const diagramDialog = document.querySelector("#diagram-dialog");
const diagramImage = document.querySelector("#diagram-image");
const video = document.querySelector("#demo-video");
const videoStatus = document.querySelector("#video-status");
let current = 0;
let exampleState = "AGENDADO";

function showSlide(index) {
  current = Math.min(Math.max(index, 0), slides.length - 1);
  slides.forEach((slide, i) => {
    slide.classList.toggle("active", i === current);
    slide.setAttribute("aria-hidden", i === current ? "false" : "true");
  });
  if (!slides[current].contains(video)) video.pause();
  counter.textContent = `${current + 1} / ${slides.length}`;
  previous.disabled = current === 0;
  next.disabled = current === slides.length - 1;
  document.querySelector("#progress-bar").style.width = `${((current + 1) / slides.length) * 100}%`;
  window.scrollTo(0, 0);
}

previous.addEventListener("click", () => showSlide(current - 1));
next.addEventListener("click", () => showSlide(current + 1));
themeToggle.addEventListener("click", () => {
  const isLight = document.body.classList.toggle("light-mode");
  themeToggle.setAttribute("aria-pressed", String(isLight));
  themeToggle.textContent = isLight ? "Modo escuro" : "Modo claro";
});
document.querySelector("#fullscreen").addEventListener("click", async () => {
  try {
    if (document.fullscreenElement) await document.exitFullscreen();
    else await document.documentElement.requestFullscreen();
  } catch {
    window.alert("Não foi possível ativar a tela cheia neste navegador.");
  }
});

document.querySelectorAll("[data-diagram]").forEach((button) => {
  button.addEventListener("click", () => {
    diagramImage.src = button.dataset.diagram;
    diagramImage.alt = button.dataset.title;
    document.querySelector("#diagram-title").textContent = button.dataset.title;
    diagramDialog.showModal();
  });
});
document.querySelector("#close-diagram").addEventListener("click", () => diagramDialog.close());

document.querySelectorAll("[data-state-action]").forEach((button) => {
  button.addEventListener("click", () => {
    const action = button.dataset.stateAction;
    const message = document.querySelector("#state-message");
    if (exampleState === "CANCELADO" || exampleState === "CONCLUIDO") {
      const stateLabel = exampleState === "CONCLUIDO" ? "concluído" : "cancelado";
      message.textContent = `Não é possível ${action} um compromisso ${stateLabel}.`;
      return;
    }
    const states = { alterar: "ALTERADO", cancelar: "CANCELADO", concluir: "CONCLUIDO" };
    exampleState = states[action];
    document.querySelector("#state-value").textContent = exampleState;
    message.textContent = `A ação mudou o status para ${exampleState}.`;
  });
});
document.querySelector("#reset-state").addEventListener("click", () => {
  exampleState = "AGENDADO";
  document.querySelector("#state-value").textContent = exampleState;
  document.querySelector("#state-message").textContent = "Alterar, cancelar ou concluir muda o status.";
});

video.addEventListener("error", () => {
  videoStatus.textContent = "Não foi possível carregar o vídeo. Confira se o arquivo está na pasta da apresentação.";
  videoStatus.hidden = false;
});
document.addEventListener("keydown", (event) => {
  if (event.altKey || event.ctrlKey || event.metaKey || diagramDialog.open) return;
  if (event.target.closest("input, select, textarea, video, a, [contenteditable='true']")) return;
  if (event.key === " " && event.target.closest("button, summary")) return;
  if (event.key === "ArrowRight" || event.key === "PageDown" || event.key === " ") {
    event.preventDefault();
    showSlide(current + 1);
  } else if (event.key === "ArrowLeft" || event.key === "PageUp") {
    event.preventDefault();
    showSlide(current - 1);
  } else if (event.key.toLowerCase() === "f") {
    document.querySelector("#fullscreen").click();
  }
});

showSlide(0);
