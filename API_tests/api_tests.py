import os
import uuid

import pytest
import requests

BASE_URL = os.getenv("API_BASE_URL", "http://localhost:8080")


def login(username: str, password: str) -> str:
    resp = requests.post(f"{BASE_URL}/api/auth/login", json={"username": username, "password": password})
    resp.raise_for_status()
    return resp.json()["token"]


def auth_headers(token: str):
    return {"Authorization": f"Bearer {token}"}


def test_login_failure():
    resp = requests.post(f"{BASE_URL}/api/auth/login", json={"username": "passenger1", "password": "bad"})
    assert resp.status_code == 401


def test_login_success():
    token = login("passenger1", "Password123!")
    assert token


def test_search_and_reminder_flow():
    token = login("passenger1", "Password123!")
    resp = requests.post(f"{BASE_URL}/api/passenger/search", json={"query": "Central"}, headers=auth_headers(token))
    assert resp.status_code == 200
    data = resp.json()
    assert isinstance(data, list)
    reminder_payload = {"routeId": 1, "enabled": True, "leadMinutes": 5, "dndStart": "22:00", "dndEnd": "07:00"}
    resp = requests.put(f"{BASE_URL}/api/passenger/reminders", json=reminder_payload, headers=auth_headers(token))
    assert resp.status_code == 200


def test_workflow_requires_dispatcher_role():
    passenger_token = login("passenger1", "Password123!")
    resp = requests.get(f"{BASE_URL}/api/workflows/tasks", headers=auth_headers(passenger_token))
    assert resp.status_code == 403


def test_admin_template_crud():
    admin_token = login("admin1", "Password123!")
    payload = {"name": f"Alert-{uuid.uuid4().hex[:6]}", "category": "ALERT", "subject": "Test", "body": "Body"}
    resp = requests.post(f"{BASE_URL}/api/admin/templates", json=payload, headers=auth_headers(admin_token))
    assert resp.status_code == 200
    template_id = resp.json()["id"]
    resp = requests.delete(f"{BASE_URL}/api/admin/templates/{template_id}", headers=auth_headers(admin_token))
    assert resp.status_code == 200


def test_import_endpoint():
    dispatcher_token = login("dispatcher1", "Password123!")
    payload = {
        "sourceType": "JSON",
        "sourceVersion": "1",
        "parserVersion": "1",
        "mappingVersion": "1",
        "payload": "[{\"area\":\"100 sqft\",\"price\":\"2000 USD\"}]",
        "fieldMapping": {"area": "area", "price": "price"}
    }
    resp = requests.post(f"{BASE_URL}/api/imports", json=payload, headers=auth_headers(dispatcher_token))
    assert resp.status_code == 200
    import_id = resp.json()
    assert isinstance(import_id, int)
    resp = requests.get(f"{BASE_URL}/api/imports/{import_id}/records", headers=auth_headers(dispatcher_token))
    assert resp.status_code == 200


def test_diagnostics_queue_endpoint():
    admin_token = login("admin1", "Password123!")
    resp = requests.get(f"{BASE_URL}/api/admin/diagnostics/queue", headers=auth_headers(admin_token))
    assert resp.status_code == 200
