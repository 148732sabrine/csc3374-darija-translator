const field = id => document.getElementById(id);
async function loadSelection() {
  const window = await chrome.windows.getCurrent();
  const key = "selection-" + window.id;
  chrome.storage.onChanged.addListener((updates, area) => {
    if (area === "session" && updates[key]) field("source").value = updates[key].newValue;
  });
  const saved = await chrome.storage.session.get(key);
  if (saved[key]) field("source").value = saved[key];
}
loadSelection();

field("form").addEventListener("submit", async event => {
  event.preventDefault();
  field("send").disabled = true;
  field("result").textContent = "Translating…";
  try {
    const bytes = new TextEncoder().encode(field("user").value + ":" + field("password").value);
    const response = await fetch("http://127.0.0.1:8080/api/translate", {
      method: "POST", headers: { "Content-Type": "application/json", Authorization: "Basic " + btoa(String.fromCharCode(...bytes)) },
      body: JSON.stringify({text: field("source").value})
    });
    if (!response.ok) throw new Error(response.status === 401 ? "Check your username and password." : "Service returned HTTP " + response.status);
    field("result").textContent = (await response.json()).translation;
  } catch (error) { field("result").textContent = error.message; }
  finally { field("send").disabled = false; }
});
