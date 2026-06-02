# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**
Accurately tracking and allocating costs in a fulfillment environment is challenging primarily because costs rarely map cleanly to a single entity. Labor, utilities, transportation, and overhead are often shared across multiple stores and warehouses, and static allocation methods quickly become inaccurate as volumes shift. The main technical and operational hurdles include data granularity, timing mismatches between cost incurrence and reporting, and the need to handle dynamic cost drivers like seasonal staffing or fuel surcharges.

From a system design perspective, the current data model tracks `Warehouse`, `Store`, `Product`, and `Location`, but it lacks explicit cost-center or ledger attributes. To support accurate allocation, we would need to extend the domain model with cost tags, activity drivers, and time-stamped transaction logs. I would also recommend implementing an immutable cost event stream that captures resource consumption at the point of execution, rather than relying on batch reconciliation later.

**Key considerations and questions:**
- How are indirect and shared costs currently distributed? Is the organization using activity-based costing, or is it relying on simple percentage splits?
- What is the required reporting frequency? Real-time tracking demands event-driven ingestion, whereas monthly financial close can tolerate batch processing.
- Are there existing ERP or GL systems that already hold cost data, or should this application act as the primary cost capture layer?
- How will we handle cost allocation for shared infrastructure (e.g., a warehouse serving multiple stores)? We need a configurable allocation rule engine rather than hard-coded logic.

**My Take:** 
The trap many teams fall into is assuming costs map 1:1 to a single entity. In reality, shared resources (e.g., one warehouse serving three stores) make static allocation inaccurate, especially during peak seasons. In my past projects, I’ve solved this by implementing Activity-Based Costing (ABC) driven by an immutable event stream. Instead of batch-reconciling at month-end, every operational action (e.g., "pallet moved") publishes a cost event with a specific cost-center tag. This decouples operational throughput from financial ledger updates and provides real-time, auditable cost-per-order metrics.

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**
Optimizing fulfillment costs without degrading service quality requires moving from reactive cost-cutting to proactive efficiency modeling. Common strategies include consolidating underutilized warehouse space, optimizing inventory placement to reduce pick-path and transportation distances, implementing demand-driven staffing, and renegotiating carrier contracts based on volume analytics. The expected outcome is a lower cost-per-unit-fulfilled while maintaining or improving delivery SLAs.

Identifying and prioritizing these strategies requires a baseline of measurable KPIs: inventory turnover, capacity utilization, order cycle time, and cost-per-order. I would approach this by first mapping the value stream to identify bottlenecks and waste, then running impact-versus-effort analyses. Quick wins like deadstock liquidation or route consolidation should be deployed first, while longer-term initiatives like automation or facility redesign follow a phased rollout.

**Key considerations and questions:**
- Which cost drivers have the highest variance across locations? Normalizing high-variance areas usually yields the fastest ROI.
- How are service quality metrics defined and measured? Optimization must be constrained by SLA thresholds to avoid hidden customer experience degradation.
- Do we have historical operational data sufficient to run simulation models, or do we need to implement telemetry collection first?
- From a technical standpoint, implementing an optimization engine would require integrating time-series operational data with constraint solvers or predictive models. How comfortable is the current infrastructure with real-time analytics or batch data pipelines?

**My Take:** 
Optimization shouldn't be about blanket cost-cutting, which degrades service quality. It’s about improving unit economics. I start by establishing a baseline of measurable KPIs: inventory turnover, capacity utilization, and cost-per-order. I then run an impact-versus-effort analysis. Quick wins usually involve liquidating deadstock or consolidating underutilized routes. For long-term gains, I’d advocate for integrating historical operational data with a constraint solver to dynamically suggest optimal inventory placement, reducing pick-path and transportation distances.

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**
Integrating the cost control tool with existing financial systems is critical for maintaining a single source of truth, ensuring regulatory compliance, and accelerating financial close cycles. Without seamless integration, teams face manual reconciliation, data drift, delayed reporting, and increased audit risk. Proper integration also enables automated variance analysis, real-time budget tracking, and accurate P&L attribution per fulfillment node.

To ensure seamless data synchronization, I recommend an API-first approach supplemented by event-driven messaging for high-volume or asynchronous data. Financial systems typically prefer idempotent, auditable transactions, so every cost event should carry a unique identifier, timestamp, and reconciliation status. Implementing a dead-letter queue and automated retry logic will handle transient failures without data loss. Contract testing between the fulfillment platform and financial ERP will prevent breaking changes during upgrades.

