(() => {
  if (document.getElementById("shop-chatbot")) return;

  const stylesheet = document.createElement("link");
  stylesheet.rel = "stylesheet";
  stylesheet.href = "../css/Chatbot.css";
  document.head.appendChild(stylesheet);

  const root = document.createElement("div");
  root.id = "shop-chatbot";
  root.className = "shop-chatbot";
  root.innerHTML = `
    <section class="shop-chatbot-panel" aria-label="Chatbot tư vấn sản phẩm" hidden>
      <header class="shop-chatbot-header">
        <span class="shop-chatbot-avatar" aria-hidden="true"><i class="fa-solid fa-wand-magic-sparkles"></i></span>
        <div><strong>Tr\u1ee3 l\u00fd VanThanhShop</strong><small>Tr\u00f2 chuy\u1ec7n c\u00f9ng AI</small></div>
        <button type="button" class="shop-chatbot-close" aria-label="Đóng chatbot">×</button>
      </header>
      <div class="shop-chatbot-messages" aria-live="polite"></div>
      <div class="shop-chatbot-suggestions">
        <button type="button">G\u1ee3i \u00fd c\u00e1ch ch\u1ecdn \u0111i\u1ec7n tho\u1ea1i</button>
        <button type="button">So s\u00e1nh Android v\u00e0 iPhone</button>
        <button type="button">T\u01b0 v\u1ea5n ng\u00e2n s\u00e1ch mua m\u00e1y</button>
      </div>
      <form class="shop-chatbot-form">
        <input maxlength="1200" placeholder="Ví dụ: iPhone dưới 20 triệu…" aria-label="Tin nhắn cho chatbot" />
        <button type="submit" aria-label="Gửi tin nhắn"><i class="fa-solid fa-arrow-up"></i></button>
      </form>
      <small class="shop-chatbot-footnote">Tr\u00f2 chuy\u1ec7n v\u00e0 t\u01b0 v\u1ea5n chung.</small>
    </section>
    <button type="button" class="shop-chatbot-launcher" aria-label="Mở trợ lý tư vấn" aria-expanded="false">
      <i class="fa-solid fa-comments" aria-hidden="true"></i><span>Tư vấn AI</span>
    </button>`;
  document.body.appendChild(root);

  const panel = root.querySelector(".shop-chatbot-panel");
  const launcher = root.querySelector(".shop-chatbot-launcher");
  const closeButton = root.querySelector(".shop-chatbot-close");
  const messagesElement = root.querySelector(".shop-chatbot-messages");
  const suggestions = root.querySelector(".shop-chatbot-suggestions");
  const form = root.querySelector(".shop-chatbot-form");
  const input = form.querySelector("input");
  const submitButton = form.querySelector("button");
  const messages = [{
    role: "assistant",
    content: "Ch\u00e0o b\u1ea1n! M\u00ecnh l\u00e0 tr\u1ee3 l\u00fd AI c\u1ee7a VanThanhShop. B\u1ea1n mu\u1ed1n tr\u00f2 chuy\u1ec7n v\u1ec1 \u0111i\u1ec1u g\u00ec?",
    products: [],
  }];
  let isSending = false;

  function formatMoney(value) {
    const amount = Number(value);
    return Number.isFinite(amount) ? `${amount.toLocaleString("vi-VN")} ₫` : "Liên hệ";
  }

  function renderProducts(products) {
    const list = document.createElement("div");
    list.className = "shop-chatbot-products";
    products.forEach((product) => {
      const link = document.createElement("a");
      link.className = "shop-chatbot-product";
      link.href = `Phone.html?id=${encodeURIComponent(product.productId)}`;

      const image = document.createElement("img");
      image.src = product.productImageThumbnail || "../images/1.png";
      image.alt = "";
      image.loading = "lazy";

      const details = document.createElement("span");
      const name = document.createElement("strong");
      name.textContent = product.productName || "Sản phẩm";
      const brand = document.createElement("small");
      brand.textContent = product.productBrand || "VanThanhShop";
      details.append(name, brand);

      const variants = Array.isArray(product.productVariantResponses) ? product.productVariantResponses : [];
      const lowestPrice = variants.reduce((lowest, variant) =>
        lowest === null || Number(variant.productPrice) < Number(lowest) ? variant.productPrice : lowest, null);
      if (lowestPrice !== null) {
        const price = document.createElement("b");
        price.textContent = formatMoney(lowestPrice);
        details.appendChild(price);
      }

      const arrow = document.createElement("i");
      arrow.className = "fa-solid fa-chevron-right";
      arrow.setAttribute("aria-hidden", "true");
      link.append(image, details, arrow);
      list.appendChild(link);
    });
    return list;
  }

  function renderMessage(message) {
    const article = document.createElement("article");
    article.className = `shop-chatbot-message is-${message.role}`;
    const text = document.createElement("p");
    text.textContent = message.content;
    article.appendChild(text);
    if (message.products?.length) article.appendChild(renderProducts(message.products));
    messagesElement.appendChild(article);
    messagesElement.scrollTop = messagesElement.scrollHeight;
  }

  function setOpen(open) {
    panel.hidden = !open;
    launcher.classList.toggle("is-open", open);
    launcher.setAttribute("aria-expanded", String(open));
    launcher.setAttribute("aria-label", open ? "Đóng trợ lý tư vấn" : "Mở trợ lý tư vấn");
    launcher.innerHTML = open
      ? '<i class="fa-solid fa-xmark" aria-hidden="true"></i>'
      : '<i class="fa-solid fa-comments" aria-hidden="true"></i><span>Tư vấn AI</span>';
    if (open) input.focus();
  }

  async function sendMessage(value) {
    const message = String(value || input.value).trim();
    if (!message || isSending) return;

    const history = messages.slice(1).slice(-8).map(({ role, content }) => ({ role, content }));
    const userMessage = { role: "user", content: message, products: [] };
    messages.push(userMessage);
    renderMessage(userMessage);
    input.value = "";
    isSending = true;
    submitButton.disabled = true;
    suggestions.hidden = true;
    const typing = document.createElement("div");
    typing.className = "shop-chatbot-typing";
    typing.textContent = "Đang trả lời…";
    typing.setAttribute("role", "status");
    messagesElement.appendChild(typing);
    messagesElement.scrollTop = messagesElement.scrollHeight;

    try {
      const response = await fetch("http://localhost:8888/api/chatbot/message", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ message, history }),
      });
      const payload = await response.json().catch(() => ({}));
      if (!response.ok) throw new Error(payload.message || `Chatbot lỗi HTTP ${response.status}.`);
      const assistantMessage = {
        role: "assistant",
        content: payload.reply || "Mình chưa tạo được câu trả lời. Bạn thử hỏi lại nhé.",
        products: Array.isArray(payload.products) ? payload.products : [],
      };
      messages.push(assistantMessage);
      renderMessage(assistantMessage);
    } catch (error) {
      const assistantMessage = {
        role: "assistant",
        content: error.message || "Chatbot đang gặp sự cố. Bạn thử lại sau nhé.",
        products: [],
      };
      messages.push(assistantMessage);
      renderMessage(assistantMessage);
    } finally {
      typing.remove();
      isSending = false;
      submitButton.disabled = false;
      input.focus();
    }
  }

  renderMessage(messages[0]);
  launcher.addEventListener("click", () => setOpen(panel.hidden));
  closeButton.addEventListener("click", () => setOpen(false));
  form.addEventListener("submit", (event) => {
    event.preventDefault();
    sendMessage();
  });
  suggestions.querySelectorAll("button").forEach((button) => {
    button.addEventListener("click", () => sendMessage(button.textContent));
  });
})();
