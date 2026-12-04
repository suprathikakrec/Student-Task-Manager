// ============================================================
// auth.js — Handles Login & Register forms on index.html
// ============================================================

const authHeading = document.getElementById("authHeading");
const authSubheading = document.getElementById("authSubheading");
const authMessage = document.getElementById("authMessage");
const loginForm = document.getElementById("loginForm");
const registerForm = document.getElementById("registerForm");
const switchPrompt = document.getElementById("switchPrompt");
const switchModeBtn = document.getElementById("switchModeBtn");

let isRegisterMode = false;

// Redirect immediately to My Tasks if the student already has an active session
fetch("/api/auth/me")
    .then((res) => {
        if (res.ok) {
            window.location.href = "tasks.html";
        }
    })
    .catch(() => {
        // Ignore network errors while checking initial session
    });

// Toggle between Login and Create Account modes
switchModeBtn.addEventListener("click", () => {
    isRegisterMode = !isRegisterMode;
    clearMessage();

    if (isRegisterMode) {
        authHeading.textContent = "Create your account";
        authSubheading.textContent = "Join TaskFlow to stay on top of your coursework.";
        loginForm.classList.add("hidden");
        registerForm.classList.remove("hidden");
        switchPrompt.textContent = "Already have an account?";
        switchModeBtn.textContent = "Log in";
    } else {
        authHeading.textContent = "Welcome back";
        authSubheading.textContent = "Sign in to view and organize your college tasks.";
        registerForm.classList.add("hidden");
        loginForm.classList.remove("hidden");
        switchPrompt.textContent = "New student?";
        switchModeBtn.textContent = "Create an account";
    }
});

// Handle Login submission
loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    clearMessage();

    const email = document.getElementById("loginEmail").value.trim();
    const password = document.getElementById("loginPassword").value;

    if (!email || !password) {
        showMessage("Please enter both your email and password.");
        return;
    }

    await submitAuth("/api/auth/login", { email, password });
});

// Handle Register submission
registerForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    clearMessage();

    const name = document.getElementById("registerName").value.trim();
    const email = document.getElementById("registerEmail").value.trim();
    const password = document.getElementById("registerPassword").value;

    if (!name || !email || password.length < 6) {
        showMessage("Please enter your name, email, and a password of at least 6 characters.");
        return;
    }

    await submitAuth("/api/auth/register", { name, email, password });
});

async function submitAuth(url, payload) {
    try {
        const response = await fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        const data = await response.json();

        if (!response.ok) {
            showMessage(data.error || "Authentication failed. Please try again.");
            return;
        }

        window.location.href = "tasks.html";
    } catch (error) {
        showMessage("Could not reach the TaskFlow server. Make sure the backend is running.");
    }
}

function showMessage(text) {
    authMessage.textContent = text;
    authMessage.classList.remove("hidden");
}

function clearMessage() {
    authMessage.textContent = "";
    authMessage.classList.add("hidden");
}
