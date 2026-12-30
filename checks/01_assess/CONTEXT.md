# Assess the next change

## Inputs
- Working goal in `GOAL.md`.
- Reference module ownership in `AGENTS.md`.

## Process
1. Identify the product boundary, device and offline assumptions.
2. Identify the state owner, persistent IDs, affected modules, schema compatibility and fixtures. Check installed SDK, JDK and Gradle versions before adding dependencies.

## Outputs
Update [the assessment](assessment.md) and [its check](check.md).

## Check
Trace a local prayer, an import and an update against each ownership boundary. Record pass only if every use case has an owner and a verification path.
