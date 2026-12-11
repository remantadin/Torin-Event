const activeWriter = document.getElementById("activeWriters");
const writersMetrics = document.getElementById("writersMetrics");
const writerCards = new Map();
const numberFormatter = new Intl.NumberFormat("ru-RU");

function updateWriterMetric(metric) {
    const { writerId, totalMessages, totalErrors, lastUpdate } = metric;

    if (!writerCards.has(writerId)) {
        return;
    }

    const card = writerCards.get(writerId);

    card.messages.textContent = formatNumber(totalMessages);
    card.errors.textContent = formatNumber(totalErrors);
    card.lastUpdate.textContent = lastUpdate
        ? `Последнее обновление: ${new Date(lastUpdate).toLocaleString("ru-RU")}`
        : "Последнее обновление: —";

    setWriterOnline(card);
}

function createWriterCard(writerId) {
    const element = document.createElement("div");
    element.className = "writer-card";

    const header = document.createElement("div");
    header.className = "writer-card-header";

    const status = document.createElement("span");
    status.className = "writer-status online";
    status.title = "Online";

    const title = document.createElement("div");
    title.className = "writer-id";
    title.textContent = writerId;

    header.append(status, title);

    const stats = document.createElement("div");
    stats.className = "writer-stats";

    const messages = createStat(stats, "Сообщения");
    const errors = createStat(stats, "Ошибки", "writer-errors");

    const lastUpdate = document.createElement("div");
    lastUpdate.className = "writer-last-update";
    lastUpdate.textContent = "Последнее обновление: —";

    element.append(header, stats, lastUpdate);

    return { element, status, messages, errors, lastUpdate };
}

function createStat(container, label, valueClass = "") {
    const stat = document.createElement("div");
    stat.className = "writer-stat";

    const labelElement = document.createElement("div");
    labelElement.className = "writer-stat-label";
    labelElement.textContent = label;

    const valueElement = document.createElement("div");
    valueElement.className = `writer-stat-value ${valueClass}`;
    valueElement.textContent = "—";

    stat.append(labelElement, valueElement);
    container.appendChild(stat);

    return valueElement;
}

function formatNumber(value) {
    return value == null ? "—" : numberFormatter.format(value);
}

function updateEmptyMessage() {
    const emptyMessage = writersMetrics.querySelector(".writers-empty");

    if (writerCards.size === 0) {
        if (!emptyMessage) {
            const message = document.createElement("div");
            message.className = "writers-empty";
            message.textContent = "Нет активных writers";
            writersMetrics.appendChild(message);
        }
    } else {
        emptyMessage?.remove();
    }
}

function setWriterOffline(writerId) {
    const card = writerCards.get(writerId);
    if (!card) return;

    card.status.classList.remove("online");
    card.status.classList.add("offline");
    card.status.title = "Offline";
}

function setWriterOnline(card) {
    card.status.classList.remove("offline");
    card.status.classList.add("online");
    card.status.title = "Online";
}

function addWriter(writerId) {
    if (writerCards.has(writerId)) return;

    const card = createWriterCard(writerId);

    writerCards.set(writerId, card);
    writersMetrics.appendChild(card.element);

    updateEmptyMessage();

    const val = Number.parseInt(activeWriter.textContent, 10) || 0;
    activeWriter.textContent = val + 1;
}

function removeWriter(writerId) {
    const card = writerCards.get(writerId);

    if (!card) return;

    card.element.remove();
    writerCards.delete(writerId);

    updateEmptyMessage();

    const val = Number.parseInt(activeWriter.textContent, 10) || 0;
    activeWriter.textContent = Math.max(0, val - 1);
}

async function loadActiveWriters() {
    try {
        const response = await fetch("/api/v1/writer/online");

        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }

        const writers = await response.json();

        for (const writer of writers) {
            addWriter(writer.writerId);
        }
    } catch (error) {
        console.error("Не удалось загрузить активных writers:", error);
    }
}

document.addEventListener("DOMContentLoaded", loadActiveWriters);