# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**

The core challenge is that many costs are *shared* and *indirect*, so the accuracy of the numbers depends entirely on the allocation model, not on the raw data. Direct costs (labor booked to a site, inbound freight for a SKU) are easy; overhead (HQ, systems, management) and shared resources are where allocation gets contentious.

Key considerations:
- **A clear cost taxonomy**: direct vs indirect, fixed vs variable, one-off vs recurring. Without this, comparisons across sites are meaningless.
- **Allocation drivers**: activity-based costing tends to work best - allocate shared cost by a driver that reflects consumption (throughput/units shipped, m2 occupied, labor hours, order lines). The driver choice must be agreed with Finance or the numbers won't be trusted.
- **Granularity vs effort**: per business unit, per warehouse/store, or per SKU/order. Finer granularity costs more to capture and maintain; I'd match it to the decisions it must support.
- **A stable cost-center identity over time**, tied to the business unit (this connects to Scenario 5: the business unit code is the natural anchor for cost history, not the physical site).
- **Standard vs actual costs**, currency, and the reporting period/time dimension.
- **Data quality and source systems** - allocation is only as good as the inputs.

Questions I'd ask before scoping:
- Which cost categories are in scope, and how are overhead/shared costs expected to be allocated (which drivers does Finance accept)?
- What granularity is actually needed for decisions - business unit, site, or SKU level?
- Real-time tracking or periodic (monthly close)?
- What are the source systems (HR/payroll, WMS, TMS, ERP), and how reliable is that data?
- Single currency or multi-currency? Standard costing or actuals?
- Who are the consumers (Finance for reporting, Ops for decisions) - they want different views.

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**

The explicit constraint is "without compromising service quality", so every lever must be evaluated against service-level guardrails (delivery time, fill rate, accuracy). Optimization that breaks the SLA is not a saving, it's a deferred cost.

Potential strategies:
- **Network and capacity**: consolidate or right-size underutilized warehouses, improve capacity utilization (directly visible in this system via capacity vs stock vs the location maximums). A warehouse running far below capacity is a candidate for consolidation or replacement.
- **Labor**: schedule to demand, reduce idle/overtime, cross-training.
- **Inventory**: reduce holding cost and deadstock, better placement to cut transportation.
- **Transportation**: carrier/route optimization, load consolidation, zone skipping.
- **Automation** where volume justifies the capex.

How I'd identify, prioritize and implement:
- **Identify** with a data-driven baseline and a few good KPIs: cost per unit shipped, cost per order, capacity utilization %, cost per m2. Benchmark business units against each other to surface outliers (Pareto: a small number of sites/lanes usually drive most of the excess cost).
- **Prioritize** on an impact vs effort matrix: quick wins first (utilization, scheduling), strategic bets later (network redesign, automation).
- **Implement** as measured pilots with explicit service guardrails, then roll out what proves out. Every initiative needs a baseline and a target so the saving is verifiable.

Expected outcomes: measurable reduction in cost per unit/order and higher utilization, with service KPIs held flat.

Questions: What KPIs and targets matter most? What are the hard service constraints? Is there appetite/budget for capex (automation)? Which levers are organizationally viable?

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**

Importance/benefits: a single source of truth for cost data, faster and more reliable period close, fewer manual re-entries and reconciliation errors, and cost figures that Finance actually trusts (which is a prerequisite for budgeting in Scenario 4). Timely data enables in-period course correction instead of finding out after the fact.

How I'd ensure seamless, reliable synchronization:
- **Master data alignment first**: cost centers, GL accounts and the business unit codes must map cleanly between systems, or nothing downstream reconciles.
- **Event-driven propagation with strong delivery guarantees**. This is exactly the pattern I used for the store/legacy synchronization in the code assignment: emit the change only *after* the local transaction commits, so the financial system never receives data that was rolled back. Add idempotency (so retries don't double-post) and a dead-letter path for failures.
- **Reconciliation jobs** to detect and repair drift - integrations fail, so assume eventual consistency and verify.
- **Clear data contracts and versioning**, plus security for the financial data in transit and at rest.
- **Real-time vs batch is a deliberate tradeoff**: real-time for operational visibility, but the accounting system of record often prefers controlled periodic postings. I'd likely stream operational cost signals and post to the ledger on an agreed cadence.

Questions: Which financial system(s) (SAP, Oracle, NetSuite...)? Direction and ownership of the sync? Is true real-time required or is near-real-time acceptable for the ledger? Who owns master data? What freshness SLA and who owns reconciliation? Any compliance constraints (e.g. SOX/audit trail)?

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**

Importance: budgeting sets the guardrails for spend and resource allocation; forecasting lets the business anticipate cost and capacity needs instead of reacting. The two only work if they close the loop with actuals (Scenario 1) through variance analysis - budget vs actual is what makes the next forecast better.

Design considerations:
- **Driver-based forecasting**: model cost as a function of volume drivers (orders, units, headcount) rather than extrapolating totals. It's explainable and ties spend to activity.
- **Seasonality and trend**: fulfillment is highly seasonal; the model must capture peaks.
- **Granularity and horizon** aligned to how the business plans (per business unit, per period; rolling vs annual).
- **Scenario / what-if planning**: peak vs normal, a new or replaced warehouse coming online, volume shocks.
- **Variance analysis built in**: compare forecast/budget to actuals continuously and feed it back.
- **Start simple, evolve**: a solid driver-based statistical model first; move to ML only when the data volume and accuracy needs justify it. Data quality gates everything.

Questions: What horizon and granularity? Which drivers best explain cost? What seasonal patterns exist? How often is re-forecasting expected (rolling monthly)? What accuracy target? Who owns budgets and approvals? Is scenario planning required day one?

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**

This scenario maps directly onto the design I implemented. Replacement archives the old warehouse (soft delete - the row and its history are kept, with an archivedAt timestamp and ARCHIVED status) and creates a new active warehouse reusing the same business unit code. The crucial modelling decision is that **cost history and budget follow the business unit code (the lineage/area), not the physical warehouse row**.

Why preserving cost history matters:
- **Budget continuity**: the budget line belongs to the business unit/area. If history were lost on replacement, the new site would start with no baseline and budget vs actual would break precisely when scrutiny is highest.
- **Trend and year-over-year analysis**: comparing this year to last year for the area only works if the archived history is still attributable to the same business unit code.
- **Auditability**: you must be able to explain past spend even for decommissioned sites.
- **Evaluating the replacement itself**: to know whether the new warehouse is an improvement, you compare its cost/performance against the archived one's history (ROI of the replacement).

How it relates to staying within budget:
- The new warehouse inherits the business unit's budget and its historical baseline, so it can be measured from day one.
- **Transition costs** are the trap: during the overlap there are one-off decommissioning costs on the old site and ramp-up costs on the new one. These must be tracked as transition/one-off costs and not double-counted against the steady-state operating budget, or the new site will look over budget when it isn't.
- Because history is attached to the code lineage (archived rows preserved) rather than the physical id, budget-vs-actual for the area stays coherent across the swap.

Questions: Does the budget follow the business unit code or the physical site? How should transition/overlap costs (decommission + ramp-up) be classified and reported? What is the retention policy for archived cost history? Which metrics define a "successful" replacement (cost per unit, utilization vs the old site)?

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.
