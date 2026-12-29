
document.addEventListener("DOMContentLoaded", () => {
  const token = localStorage.getItem("token");
  const usernameStored = localStorage.getItem("username");

  if (token && usernameStored) {
    const loginButton = document.getElementById("login_button");

    if (loginButton) {
      loginButton.classList.add("is-authenticated");

      const accountLabel = loginButton.querySelector(".account-label");
      if (accountLabel) {
        accountLabel.textContent = usernameStored;
      }

      const loginLink = loginButton.querySelector('.accout-menu-two a[href="LoginClient.html"]');
      const loginMenuItem = loginLink?.closest("li");
      if (loginMenuItem) {
        loginMenuItem.hidden = true;
      }
    }
  }

  if (!document.querySelector("script[data-chatbot-widget]")) {
    const chatbotScript = document.createElement("script");
    chatbotScript.src = "../javaScript/Chatbot.js";
    chatbotScript.dataset.chatbotWidget = "true";
    document.body.appendChild(chatbotScript);
  }
});



function logout(){
  const token = localStorage.getItem("token");

  // End the browser session even if the token expired or the backend is unavailable.
  localStorage.removeItem("token");
  localStorage.removeItem("userId");
  localStorage.removeItem("username");

  if (token) {
    fetch("http://localhost:8888/api/users/auth/logout", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ token })
    }).then(response => {
      if (!response.ok) console.warn("Server token revocation failed:", response.status);
    }).catch(error => {
      console.warn("Logout service is unavailable:", error);
    });
  }

  window.location.replace("LoginClient.html");
}
