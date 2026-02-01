
package com.shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ConcurrentHashMap;

@SpringBootApplication
@RestController
@CrossOrigin(origins = "*")
public class ShoppingApplication {

    private static final AtomicLong productIdCounter = new AtomicLong(5);
    private static final List<Product> products = new ArrayList<>();

    public static void main(String[] args) {
        initializeProducts();
        SpringApplication.run(ShoppingApplication.class, args);
    }

    private static void initializeProducts() {
        if (products.isEmpty()) {
            products.add(new Product(1L, "Laptop", "Powerful laptop for work and gaming", 75000.0, "Computing", "💻"));
            products.add(new Product(2L, "Phone", "Latest smartphone with advanced features", 50000.0, "Electronics", "📱"));
            products.add(new Product(3L, "Headphones", "Noise cancelling wireless headphones", 8000.0, "Audio", "🎧"));
            products.add(new Product(4L, "Smart Watch", "Fitness tracking smartwatch", 12000.0, "Wearables", "⌚"));
            products.add(new Product(5L, "Wireless Mouse", "Ergonomic design with long battery life.", 399.0, "Accessories", "🖱️"));
            products.add(new Product(6L, "Gaming Keyboard", "Mechanical keyboard with RGB lighting.", 2999.0, "Accessories", "⌨️"));
        }
    }

    // ===============================
    // RESTful PRODUCT ENDPOINTS
    // ===============================

