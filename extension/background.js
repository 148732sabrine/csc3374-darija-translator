chrome.runtime.onInstalled.addListener(() => {
  chrome.contextMenus.create({ id: "translate", title: "Translate selection to Darija", contexts: ["selection"] });
  chrome.sidePanel.setPanelBehavior({ openPanelOnActionClick: true });
});

chrome.contextMenus.onClicked.addListener((info, tab) => {
  if (info.menuItemId !== "translate" || !tab) return;
  chrome.sidePanel.open({ windowId: tab.windowId });
  chrome.storage.session.set({ ["selection-" + tab.windowId]: info.selectionText || "" });
});
