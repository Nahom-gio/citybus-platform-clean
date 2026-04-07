# Unit Test Harness

This directory provides a single entry point for the project’s automated unit tests.  
It delegates to the concrete test suites that live beside the production code to keep
package layouts intact while still satisfying the delivery requirement that the root
exposes an auditable unit-test runner.

## What Is Covered

- **Backend (JUnit 5 / Mockito)**: ranking weights, deduplication helper, reminder scheduler,
  DND suppression, workflow transitions/escalations, parser & cleaning rules, audit/desensitisation,
  and password validation.
- **Frontend (Karma / Jasmine)**: Angular services/components to ensure route guards,
  dashboard bindings, and key pipes render the expected UI/model state.

## How To Run

```bash
./unit_tests/run_unit_tests.sh
```

The harness performs three stages:
1. Python micro-tests living in `unit_tests/tests/` that encode critical business rules
   (ranking weights, deduplication, pinyin/initial matching, DND suppression).
2. Maven JUnit suites inside `fullstack/backend`.
3. Angular Karma suites inside `fullstack/frontend`.

All three must pass for the script to exit successfully.
