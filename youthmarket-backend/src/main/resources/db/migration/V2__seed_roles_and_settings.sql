-- Seed default roles (Admin cannot be registered publicly)
INSERT INTO roles (name, description) VALUES
    ('CUSTOMER', 'Marketplace customer who can browse, purchase, and track orders'),
    ('SELLER', 'Approved vendor who can manage a store, products, and deliveries'),
    ('DELIVERY_PERSON', 'Delivery personnel assigned by sellers to fulfill orders'),
    ('ADMIN', 'Platform administrator with full marketplace control')
ON CONFLICT (name) DO NOTHING;

-- Seed default platform settings
INSERT INTO platform_settings (setting_key, setting_value, description) VALUES
    ('commission_rate', '0.02', 'Platform commission rate (2% = 0.02)'),
    ('commission_basis', 'PRODUCT_SUBTOTAL_ONLY', 'Commission calculation basis: PRODUCT_SUBTOTAL_ONLY or INCLUDING_DELIVERY'),
    ('default_currency', 'ETB', 'Default marketplace currency'),
    ('platform_name', 'YouthMarket', 'Marketplace display name')
ON CONFLICT (setting_key) DO NOTHING;
