-- Local/demo seed data only - NOT a substitute for the real admin-managed rule and policy
-- configuration (owned by a separate admin backend, outside this repo). Both
-- se_frms_rule_cache and se_frms_decision_policy_cache start empty in a fresh environment;
-- without at least one active rule and one active policy, every transaction submitted to
-- transaction-service fails with FRAUD_ENGINE_FAILED, since fraud-engine-service has
-- nothing to evaluate against and decision-service refuses to decide without an active
-- policy. Run this against se_frms_rule_cache_db to unblock local end-to-end testing/demos.

INSERT INTO se_frms_rule_cache (
    id, category_id, category_name, created_by, created_date,
    rule_code, rule_description, rule_expression, rule_id, rule_name, rule_score, status, updated_at
)
VALUES
    (gen_random_uuid(), 1, 'Amount', 'demo', now(),
     'HIGH_AMOUNT', 'Flags transactions above 50000', 'amount > 50000', 1, 'HIGH_AMOUNT', 40, true, now()),
    (gen_random_uuid(), 2, 'Velocity', 'demo', now(),
     'FOREIGN_CURRENCY', 'Flags non-INR transactions', 'currency != INR', 2, 'FOREIGN_CURRENCY', 20, true, now())
ON CONFLICT (rule_id) DO NOTHING;

INSERT INTO se_frms_decision_policy_cache (
    id, allow_max_score, allow_min_score, block_max_score, block_min_score,
    created_at, created_by, description, policy_id, review_max_score, review_min_score, status, updated_at
)
VALUES
    (gen_random_uuid(), 39, 0, 100, 70, now(), 'demo', 'Default demo policy', 1, 69, 40, true, now())
ON CONFLICT (policy_id) DO NOTHING;
