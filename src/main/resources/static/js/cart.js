// ==========================================
// RETAILCONNECT - SHOPPING CART
// ==========================================

function getCart() {
    try {
        return JSON.parse(localStorage.getItem("retailCart")) || [];
    } catch (error) {
        console.error("Unable to read the shopping cart:", error);
        return [];
    }
}

function saveCart(cart) {
    localStorage.setItem("retailCart", JSON.stringify(cart));
    updateCartCount();
}

function addToCart(id, name, price) {
    const cart = getCart();
    const productId = String(id);
    const existingProduct = cart.find(item => String(item.id) === productId);

    if (existingProduct) {
        existingProduct.quantity++;
    } else {
        cart.push({
            id: productId,
            name: name,
            price: Number(price),
            quantity: 1
        });
    }

    saveCart(cart);
    alert(name + " added to cart!");
}

function updateCartCount() {
    const count = getCart().reduce(
        (total, item) => total + Number(item.quantity || 0), 0
    );

    document.querySelectorAll(".cart-count").forEach(element => {
        element.textContent = count;
    });
}

function removeFromCart(id) {
    const cart = getCart().filter(item => String(item.id) !== String(id));
    saveCart(cart);
    displayCart();
}

function changeCartQuantity(id, change) {
    const cart = getCart();
    const item = cart.find(product => String(product.id) === String(id));

    if (!item) {
        return;
    }

    item.quantity = Number(item.quantity) + change;

    if (item.quantity <= 0) {
        removeFromCart(id);
        return;
    }

    saveCart(cart);
    displayCart();
}

function displayCart() {
    const cart = getCart();
    const container = document.getElementById("cartItems");
    const totalElement = document.getElementById("cartTotal");
    const checkoutButton = document.getElementById("checkoutButton");

    if (!container || !totalElement) {
        return;
    }

    container.replaceChildren();

    let total = 0;

    if (cart.length === 0) {
        const emptyMessage = document.createElement("div");
        emptyMessage.className = "alert alert-info";
        emptyMessage.textContent = "Your cart is empty. Browse products to add items.";
        container.appendChild(emptyMessage);

        if (checkoutButton) {
            checkoutButton.disabled = true;
        }
    } else {
        if (checkoutButton) {
            checkoutButton.disabled = false;
        }

        cart.forEach(item => {
            const price = Number(item.price);
            const quantity = Number(item.quantity);
            const subtotal = price * quantity;

            total += subtotal;

            const card = document.createElement("div");
            card.className = "cart-item";

            const heading = document.createElement("h5");
            heading.textContent = item.name;

            const details = document.createElement("p");
            details.textContent =
                "₹" + price.toFixed(2) +
                " × " + quantity +
                " = ₹" + subtotal.toFixed(2);

            const quantityControls = document.createElement("div");
            quantityControls.className = "d-flex align-items-center gap-2";

            const decreaseButton = document.createElement("button");
            decreaseButton.type = "button";
            decreaseButton.className = "btn btn-sm btn-outline-secondary";
            decreaseButton.textContent = "−";
            decreaseButton.setAttribute("aria-label", "Decrease quantity");
            decreaseButton.addEventListener("click", () => {
                changeCartQuantity(item.id, -1);
            });

            const quantityLabel = document.createElement("span");
            quantityLabel.textContent = "Quantity: " + quantity;

            const increaseButton = document.createElement("button");
            increaseButton.type = "button";
            increaseButton.className = "btn btn-sm btn-outline-secondary";
            increaseButton.textContent = "+";
            increaseButton.setAttribute("aria-label", "Increase quantity");
            increaseButton.addEventListener("click", () => {
                changeCartQuantity(item.id, 1);
            });

            const removeButton = document.createElement("button");
            removeButton.type = "button";
            removeButton.className = "btn btn-sm btn-outline-danger ms-2";
            removeButton.textContent = "Remove";
            removeButton.addEventListener("click", () => {
                removeFromCart(item.id);
            });

            quantityControls.append(
                decreaseButton,
                quantityLabel,
                increaseButton,
                removeButton
            );

            card.append(heading, details, quantityControls);
            container.appendChild(card);
        });
    }

    totalElement.textContent = "₹" + total.toFixed(2);
}

function prepareCheckoutForm() {
    const form = document.getElementById("checkoutForm");

    if (!form) {
        return;
    }

    form.addEventListener("submit", function(event) {
        const cart = getCart();
        const address = document.getElementById("deliveryAddress");
        const hiddenContainer = document.getElementById("checkoutItems");

        if (cart.length === 0) {
            event.preventDefault();
            alert("Your cart is empty. Please add products before checkout.");
            return;
        }

        if (!address || !address.value.trim()) {
            event.preventDefault();
            alert("Please enter your delivery address.");
            return;
        }

        hiddenContainer.replaceChildren();

        cart.forEach((item, index) => {
            const productIdInput = document.createElement("input");
            productIdInput.type = "hidden";
            productIdInput.name = `items[${index}].productId`;
            productIdInput.value = item.id;

            const quantityInput = document.createElement("input");
            quantityInput.type = "hidden";
            quantityInput.name = `items[${index}].quantity`;
            quantityInput.value = item.quantity;

            hiddenContainer.append(productIdInput, quantityInput);
        });

        const button = document.getElementById("checkoutButton");
        if (button) {
            button.disabled = true;
            button.textContent = "Placing Order...";
        }
    });
}

document.addEventListener("DOMContentLoaded", function() {
    updateCartCount();

    // Product search
    const searchInput = document.getElementById("productSearch");

    if (searchInput) {
        searchInput.addEventListener("input", function() {
            const searchValue = this.value.toLowerCase();
            const productCards = document.querySelectorAll(".product-card");

            productCards.forEach(card => {
                const productName = (card.dataset.name || "").toLowerCase();
                card.style.display =
                    productName.includes(searchValue) ? "" : "none";
            });

            const visibleProducts = Array.from(productCards)
                .some(card => card.style.display !== "none");

            const noResults = document.getElementById("noSearchResults");

            if (noResults) {
                noResults.style.display =
                    visibleProducts ? "none" : "block";
            }
        });
    }

    // Add to cart buttons
    document.querySelectorAll(".add-cart-btn").forEach(button => {
        button.addEventListener("click", function() {
            addToCart(
                this.dataset.id,
                this.dataset.name,
                this.dataset.price
            );
        });
    });

    displayCart();
    prepareCheckoutForm();
});
