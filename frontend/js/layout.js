// Shared by every page after login: builds the sidebar and checks you are logged in.
// To add a page to the menu in a later phase, add one line to NAV_ITEMS.
const NAV_ITEMS = [
    { key: "home", label: "Home", href: "dashboard.html" },
    { key: "tutorials", label: "Tutorials", href: "tutorials.html" },
    { key: "questions", label: "Ask a Question", href: "questions.html" },
    { key: "community", label: "Community", href: "community.html" },
    { key: "profile", label: "My Profile", href: "profile.html" }
];

async function initPage(activeKey) {
    let user;
    try {
        user = await api("/api/users/me");
    } catch (error) {
        window.location.href = "login.html";   // not logged in
        return null;
    }

    const links = NAV_ITEMS.map(item =>
        `<a class="nav-link ${item.key === activeKey ? "active" : ""}" href="${item.href}">${item.label}</a>`
    ).join("");

    document.getElementById("sidebar").innerHTML =
        `<a href="index.html" class="brand d-block mb-4">FixItTogether</a>
         ${links}
         <a class="nav-link" href="#" id="logoutLink">Logout</a>
         <div class="d-flex align-items-center gap-2 mt-4 px-3">
             ${avatarHtml(user.fullName, user.profileImagePath, true)}
             <div class="small text-secondary">Logged in as<br><strong>${esc(user.fullName)}</strong></div>
         </div>`;

    document.getElementById("logoutLink").addEventListener("click", async (event) => {
        event.preventDefault();
        await api("/api/auth/logout", { method: "POST" });
        window.location.href = "login.html";
    });

    return user;
}

function difficultyBadge(difficulty) {
    const isBeginner = difficulty === "BEGINNER";
    return `<span class="badge ${isBeginner ? "bg-success" : "bg-warning text-dark"}">${isBeginner ? "Beginner" : "Intermediate"}</span>`;
}

function formatDate(isoText) {
    return new Date(isoText).toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });
}

// "Chauhan Kajal" -> "CK" (used for round avatars)
function initials(name) {
    return String(name || "?").trim().split(/\s+/).slice(0, 2).map(w => w[0].toUpperCase()).join("");
}

// A round avatar: the user's picture if they have one, otherwise their initials
function avatarHtml(name, imagePath, small) {
    const inside = imagePath ? `<img src="${esc(imagePath)}" alt="">` : esc(initials(name));
    return `<div class="avatar ${small ? "avatar-sm" : ""}">${inside}</div>`;
}
