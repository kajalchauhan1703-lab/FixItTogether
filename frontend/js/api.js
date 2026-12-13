// A small helper used by every page to talk to the Java backend.
// It sends JSON, reads JSON, and turns errors into a readable message.
async function api(url, options = {}) {
    const response = await fetch(url, {
        headers: { "Content-Type": "application/json" },
        ...options
    });

    let data = null;
    try { data = await response.json(); } catch (e) { /* empty reply */ }

    if (!response.ok) {
        const error = new Error((data && data.message) || "Something went wrong");
        error.status = response.status;
        throw error;
    }
    return data;
}

// Makes text safe before putting it into HTML (stops people injecting scripts)
function esc(text) {
    return String(text ?? "").replace(/[&<>"']/g, c =>
        ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

// Uploads one image to the backend and returns its path, e.g. "/uploads/abc.png".
// The backend checks the file again, but we also check here to give a quick message.
async function uploadImage(file) {
    if (!["image/jpeg", "image/png", "image/webp"].includes(file.type)) {
        throw new Error("Only JPG, PNG or WebP images are allowed");
    }
    if (file.size > 2 * 1024 * 1024) {
        throw new Error("Image is too large (maximum 2 MB)");
    }

    const form = new FormData();
    form.append("file", file);

    // No Content-Type header here: the browser sets it for file uploads
    const response = await fetch("/api/uploads", { method: "POST", body: form });

    let data = null;
    try { data = await response.json(); } catch (e) { /* empty reply */ }
    if (!response.ok) {
        throw new Error((data && data.message) || "Upload failed");
    }
    return data.path;
}
