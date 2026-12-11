async function initAppShell(activeKey) {
    try {
        const auth = await apiRequest("/api/auth/me");
        if (!auth.profileCompleted && !window.location.pathname.endsWith("onboarding.html")) {
            window.location.href = "/onboarding.html";
            return null;
        }
        const profile = await apiRequest("/api/creators/me");
        const notifs = await apiRequest("/api/notifications");
        const unreadNotif = notifs.filter(n => !n.isRead).length;
        const convos = await apiRequest("/api/messages/conversations");
        const unreadMsg = convos.reduce((sum, c) => sum + (c.unreadCount || 0), 0);

        const sidebarEl = document.getElementById("appSidebar");
        if (sidebarEl) {
            sidebarEl.innerHTML = `
                <a href="/dashboard.html" class="brand-logo" style="margin-bottom:8px;">
                    <span class="brand-icon"><i class="fa-solid fa-sparkles"></i></span>
                    <span class="brand-text">Creatorly</span>
                </a>
                <div class="sidebar-profile">
                    <a href="/creator-profile.html?id=${profile.userId}">
                        <div class="avatar-ring">
                            <img src="${escapeHtml(profile.profilePicture)}" alt="${escapeHtml(profile.fullName)}" />
                        </div>
                    </a>
                    <div class="sidebar-name">${escapeHtml(profile.fullName)}</div>
                    <div class="sidebar-handle">@${escapeHtml(profile.username)} · ${escapeHtml(profile.location || 'India')}</div>
                    <div class="sidebar-stats">
                        <div class="sidebar-stat"><strong>${formatNumber(profile.postsCount)}</strong><span>Posts</span></div>
                        <div class="sidebar-stat"><strong>${formatNumber(profile.followerCount)}</strong><span>Followers</span></div>
                        <div class="sidebar-stat"><strong>${formatNumber(profile.followingCount)}</strong><span>Following</span></div>
                    </div>
                    <div class="sidebar-bio">${escapeHtml(profile.bio || 'Content creator on Creatorly.')}</div>
                    <div class="sidebar-highlights">
                        <div class="mini-highlight"><span class="circle"><i class="fa-solid fa-film"></i></span><span>Reels</span></div>
                        <div class="mini-highlight"><span class="circle"><i class="fa-solid fa-handshake"></i></span><span>Collabs</span></div>
                        <div class="mini-highlight"><span class="circle"><i class="fa-solid fa-star"></i></span><span>${escapeHtml((profile.primaryNiche || 'Niche').split(' ')[0])}</span></div>
                    </div>
                </div>
                <nav class="sidebar-nav">
                    <a href="/dashboard.html" class="nav-item ${activeKey==='home'?'active':''}"><i class="fa-solid fa-house"></i> Home</a>
                    <a href="/discover.html?tab=explore" class="nav-item ${activeKey==='explore'?'active':''}"><i class="fa-regular fa-compass"></i> Explore</a>
                    <a href="/discover.html" class="nav-item ${activeKey==='discover'?'active':''}"><i class="fa-solid fa-users-viewfinder"></i> Discover Creators</a>
                    <a href="/collaborations.html" class="nav-item ${activeKey==='collaborations'?'active':''}"><i class="fa-solid fa-handshake"></i> Collaborations</a>
                    <a href="/messages.html" class="nav-item ${activeKey==='messages'?'active':''}">
                        <i class="fa-regular fa-paper-plane"></i> Messages
                        ${unreadMsg > 0 ? `<span class="nav-badge">${unreadMsg}</span>` : ''}
                    </a>
                    <a href="/notifications.html" class="nav-item ${activeKey==='notifications'?'active':''}">
                        <i class="fa-regular fa-bell"></i> Notifications
                        ${unreadNotif > 0 ? `<span class="nav-badge">${unreadNotif}</span>` : ''}
                    </a>
                    <a href="/creator-profile.html?id=${profile.userId}" class="nav-item ${activeKey==='profile'?'active':''}"><i class="fa-regular fa-user"></i> My Profile</a>
                    <a href="/settings.html" class="nav-item ${activeKey==='settings'?'active':''}"><i class="fa-solid fa-gear"></i> Settings</a>
                    <button class="nav-item nav-logout" onclick="handleLogout()"><i class="fa-solid fa-arrow-right-from-bracket"></i> Logout</button>
                </nav>
            `;
        }

        const topbarEl = document.getElementById("appTopbar");
        if (topbarEl) {
            topbarEl.innerHTML = `
                <form class="search-box" onsubmit="handleTopSearch(event)">
                    <i class="fa-solid fa-magnifying-glass"></i>
                    <input type="text" id="globalSearchInput" placeholder="Search creators by name, niche, city..." />
                </form>
                <div class="topbar-actions">
                    <a href="/notifications.html" class="icon-btn" title="Notifications">
                        <i class="fa-regular fa-bell"></i>
                        ${unreadNotif > 0 ? `<span class="dot-badge">${unreadNotif}</span>` : ''}
                    </a>
                    <a href="/messages.html" class="icon-btn" title="Messages">
                        <i class="fa-regular fa-paper-plane"></i>
                        ${unreadMsg > 0 ? `<span class="dot-badge">${unreadMsg}</span>` : ''}
                    </a>
                    <a href="/creator-profile.html?id=${profile.userId}" title="My Profile">
                        <img class="topbar-avatar" src="${escapeHtml(profile.profilePicture)}" alt="Profile" />
                    </a>
                    <a href="/discover.html" class="btn-gradient btn-sm">
                        <i class="fa-solid fa-plus"></i> Find Collaborators
                    </a>
                </div>
            `;
        }

        let mobileNav = document.getElementById("mobileNav");
        if (!mobileNav) {
            mobileNav = document.createElement("nav");
            mobileNav.id = "mobileNav";
            mobileNav.className = "mobile-nav";
            document.body.appendChild(mobileNav);
        }
        mobileNav.innerHTML = `
            <a href="/dashboard.html" class="${activeKey==='home'?'active':''}"><i class="fa-solid fa-house"></i><span>Home</span></a>
            <a href="/discover.html" class="${activeKey==='discover'?'active':''}"><i class="fa-solid fa-magnifying-glass"></i><span>Discover</span></a>
            <a href="/collaborations.html" class="${activeKey==='collaborations'?'active':''}"><i class="fa-solid fa-handshake"></i><span>Collabs</span></a>
            <a href="/messages.html" class="${activeKey==='messages'?'active':''}"><i class="fa-regular fa-paper-plane"></i><span>Chat</span></a>
            <a href="/creator-profile.html?id=${profile.userId}" class="${activeKey==='profile'?'active':''}"><i class="fa-regular fa-user"></i><span>Profile</span></a>
        `;

        return profile;
    } catch (err) {
        window.location.href = "/login.html";
        return null;
    }
}

function handleTopSearch(e) {
    e.preventDefault();
    const q = document.getElementById("globalSearchInput").value.trim();
    window.location.href = "/discover.html" + (q ? "?q=" + encodeURIComponent(q) : "");
}

async function handleLogout() {
    try {
        await apiRequest("/api/auth/logout", { method: "POST" });
    } catch (_) {}
    window.location.href = "/login.html";
}
