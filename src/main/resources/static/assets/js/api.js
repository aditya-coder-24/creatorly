const API_BASE = "";

async function apiRequest(path, options = {}) {
    const config = {
        credentials: "include",
        headers: { ...(options.headers || {}) },
        ...options
    };
    if (!(options.body instanceof FormData) && !config.headers["Content-Type"]) {
        config.headers["Content-Type"] = "application/json";
    }
    const res = await fetch(API_BASE + path, config);
    const text = await res.text();
    let data = null;
    try { data = text ? JSON.parse(text) : null; } catch { data = { message: text }; }

    if (!res.ok) {
        if (res.status === 401 && !window.location.pathname.endsWith("login.html") && !window.location.pathname.endsWith("index.html") && window.location.pathname !== "/") {
            window.location.href = "/login.html";
        }
        const errMsg = (data && data.message) ? data.message : "Request failed (" + res.status + ")";
        throw new Error(errMsg);
    }
    return data;
}

function showToast(message, type = "info") {
    let container = document.getElementById("toastContainer");
    if (!container) {
        container = document.createElement("div");
        container.id = "toastContainer";
        container.className = "toast-container";
        document.body.appendChild(container);
    }
    const toast = document.createElement("div");
    toast.className = "toast " + type;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 3600);
}

function formatNumber(num) {
    if (!num) return "0";
    if (num >= 1000000) return (num / 1000000).toFixed(1) + "M";
    if (num >= 1000) return (num / 1000).toFixed(1) + "K";
    return String(num);
}

function matchClass(score) {
    if (score >= 90) return "match-excellent";
    if (score >= 75) return "match-strong";
    if (score >= 60) return "match-good";
    return "match-low";
}

function escapeHtml(str) {
    if (!str) return "";
    return String(str)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}

function formatDateTime(iso) {
    if (!iso) return "";
    const d = new Date(iso);
    return d.toLocaleDateString("en-IN", { day: "numeric", month: "short" }) + " · " +
           d.toLocaleTimeString("en-IN", { hour: "2-digit", minute: "2-digit" });
}

// Reusable Collaboration Request Modal
function openConnectModal(receiverId, receiverName, receiverHandle) {
    let backdrop = document.getElementById("connectModalBackdrop");
    if (!backdrop) {
        backdrop = document.createElement("div");
        backdrop.id = "connectModalBackdrop";
        backdrop.className = "modal-backdrop";
        backdrop.innerHTML = `
            <div class="modal-box">
                <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:14px;">
                    <h3 style="font-size:1.15rem;">Send Collaboration Request</h3>
                    <button class="btn-outline btn-sm" onclick="closeConnectModal()"><i class="fa-solid fa-xmark"></i></button>
                </div>
                <p id="connectTargetLabel" style="font-size:0.88rem;color:var(--text-muted);margin-bottom:16px;"></p>
                <form id="connectModalForm">
                    <input type="hidden" id="connectReceiverId" />
                    <div class="form-group">
                        <label>Collaboration Idea *</label>
                        <input type="text" id="connectIdea" class="form-control" placeholder="e.g., Joint Weekend Travel Reel Series" required maxlength="300" />
                    </div>
                    <div class="form-group">
                        <label>Personal Pitch Message *</label>
                        <textarea id="connectMessage" class="form-control" rows="4" placeholder="Introduce yourself and explain how both audiences benefit..." required maxlength="1000"></textarea>
                    </div>
                    <div style="display:flex;gap:10px;justify-content:flex-end;">
                        <button type="button" class="btn-outline" onclick="closeConnectModal()">Cancel</button>
                        <button type="submit" class="btn-gradient" id="connectSubmitBtn"><i class="fa-solid fa-paper-plane"></i> Send Request</button>
                    </div>
                </form>
            </div>`;
        document.body.appendChild(backdrop);
        document.getElementById("connectModalForm").addEventListener("submit", async (e) => {
            e.preventDefault();
            const btn = document.getElementById("connectSubmitBtn");
            btn.disabled = true;
            try {
                await apiRequest("/api/collaborations", {
                    method: "POST",
                    body: JSON.stringify({
                        receiverId: Number(document.getElementById("connectReceiverId").value),
                        collaborationIdea: document.getElementById("connectIdea").value.trim(),
                        message: document.getElementById("connectMessage").value.trim()
                    })
                });
                showToast("Collaboration request sent!", "success");
                closeConnectModal();
            } catch (err) {
                showToast(err.message, "error");
            } finally {
                btn.disabled = false;
            }
        });
    }
    document.getElementById("connectReceiverId").value = receiverId;
    document.getElementById("connectTargetLabel").textContent = `Invite ${receiverName} (@${receiverHandle}) to collaborate on Creatorly.`;
    document.getElementById("connectIdea").value = "";
    document.getElementById("connectMessage").value = "";
    backdrop.classList.add("show");
}

function closeConnectModal() {
    const b = document.getElementById("connectModalBackdrop");
    if (b) b.classList.remove("show");
}
