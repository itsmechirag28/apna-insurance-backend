-- ============================================================================
-- APNA INSURANCE - FINAL POSTGRESQL SCHEMA (LIFE INSURANCE PORTAL)
-- Updated: In-Database Binary Storage (BYTEA) for Documents, PDFs & Images
-- ============================================================================

DROP VIEW IF EXISTS claim_tracking_view;
DROP VIEW IF EXISTS due_renewals;
DROP VIEW IF EXISTS dashboard_statistics;

DROP TABLE IF EXISTS admin_activity CASCADE;
DROP TABLE IF EXISTS notifications CASCADE;
DROP TABLE IF EXISTS recommendations CASCADE;
DROP TABLE IF EXISTS application_documents CASCADE;
DROP TABLE IF EXISTS claim_documents CASCADE;
DROP TABLE IF EXISTS documents CASCADE;
DROP TABLE IF EXISTS renewals CASCADE;
DROP TABLE IF EXISTS claim_status_history CASCADE;
DROP TABLE IF EXISTS claims CASCADE;
DROP TABLE IF EXISTS payments CASCADE;
DROP TABLE IF EXISTS customer_policies CASCADE;
DROP TABLE IF EXISTS policy_applications CASCADE;
DROP TABLE IF EXISTS policies CASCADE;
DROP TABLE IF EXISTS insurance_categories CASCADE;
DROP TABLE IF EXISTS providers CASCADE;
DROP TABLE IF EXISTS customers CASCADE;
DROP TABLE IF EXISTS users CASCADE;

CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'PROVIDER', 'CUSTOMER')),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'PENDING')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE customers (
    customer_id SERIAL PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    mobile VARCHAR(15) NOT NULL,
    dob DATE NOT NULL,
    gender VARCHAR(15) CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    address TEXT,
    CONSTRAINT fk_customers_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE providers (
    provider_id SERIAL PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    company_name VARCHAR(150) NOT NULL,
    registration_no VARCHAR(50) NOT NULL UNIQUE,
    gst_no VARCHAR(20) NOT NULL UNIQUE,
    contact_number VARCHAR(15) NOT NULL,
    company_address TEXT NOT NULL,
    website_url VARCHAR(255),
    approval_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (approval_status IN ('PENDING', 'APPROVED', 'REJECTED')),
    rejection_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_providers_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE insurance_categories (
    category_id SERIAL PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL UNIQUE
);

INSERT INTO insurance_categories (category_id, category_name)
VALUES (1, 'Life Insurance');

SELECT setval('insurance_categories_category_id_seq', (SELECT MAX(category_id) FROM insurance_categories));

CREATE TABLE policies (
    policy_id SERIAL PRIMARY KEY,
    provider_id INT NOT NULL,
    category_id INT NOT NULL DEFAULT 1,
    product_code VARCHAR(30) NOT NULL UNIQUE,
    policy_name VARCHAR(100) NOT NULL,
    coverage_amount DECIMAL(15, 2) NOT NULL CHECK (coverage_amount > 0),
    min_sum_insured DECIMAL(15, 2) NOT NULL CHECK (min_sum_insured > 0),
    max_sum_insured DECIMAL(15, 2) NOT NULL CHECK (max_sum_insured >= min_sum_insured),
    premium_amount DECIMAL(15, 2) NOT NULL CHECK (premium_amount > 0),
    premium_payment_frequency VARCHAR(20) NOT NULL
        CHECK (premium_payment_frequency IN ('MONTHLY', 'QUARTERLY', 'HALF_YEARLY', 'YEARLY', 'SINGLE')),
    duration_months INT NOT NULL CHECK (duration_months > 0),
    min_age INT NOT NULL CHECK (min_age >= 18),
    max_age INT NOT NULL CHECK (max_age >= min_age),
    description TEXT,
    eligibility_criteria TEXT,
    key_benefits TEXT,
    coverage_details TEXT,
    exclusions TEXT,
    terms_conditions TEXT,
    status VARCHAR(25) NOT NULL DEFAULT 'PENDING_APPROVAL'
        CHECK (status IN ('PENDING_APPROVAL', 'ACTIVE', 'INACTIVE', 'REJECTED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_policies_provider FOREIGN KEY (provider_id)
        REFERENCES providers(provider_id) ON DELETE CASCADE,
    CONSTRAINT fk_policies_category FOREIGN KEY (category_id)
        REFERENCES insurance_categories(category_id) ON DELETE RESTRICT
);

CREATE TABLE policy_applications (
    application_id SERIAL PRIMARY KEY,
    customer_id INT NOT NULL,
    policy_id INT NOT NULL,
    application_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'SUBMITTED'
        CHECK (status IN ('SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'COMPLETED')),
    remarks TEXT,
    CONSTRAINT fk_applications_customer FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_policy FOREIGN KEY (policy_id)
        REFERENCES policies(policy_id) ON DELETE CASCADE
);

CREATE TABLE customer_policies (
    customer_policy_id SERIAL PRIMARY KEY,
    customer_id INT NOT NULL,
    policy_id INT NOT NULL,
    policy_number VARCHAR(50) NOT NULL UNIQUE,
    purchase_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    premium_paid DECIMAL(15, 2) NOT NULL CHECK (premium_paid >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING_PAYMENT'
        CHECK (status IN ('PENDING_PAYMENT', 'ACTIVE', 'EXPIRED', 'CANCELLED', 'CLAIMED')),
    CONSTRAINT fk_customer_policies_customer FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id) ON DELETE CASCADE,
    CONSTRAINT fk_customer_policies_policy FOREIGN KEY (policy_id)
        REFERENCES policies(policy_id) ON DELETE RESTRICT
);

CREATE TABLE payments (
    payment_id SERIAL PRIMARY KEY,
    customer_id INT NOT NULL,
    customer_policy_id INT NOT NULL,
    amount DECIMAL(15, 2) NOT NULL CHECK (amount > 0),
    payment_type VARCHAR(25) NOT NULL
        CHECK (payment_type IN ('INITIAL_PURCHASE', 'RENEWAL', 'PREMIUM_INSTALLMENT')),
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (payment_status IN ('SUCCESS', 'FAILED', 'PENDING')),
    transaction_reference VARCHAR(100) NOT NULL UNIQUE,
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payments_customer FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id) ON DELETE CASCADE,
    CONSTRAINT fk_payments_customer_policy FOREIGN KEY (customer_policy_id)
        REFERENCES customer_policies(customer_policy_id) ON DELETE CASCADE
);

CREATE TABLE claims (
    claim_id SERIAL PRIMARY KEY,
    customer_policy_id INT NOT NULL,
    claim_type VARCHAR(50) NOT NULL,
    incident_date DATE NOT NULL,
    claim_amount DECIMAL(15, 2) NOT NULL CHECK (claim_amount > 0),
    description TEXT,
    provider_remarks TEXT,
    submission_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(25) NOT NULL DEFAULT 'CLAIM_SUBMITTED'
        CHECK (status IN ('CLAIM_SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED')),
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (payment_status IN ('SUCCESS', 'FAILED', 'PENDING')),
    CONSTRAINT fk_claims_customer_policy FOREIGN KEY (customer_policy_id)
        REFERENCES customer_policies(customer_policy_id) ON DELETE CASCADE
);

CREATE TABLE claim_status_history (
    history_id SERIAL PRIMARY KEY,
    claim_id INT NOT NULL,
    status VARCHAR(25) NOT NULL
        CHECK (status IN ('CLAIM_SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED')),
    comments TEXT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_claim_history_claim FOREIGN KEY (claim_id)
        REFERENCES claims(claim_id) ON DELETE CASCADE
);

CREATE TABLE renewals (
    renewal_id SERIAL PRIMARY KEY,
    customer_policy_id INT NOT NULL,
    renewal_premium DECIMAL(15, 2) NOT NULL CHECK (renewal_premium > 0),
    renewal_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    remarks TEXT,
    CONSTRAINT fk_renewals_customer_policy FOREIGN KEY (customer_policy_id)
        REFERENCES customer_policies(customer_policy_id) ON DELETE CASCADE
);

CREATE TABLE documents (
    document_id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    provider_id INT NULL,
    document_category VARCHAR(50) NOT NULL DEFAULT 'OTHER'
        CHECK (document_category IN ('PROVIDER_LICENSE', 'REGISTRATION_CERT', 'CLAIM_DOCUMENT', 'APPLICATION_DOCUMENT', 'KYC_DOCUMENT', 'OTHER')),
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL CHECK (file_size > 0),
    file_data BYTEA NOT NULL,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_documents_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_documents_provider FOREIGN KEY (provider_id)
        REFERENCES providers(provider_id) ON DELETE CASCADE
);

CREATE TABLE claim_documents (
    claim_document_id SERIAL PRIMARY KEY,
    claim_id INT NOT NULL,
    document_id INT NOT NULL,
    document_label VARCHAR(100),
    CONSTRAINT uq_claim_document UNIQUE (claim_id, document_id),
    CONSTRAINT fk_claim_docs_claim FOREIGN KEY (claim_id)
        REFERENCES claims(claim_id) ON DELETE CASCADE,
    CONSTRAINT fk_claim_docs_document FOREIGN KEY (document_id)
        REFERENCES documents(document_id) ON DELETE CASCADE
);

CREATE TABLE application_documents (
    application_document_id SERIAL PRIMARY KEY,
    application_id INT NOT NULL,
    document_id INT NOT NULL,
    document_label VARCHAR(100),
    CONSTRAINT uq_application_document UNIQUE (application_id, document_id),
    CONSTRAINT fk_app_docs_application FOREIGN KEY (application_id)
        REFERENCES policy_applications(application_id) ON DELETE CASCADE,
    CONSTRAINT fk_app_docs_document FOREIGN KEY (document_id)
        REFERENCES documents(document_id) ON DELETE CASCADE
);

CREATE TABLE recommendations (
    recommendation_id SERIAL PRIMARY KEY,
    customer_id INT NOT NULL,
    policy_id INT NOT NULL,
    recommendation_reason VARCHAR(255),
    CONSTRAINT fk_recommendations_customer FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id) ON DELETE CASCADE,
    CONSTRAINT fk_recommendations_policy FOREIGN KEY (policy_id)
        REFERENCES policies(policy_id) ON DELETE CASCADE
);

CREATE TABLE notifications (
    notification_id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE admin_activity (
    activity_id SERIAL PRIMARY KEY,
    admin_user_id INT NOT NULL,
    activity_description TEXT NOT NULL,
    activity_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_admin_activity_user FOREIGN KEY (admin_user_id)
        REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE INDEX idx_policies_provider_id ON policies(provider_id);
CREATE INDEX idx_policies_status ON policies(status);
CREATE INDEX idx_customer_policies_customer_id ON customer_policies(customer_id);
CREATE INDEX idx_customer_policies_policy_id ON customer_policies(policy_id);
CREATE INDEX idx_claims_customer_policy_id ON claims(customer_policy_id);
CREATE INDEX idx_claims_status ON claims(status);
CREATE INDEX idx_claim_history_claim_id ON claim_status_history(claim_id);
CREATE INDEX idx_renewals_customer_policy_id ON renewals(customer_policy_id);
CREATE INDEX idx_payments_customer_id ON payments(customer_id);
CREATE INDEX idx_notifications_user_id_read ON notifications(user_id, is_read);
CREATE INDEX idx_documents_user_id ON documents(user_id);
CREATE INDEX idx_documents_provider_id ON documents(provider_id);
CREATE INDEX idx_claim_documents_claim_id ON claim_documents(claim_id);
CREATE INDEX idx_application_documents_application_id ON application_documents(application_id);

CREATE VIEW dashboard_statistics AS
SELECT
    (SELECT COUNT(*) FROM customers) AS total_customers,
    (SELECT COUNT(*) FROM providers) AS total_providers,
    (SELECT COUNT(*) FROM policies) AS total_policies,
    (SELECT COUNT(*) FROM policies WHERE status = 'ACTIVE') AS active_policies,
    (SELECT COUNT(*) FROM claims) AS total_claims,
    (SELECT COUNT(*) FROM customer_policies) AS purchased_policies;

CREATE VIEW due_renewals AS
SELECT
    cp.customer_policy_id,
    cp.policy_number,
    c.customer_id,
    CONCAT(c.first_name, ' ', c.last_name) AS customer_name,
    p.policy_name,
    cp.expiry_date
FROM customer_policies cp
JOIN customers c
    ON cp.customer_id = c.customer_id
JOIN policies p
    ON cp.policy_id = p.policy_id
WHERE cp.expiry_date BETWEEN CURRENT_DATE AND (CURRENT_DATE + INTERVAL '30 days');

CREATE VIEW claim_tracking_view AS
SELECT
    cl.claim_id,
    cp.policy_number,
    cl.claim_type,
    cl.claim_amount,
    cl.submission_date,
    cl.status
FROM claims cl
JOIN customer_policies cp
    ON cl.customer_policy_id = cp.customer_policy_id;
