# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**

In backend architectures for large-scale enterprise e-commerce and retail systems (integrated with SAP ERP and microservice networks), the core challenge in cost tracking is managing shared and indirect expenses. Direct costs (such as site labor or SKU-specific inbound shipping) are straightforward to capture. However, indirect costs (headquarters overhead, system infrastructure, and facility management) require a clear, agreed-upon cost allocation model.

Key Considerations:
- **Cost Classification**: Clearly separate direct vs. indirect, fixed vs. variable, and one-off vs. recurring expenses.
- **Activity-Based Costing (ABC)**: Allocate shared costs using consumption-based drivers (e.g., units shipped, warehouse space occupied in m², labor hours, or order lines processed).
- **Granularity vs. Operational Overhead**: Determine the right tracking level (business unit, physical warehouse, or individual SKU/order). Higher granularity provides better insights but increases system complexity.
- **Stable Cost Center Identifiers**: Use the `businessUnitCode` as the persistent cost-center key over time (connecting to Scenario 5), ensuring historical cost data remains attached to the business unit even if physical facilities are relocated or replaced.
- **Reporting & Data Consistency**: Standardize reporting periods, currency conversions, and data integration across source systems.

Key Scoping Questions:
1. Which specific cost categories are in scope, and which allocation drivers does Finance approve for shared expenses?
2. What level of tracking granularity is required for executive decisions (Business Unit level vs. SKU level)?
3. What is the required data freshness (real-time stream vs. monthly financial close)?
4. What are the primary source systems (ERP, WMS, TMS, HR/Payroll) and how reliable is their data integration?

---

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**

Because service quality must not be compromised, optimization levers must operate within strict Service Level Agreements (SLAs), such as order delivery time and fulfillment accuracy.

Key Optimization Strategies:
- **Network & Capacity Optimization**: Right-size underutilized warehouses by analyzing stock capacity versus location maximums. Facilities operating far below capacity can be consolidated or replaced.
- **Labor Efficiency**: Align labor scheduling dynamically with order demand trends to minimize idle time and overtime costs.
- **Inventory Management**: Reduce holding costs, eliminate deadstock, and position inventory closer to customer demand centers to lower shipping distances.
- **Transportation Optimization**: Consolidate shipments, optimize delivery routes, and leverage zone-skipping tactics.

Identification, Prioritization & Implementation Framework:
- **Identify Baseline & Outliers**: Establish core operational metrics (cost per unit shipped, cost per order, warehouse capacity utilization %). Benchmark business units to identify high-cost outliers.
- **Prioritize (Impact vs. Effort Matrix)**: Focus first on high-impact quick wins (labor scheduling, space utilization) before undertaking capital-intensive initiatives (network redesign or robotics automation).
- **Measure & Pilot**: Implement optimizations in controlled pilot locations with active SLA monitoring before rolling them out globally.

Expected Outcomes:
Reduced cost per order and higher warehouse space utilization while maintaining flat SLA performance.

Key Scoping Questions:
1. What are the primary target KPIs and cost-reduction goals?
2. What are the non-negotiable service SLAs?
3. Is there allocated budget for automation or technology upgrades?

---

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**

For high-throughput payment backends and event-driven microservice integrations (using GCP Pub/Sub, Azure Service Bus, and REST APIs), financial system integration requires strict data synchronization and delivery guarantees.

Benefits of Financial Integration:
Integrating fulfillment operations with financial platforms creates a single source of truth for cost data. It eliminates manual data re-entry, accelerates period-end closing, and ensures data integrity for budgeting and auditing.

Technical Strategy for Synchronization:
- **Master Data Mapping**: Align cost centers, General Ledger (GL) accounts, and business unit codes between systems before enabling data flows.
- **Post-Commit Event Propagation**: Use transactional event publishing (matching our implementation in Task 2 using `@Observes(during = TransactionPhase.AFTER_SUCCESS)`). Financial events are published *only after* database transactions commit successfully, preventing out-of-sync or rolled-back data from reaching financial ledgers.
- **Idempotency & Resilience**: Ensure all integration endpoints support idempotent retries and include Dead-Letter Queues (DLQ) for failed messages.
- **Reconciliation Audits**: Schedule periodic background reconciliation jobs to detect and resolve data drift between systems.

Key Scoping Questions:
1. Which ERP/Financial platforms (e.g., SAP, Oracle, NetSuite) will integrate with the tool?
2. Is near-real-time event streaming required, or are scheduled ledger postings preferred by Finance?
3. What are the compliance and audit requirements (e.g., transaction logging, access control)?

---

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**

Importance:
Budgeting establishes financial boundaries for fulfillment operations, while forecasting allows management to proactively adjust headcount, inventory, and warehouse capacity to match projected demand.

System Design Considerations:
- **Driver-Based Forecasting**: Model fulfillment costs using activity drivers (projected order volume, units shipped, required labor hours) rather than static historical trends.
- **Seasonality & Peak Volumes**: Account for seasonal demand spikes (e.g., holiday shopping periods) and regional volume fluctuations.
- **Scenario & What-If Analysis**: Support simulation models to evaluate financial impacts when opening, expanding, or replacing a warehouse facility.
- **Variance Analysis (Budget vs. Actual)**: Continuously compare forecasts and budgets against actual operational spend to refine future predictive models.

Key Scoping Questions:
1. What is the planning horizon (annual budget vs. 12-month rolling forecast)?
2. What operational drivers best explain cost variations across sites?
3. How frequently will rolling forecasts be updated by business managers?

---

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**

When integrating retail fulfillment backends with SAP ERP for order management and inventory synchronization, preserving cost lineage across facility replacements is vital. This scenario directly matches our domain implementation: when replacing a warehouse, the existing facility is archived (soft-deleted with an `archivedAt` timestamp and `ARCHIVED` status), and a new active warehouse is created reusing the same `businessUnitCode`.

Why Preserving Cost History Matters:
- **Budget & Lineage Continuity**: The financial budget is tied to the `businessUnitCode` (the operational entity), not the internal database row ID of a physical building. Preserving history maintains continuous budget tracking across facility transitions.
- **Year-over-Year Performance Analysis**: Enables accurate financial comparison between the old facility and the new warehouse under the same business unit code.
- **Replacement ROI Evaluation**: Provides historical cost benchmarks to measure whether the new warehouse achieves targeted cost savings and capacity efficiencies.

Managing Budget Transitions:
- **Separating Transition Costs**: One-off replacement costs (decommissioning the old facility, equipment transfer, new site onboarding) must be tracked separately from steady-state operational budgets to avoid false budget overrun alarms.
- **Seamless Lineage**: Because historical records remain linked to the `businessUnitCode`, variance analysis and reporting remain coherent before, during, and after the physical replacement.

Key Scoping Questions:
1. How are one-time transition expenses (decommissioning vs. setup) categorized in financial reporting?
2. What is the required retention period for archived warehouse cost records?
3. What metrics define a successful facility replacement (cost per order, capacity utilization, fulfillment speed)?

---

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.