**Key considerations and questions:**
- What is the target integration pattern? Real-time REST calls, scheduled batch exports, or asynchronous message queues (e.g., Kafka, AMQP)?
- How will data mapping and currency conversion be handled? A transformation layer is usually required to align operational metrics with financial chart-of-accounts structures.
- What are the reconciliation requirements? Should the system generate daily variance reports, or is month-end reconciliation sufficient?
- How will schema versioning and backward compatibility be managed to avoid disrupting financial reporting during system upgrades?

**My Take:** 
Financial systems are intolerant of duplicates and race conditions. A tight, synchronous REST coupling between the fulfillment platform and the ERP is a major red flag; a transient network failure can lead to cascading retries and duplicated ledger entries. I would enforce an eventual consistency model using an idempotent message queue (e.g., Kafka or SQS). Every cost event must carry a unique idempotency key. If the financial system fails to process it, the message goes to a Dead Letter Queue (DLQ) for manual reconciliation, ensuring zero data loss and no duplicate postings.

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**
Budgeting and forecasting are essential for aligning operational capacity with financial targets, managing cash flow, and preparing for demand volatility. In fulfillment, static annual budgets often fail because they cannot adapt to seasonality, supply chain disruptions, or sudden demand spikes. A modern forecasting system should support rolling forecasts, driver-based planning, and scenario modeling.

Designing a system to support accurate forecasting requires clean historical data, configurable planning horizons, and the ability to isolate controllable versus uncontrollable cost drivers. Technically, this means separating transactional operational data from analytical planning data. I would implement a dedicated forecasting module that ingests historical fulfillment metrics, applies time-series or regression models, and allows finance and operations teams to adjust assumptions (e.g., labor rates, carrier fees, expected volume). The system should then track budget-versus-actual variance in near real-time.

**Key considerations and questions:**
- What level of forecast granularity is required? Daily, weekly, or monthly? Granularity directly impacts data storage and computational requirements.
- Are we targeting top-down financial budgeting, bottom-up operational forecasting, or a hybrid approach?
- How will we handle seasonality and external market factors? The system should allow manual overrides and scenario tagging (e.g., "peak season," "supply disruption").
- What is the approval workflow for budget adjustments? Integrating version control and audit trails for budget changes is necessary for compliance and accountability.

**My Take:** 
Static annual budgets fail in fulfillment because they can't adapt to supply chain shocks or demand spikes. I advocate for driver-based rolling forecasts. Technically, this means separating transactional operational data from analytical planning data. I would design a forecasting module that ingests historical fulfillment metrics and allows operations teams to adjust assumptions (e.g., "increase expected volume by 15% for Q4"). The system then automatically recalculates the projected budget and tracks budget-versus-actual variance in near real-time.

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**
Replacing a warehouse while reusing the same Business Unit Code introduces unique cost control challenges. The transition period typically involves dual-running costs, migration labor, temporary capacity constraints, and decommissioning expenses for the legacy facility. If not carefully tracked, these transitional costs can obscure the true performance of the new warehouse and derail annual budgets.

Preserving cost history is critical for three reasons: audit compliance, performance benchmarking, and accurate depreciation tracking. Financial regulators and internal auditors require clear trails showing how assets and expenses transitioned over time. From a budget perspective, historical data establishes the baseline cost structure, allowing finance teams to set realistic CAPEX and OPEX targets for the new facility. Without preserved history, variance analysis becomes guesswork, and it becomes difficult to determine whether cost increases are due to inflation, inefficiency, or migration overhead.

**Key considerations and questions:**
- How will migration-specific costs be tagged and isolated from standard operating expenses? A dedicated cost-center or project tag should be applied during the transition window.
- What is the expected dual-run period? Longer overlaps increase cost complexity and require clear sunset rules for legacy cost allocation.
- How will depreciation and asset transfers be handled in the financial ledger? The system should maintain an immutable link between the archived warehouse and its successor using the Business Unit Code.
- From an architectural standpoint, the current soft-delete (`archivedAt`) approach is a good start, but we should also implement a cost ledger table that records financial snapshots at the time of archival. This ensures historical reports remain accurate even after the operational record is closed.

**My Take:** 
Reusing the Business Unit Code is a smart Domain-Driven Design choice to maintain historical continuity. However, the operational trap is the "dual-running" period, where costs from both the old and new facilities bleed into the same business unit, skewing performance metrics. To control this, I would enforce a strict system-level "cut-over" date. Any transactions occurring during the overlap period must be tagged with a specific "migration" cost-center code. This isolates transitional expenses (like decommissioning or double-staffing) so they don't pollute the baseline performance metrics of the new warehouse.

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.
