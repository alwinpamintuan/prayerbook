# Workspace contract

The recurring unit is a release of the [current goal](GOAL.md). This workspace uses the pipeline and shelf patterns from [ICM Architect](https://github.com/RinDig/icm-architect/tree/8bc2f5610d3843b3ffa31a142effe6b6337fef3c). Codex reads [AGENTS.md](AGENTS.md) directly.

1. [Assess the scope and contracts](checks/01_assess/CONTEXT.md).
2. [Build each module against the contracts](checks/02_build/CONTEXT.md).
3. [Verify the integrated experience](checks/03_verify/CONTEXT.md).

Read the check beside each stage. A failed stage blocks release. Repair its output and repeat the check. The module contracts describe independent work inside the build. Source stays in idiomatic Gradle modules so IDE import, packaging, tests and dependency tracking use the same paths. Generated binaries live under each module's ignored build directory. The numbered stages hold evidence, separate from source.

Copy [_templates/CONTEXT.md](_templates/CONTEXT.md) when introducing a new work area. Check relative links from the root with `python -I _tools/links.py --skip build`. The checker is distributed under the [ICM license](_tools/ICM-LICENSE).
