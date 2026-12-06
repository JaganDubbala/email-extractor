const API = "/api/extract";
const MAX_FILES = 10;
let currentId = null;

const sourceName = document.getElementById("sourceName");
const text = document.getElementById("text");
const extractBtn = document.getElementById("extractBtn");
const message = document.getElementById("message");
const resultCard = document.getElementById("resultCard");
const resultTitle = document.getElementById("resultTitle");
const emailList = document.getElementById("emailList");
const copyBtn = document.getElementById("copyBtn");
const lookupId = document.getElementById("lookupId");
const lookupBtn = document.getElementById("lookupBtn");
const fileInput = document.getElementById("fileInput");
const fileCount = document.getElementById("fileCount");
const uploadBtn = document.getElementById("uploadBtn");

function showMessage(msg, type) {
  message.textContent = msg;
  message.className = "message " + (type || "");
}

function showResult(data) {
  currentId = data.id;
  resultTitle.textContent =
    `#${data.id} · ${data.sourceName} · ${data.emails.length} email(s)`;
  emailList.innerHTML = "";
  data.emails.forEach(addr => {
    const li = document.createElement("li");
    li.textContent = addr;
    emailList.appendChild(li);
  });
  resultCard.hidden = false;
}

// ---- Paste text ----
extractBtn.addEventListener("click", async () => {
  if (!sourceName.value.trim() || !text.value.trim()) {
    showMessage("Please fill in both the source name and the text.", "error");
    return;
  }
  extractBtn.disabled = true;
  showMessage("Extracting...");
  try {
    const res = await fetch(API, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ sourceName: sourceName.value.trim(), text: text.value })
    });
    if (!res.ok) throw new Error("Server returned " + res.status);
    const data = await res.json();
    showResult(data);
    showMessage(data.emails.length ? "Done and saved." : "No emails found.", "ok");
  } catch (err) {
    showMessage("Error: " + err.message, "error");
  } finally {
    extractBtn.disabled = false;
  }
});

// ---- Upload multiple files ----
fileInput.addEventListener("change", () => {
  const n = fileInput.files.length;
  fileCount.textContent = n ? `${n} file(s) selected` : "";
  fileCount.className = "message" + (n > MAX_FILES ? " error" : "");
  if (n > MAX_FILES) fileCount.textContent = `Too many files (${n}). Maximum is ${MAX_FILES}.`;
});

uploadBtn.addEventListener("click", async () => {
  const files = [...fileInput.files];
  if (!files.length) { showMessage("Choose at least one file.", "error"); return; }
  if (files.length > MAX_FILES) {
    showMessage(`Please choose at most ${MAX_FILES} files.`, "error");
    return;
  }

  const form = new FormData();
  files.forEach(f => form.append("files", f));
  if (sourceName.value.trim()) form.append("sourceName", sourceName.value.trim());

  uploadBtn.disabled = true;
  showMessage("Reading files...");
  try {
    const res = await fetch(API + "/files", { method: "POST", body: form });
    if (!res.ok) throw new Error((await res.text()) || "Server returned " + res.status);
    const data = await res.json();
    showResult(data);
    showMessage(data.emails.length
      ? `Done. ${data.emails.length} unique email(s) from ${files.length} file(s).`
      : "No emails found in these files.", "ok");
  } catch (err) {
    showMessage("Error: " + err.message, "error");
  } finally {
    uploadBtn.disabled = false;
  }
});

// ---- Download buttons ----
document.querySelectorAll(".downloads button").forEach(btn => {
  btn.addEventListener("click", () => {
    if (currentId == null) return;
    window.location.href = `${API}/${currentId}/download?format=${btn.dataset.format}`;
  });
});

// ---- Load a saved result ----
lookupBtn.addEventListener("click", async () => {
  const id = lookupId.value;
  if (!id) { showMessage("Enter an ID first.", "error"); return; }
  try {
    const res = await fetch(`${API}/${id}`);
    if (!res.ok) throw new Error("No result with ID " + id);
    showResult(await res.json());
    showMessage("Loaded.", "ok");
  } catch (err) {
    showMessage("Error: " + err.message, "error");
  }
});

// ---- Copy ----
copyBtn.addEventListener("click", async () => {
  const all = [...emailList.children].map(li => li.textContent).join("\n");
  try {
    await navigator.clipboard.writeText(all);
    showMessage("Copied to clipboard.", "ok");
  } catch {
    showMessage("Copy failed. Select the emails and copy them manually.", "error");
  }
});