# API Tests

The pytest suite in `api_tests.py` exercises:
- login success and failure scenarios
- passenger search + reminder update
- dispatcher authorization rules
- admin template CRUD and diagnostics queue endpoints
- parser/import flow

Set `API_BASE_URL` (default `http://localhost:8080`) and ensure the stack is running before executing `pytest api_tests.py` or `./run_tests.sh`.