    @GetMapping("/api/products")
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(products);
    }

    @GetMapping("/api/products/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return products.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .map(product -> ResponseEntity.ok(product))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/api/products/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product updatedProduct) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(id)) {
                updatedProduct.setId(id);
                products.set(i, updatedProduct);
                return ResponseEntity.ok(updatedProduct);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/api/products")
    public ResponseEntity<Product> addProduct(@RequestBody Product product) {
        product.setId(productIdCounter.getAndIncrement());
        products.add(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    @DeleteMapping("/api/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        boolean removed = products.removeIf(p -> p.getId().equals(id));
        return removed ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // ===============================
    // RESTful CART ENDPOINTS
    // ===============================

    private static final ConcurrentHashMap<String, Cart> carts = new ConcurrentHashMap<>();

    @GetMapping("/api/cart/{sessionId}")
    public ResponseEntity<Cart> getCart(@PathVariable String sessionId) {
        Cart cart = carts.computeIfAbsent(sessionId, k -> new Cart());
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/api/cart/{sessionId}/items")
    public ResponseEntity<Cart> addToCart(@PathVariable String sessionId, @RequestBody CartItem item) {
        Cart cart = carts.computeIfAbsent(sessionId, k -> new Cart());
        cart.addItem(item);
        return ResponseEntity.ok(cart);
    }

    @PutMapping("/api/cart/{sessionId}/items/{productId}")
    public ResponseEntity<Cart> updateCartItem(@PathVariable String sessionId, @PathVariable Long productId,
            @RequestBody CartItem item) {
        Cart cart = carts.get(sessionId);
        if (cart == null) {
            return ResponseEntity.notFound().build();
        }
        cart.updateItem(productId, item.getQuantity());
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/api/cart/{sessionId}/items/{productId}")
    public ResponseEntity<Cart> removeFromCart(@PathVariable String sessionId, @PathVariable Long productId) {
        Cart cart = carts.get(sessionId);
        if (cart == null) {
            return ResponseEntity.notFound().build();
        }
        cart.removeItem(productId);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/api/cart/{sessionId}")
    public ResponseEntity<Void> clearCart(@PathVariable String sessionId) {
        carts.remove(sessionId);
        return ResponseEntity.noContent().build();
    }

    // ===============================
    // RESTful ORDER ENDPOINTS
    // ===============================

    private static final AtomicLong orderIdCounter = new AtomicLong(1);
    private static final List<Order> orders = Collections.synchronizedList(new ArrayList<>());

    @PostMapping("/api/orders")
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        order.setId(orderIdCounter.getAndIncrement());
        order.setOrderDate(java.time.LocalDateTime.now());
        order.setStatus("PENDING");
        orders.add(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping("/api/orders")
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/api/orders/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return orders.stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .map(order -> ResponseEntity.ok(order))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/api/orders/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(@PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate) {
        for (Order order : orders) {
            if (order.getId().equals(id)) {
                order.setStatus(statusUpdate.get("status"));
                return ResponseEntity.ok(order);
            }
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/")

    public String home() {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8" />
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Modern Shopping Store</title>
                    <script src="https://unpkg.com/react@18/umd/react.development.js"></script>
                    <script src="https://unpkg.com/react-dom@18/umd/react-dom.development.js"></script>
                    <script src="https://unpkg.com/axios/dist/axios.min.js"></script>
                    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
                    <style>
                        :root {
                            --brand: #2563eb;
                            --text-dark: #1e293b;
                            --text-light: #64748b;
                            --bg-body: #f1f5f9;
                            --white: #ffffff;
                        }

                        body {
                            margin: 0;
                            font-family: 'Inter', sans-serif;
                            background-color: var(--bg-body);
                            color: var(--text-dark);
                        }

                        /* --- Header --- */
                        .header {
                            background: var(--white);
                            padding: 1rem 5%;
                            display: flex;
                            justify-content: space-between;
                            align-items: center;
                            border-bottom: 1px solid #e2e8f0;
                            position: sticky;
                            top: 0;
                            z-index: 50;
                        }

                        .logo {
                            font-size: 1.5rem;
                            font-weight: 700;
                            letter-spacing: -0.5px;
                            color: var(--brand);
                        }

                        .cart-trigger {
                            position: relative;
                            background: transparent;
                            border: 1px solid #e2e8f0;
                            padding: 8px 16px;
                            border-radius: 8px;
                            cursor: pointer;
                            font-weight: 500;
                            transition: all 0.2s;
                        }

                        .cart-trigger:hover {
                            background: #f8fafc;
                        }

                        .cart-count {
                            background: var(--brand);
                            color: white;
                            font-size: 11px;
                            padding: 2px 6px;
                            border-radius: 10px;
                            margin-left: 8px;
                        }

                        /* --- Grid & Cards --- */
                        .container {
                            max-width: 1200px;
                            margin: 40px auto;
                            padding: 0 20px;
                        }

                        .products-grid {
                            display: grid;
                            grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
                            gap: 32px;
                        }

                        .product-card {
                            background: var(--white);
                            border-radius: 16px;
                            overflow: hidden;
                            border: 1px solid #f1f5f9;
                            transition: transform 0.3s ease, box-shadow 0.3s ease;
                        }

                        .product-card:hover {
                            transform: translateY(-5px);
                            box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.05);
                        }

                        .product-img-box {
                            height: 220px;
                            background: #f8fafc;
                            display: flex;
                            align-items: center;
                            justify-content: center;
                            font-size: 50px; /* Placeholder for actual images */
                        }

                        .product-info {
                            padding: 20px;
                        }

                        .product-category {
                            font-size: 12px;
                            text-transform: uppercase;
                            color: var(--text-light);
                            font-weight: 600;
                            margin-bottom: 8px;
                        }

                        .product-title {
                            font-size: 18px;
                            font-weight: 600;
                            margin: 0 0 8px 0;
                        }

                        .product-desc {
                            font-size: 14px;
                            color: var(--text-light);
                            line-height: 1.5;
                            margin-bottom: 20px;
                        }

                        .product-footer {
                            display: flex;
                            justify-content: space-between;
                            align-items: center;
                        }

                        .product-price {
                            font-size: 20px;
                            font-weight: 700;
                        }

                        .add-btn {
                            background: var(--brand);
                            color: white;
                            border: none;
                            padding: 10px 18px;
                            border-radius: 8px;
                            font-weight: 600;
                            cursor: pointer;
                            transition: opacity 0.2s;
                        }

                        .add-btn:hover {
                            opacity: 0.9;
                        }

                        /* --- Cart Panel --- */
                        .cart-panel {
                            position: fixed;
                            right: 0;
                            top: 0;
                            width: 400px;
                            height: 100vh;
                            background: var(--white);
                            box-shadow: -10px 0 50px rgba(0,0,0,0.1);
                            z-index: 100;
                            transform: translateX(100%);
                            transition: transform 0.3s ease-in-out;
                            display: flex;
                            flex-direction: column;
                        }

                        .cart-panel.open { transform: translateX(0); }

                        .cart-header {
                            padding: 24px;
                            border-bottom: 1px solid #f1f5f9;
                            display: flex;
                            justify-content: space-between;
                            align-items: center;
                        }

                        .cart-content {
                            flex: 1;
                            padding: 24px;
                            overflow-y: auto;
                        }

                        .cart-footer {
                            padding: 24px;
                            border-top: 1px solid #f1f5f9;
                        }

                        .overlay {
                            position: fixed;
                            inset: 0;
                            background: rgba(0,0,0,0.2);
                            backdrop-filter: blur(4px);
                            display: none;
                            z-index: 80;
                        }
                        .overlay.show { display: block; }
                    </style>
                </head>
                <body>
                <div id="root"></div>

                <script>
                const e = React.createElement;

                function App() {
                    const [products, setProducts] = React.useState([]);
                    const [cart, setCart] = React.useState([]);
                    const [isOpen, setIsOpen] = React.useState(false);

                    // React.useEffect(() => {
                    //     // Simulating API call
                    //     setProducts([
                    //         { id: 1, name: 'Premium Laptop', category: 'Computing', price: 75000, icon: '💻', desc: 'Powerful processing for work and gaming.' },
                    //         { id: 2, name: 'Smart Phone Pro', category: 'Mobile', price: 50000, icon: '📱', desc: 'OLED display with advanced camera system.' },
                    //         { id: 3, name: 'Noise Cancelling Hub', category: 'Audio', price: 8000, icon: '🎧', desc: 'Immersive sound with 30-hour battery life.' },
                    //         { id: 4, name: 'Elite Timepiece', category: 'Accessories', price: 12000, icon: '⌚', desc: 'Water resistant classic minimalist design.' },
                    //          {id: 5, name: 'Wireless Mouse', category: 'Accessories', price: 399, icon: '🖱️', desc: 'Ergonomic design with long battery life.'},
                    //     ]);
                    // }, []);
                    React.useEffect(() => {
                    fetchProducts();
                }, []);
                function fetchProducts() {
                    axios.get('/api/products')   // 🔥 CALLS YOUR BACKEND
                        .then(res => {
                            const formatted = res.data.map(p => ({
                                id: p.id,
                                name: p.name,
                                desc: p.description,
                                price: p.price,
                                category: p.category,
                                icon: p.icon
                            }));
                            setProducts(formatted);
                        })
                        .catch(err => console.error("Error loading products:", err));
                }


                    const addToCart = (p) => setCart([...cart, p]);
                    const total = cart.reduce((acc, curr) => acc + curr.price, 0);

                    return e('div', null,
                        // Header
                        e('header', { className: 'header' }, [
                            e('div', { className: 'logo' }, 'Shopify'),
                            e('button', { className: 'cart-trigger', onClick: () => setIsOpen(true) }, [
                                'Cart 🛒',
                                e('span', { className: 'cart-count' }, cart.length)
                            ])
                        ]),

                        // Main Content
                        e('main', { className: 'container' }, [
                            e('div', { className: 'products-grid' },
                                products.map(p => e('div', { key: p.id, className: 'product-card' }, [
                                    e('div', { className: 'product-img-box' }, p.icon),
                                    e('div', { className: 'product-info' }, [
                                        e('div', { className: 'product-category' }, p.category),
                                        e('h3', { className: 'product-title' }, p.name),
                                        e('p', { className: 'product-desc' }, p.desc),
                                        e('div', { className: 'product-footer' }, [
                                            e('span', { className: 'product-price' }, '₹' + p.price.toLocaleString()),
                                            e('button', { className: 'add-btn', onClick: () => addToCart(p) }, 'Add to Cart')
                                        ])
                                    ])
                                ]))
                            )
                        ]),

                        // Overlay & Side Panel
                        e('div', { className: `overlay ${isOpen ? 'show' : ''}`, onClick: () => setIsOpen(false) }),
                        e('aside', { className: `cart-panel ${isOpen ? 'open' : ''}` }, [
                            e('div', { className: 'cart-header' }, [
                                e('h2', { style: { margin: 0, fontSize: '20px' } }, 'Your Bag'),
                                e('button', { onClick: () => setIsOpen(false), style: { border: 'none', background: 'none', cursor: 'pointer', fontSize: '20px' } }, '✕')
                            ]),
                            e('div', { className: 'cart-content' },
                                cart.length === 0 ? 'Your bag is empty' : cart.map((item, idx) =>
                                    e('div', { key: idx, style: { marginBottom: '15px', borderBottom: '1px solid #f1f5f9', paddingBottom: '10px' } }, [
                                        e('div', { style: { fontWeight: '600' } }, item.name),
                                        e('div', { style: { color: '#64748b' } }, '₹' + item.price.toLocaleString())
                                    ])
                                )
                            ),
                            e('div', { className: 'cart-footer' }, [
                                e('div', { style: { display: 'flex', justifyContent: 'space-between', marginBottom: '20px', fontWeight: '700', fontSize: '18px' } }, [
                                    'Total', '₹' + total.toLocaleString()
                                ]),
                                e('button', { style: { width: '100%', padding: '15px', background: '#1e293b', color: 'white', border: 'none', borderRadius: '8px', fontWeight: '600', cursor: 'pointer' },onClick: () => {
                        alert('🎉 Payment Successful! Your order has been placed.');
                        setCart([]); // This clears the cart after successful payment
                        setIsOpen(false); // This closes the cart panel
                    } }, 'Checkout Now')
                            ])
                        ])
                    );
                }

                ReactDOM.createRoot(document.getElementById('root')).render(e(App));
                </script>
                </body>
                </html>
                """;
    }
    
    static class Product {
        private Long id;
        private String name;
        private String description;
        private double price;
        private String category;
        private String icon;

        public Product() {
        }

        public Product(Long id, String name, String description, double price, String category, String icon) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.price = price;
            this.category = category;
            this.icon = icon;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }
        public String getCategory() {
            return category;
        }
        public void setCategory(String category) {
            this.category = category;
        }
        public String getIcon() {
            return icon;
        }
        public void setIcon(String icon) {
            this.icon = icon;
        }
    }

    static class Cart {
        private List<CartItem> items = new ArrayList<>();
        private double total = 0.0;

        public List<CartItem> getItems() {
            return items;
        }

        public void setItems(List<CartItem> items) {
            this.items = items;
            calculateTotal();
        }

        public double getTotal() {
            return total;
        }

        public void setTotal(double total) {
            this.total = total;
        }

        public void addItem(CartItem item) {
            boolean found = false;
            for (CartItem existing : items) {
                if (existing.getProductId().equals(item.getProductId())) {
                    existing.setQuantity(existing.getQuantity() + item.getQuantity());
                    found = true;
                    break;
                }
            }
            if (!found) {
                items.add(item);
            }
            calculateTotal();
        }

        public void updateItem(Long productId, int quantity) {
            for (CartItem item : items) {
                if (item.getProductId().equals(productId)) {
                    if (quantity <= 0) {
                        items.remove(item);
                    } else {
                        item.setQuantity(quantity);
                    }
                    calculateTotal();
                    return;
                }
            }
        }

        public void removeItem(Long productId) {
            items.removeIf(item -> item.getProductId().equals(productId));
            calculateTotal();
        }

        private void calculateTotal() {
            total = items.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
        }
    }

    static class CartItem {
        private Long productId;
        private String name;
        private String description;
        private double price;
        private int quantity;

        public CartItem() {
        }

        public CartItem(Long productId, String name, String description, double price, int quantity) {
            this.productId = productId;
            this.name = name;
            this.description = description;
            this.price = price;
            this.quantity = quantity;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }

    static class Order {
        private Long id;
        private String customerName;
        private String customerEmail;
        private String customerAddress;
        private List<CartItem> items;
        private double totalAmount;
        private java.time.LocalDateTime orderDate;
        private String status;

        public Order() {
        }

        public Order(String customerName, String customerEmail, String customerAddress, List<CartItem> items,
                double totalAmount) {
            this.customerName = customerName;
            this.customerEmail = customerEmail;
            this.customerAddress = customerAddress;
            this.items = items;
            this.totalAmount = totalAmount;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public String getCustomerEmail() {
            return customerEmail;
        }

        public void setCustomerEmail(String customerEmail) {
            this.customerEmail = customerEmail;
        }

        public String getCustomerAddress() {
            return customerAddress;
        }

        public void setCustomerAddress(String customerAddress) {
            this.customerAddress = customerAddress;
        }

        public List<CartItem> getItems() {
            return items;
        }

        public void setItems(List<CartItem> items) {
            this.items = items;
        }

        public double getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(double totalAmount) {
            this.totalAmount = totalAmount;
        }

        public java.time.LocalDateTime getOrderDate() {
            return orderDate;
        }

        public void setOrderDate(java.time.LocalDateTime orderDate) {
            this.orderDate = orderDate;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
