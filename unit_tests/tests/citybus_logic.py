from __future__ import annotations

from dataclasses import dataclass
from typing import List, Dict


DEFAULT_FREQUENCY_WEIGHT = 0.6
DEFAULT_POPULARITY_WEIGHT = 0.4


@dataclass
class Stop:
    stop_id: int
    display_name: str
    pinyin_full: str
    pinyin_initials: str
    frequency_score: float
    popularity_score: float


def calculate_score(stop: Stop, weights: Dict[str, float] | None = None) -> float:
    weights = weights or {
        "frequency": DEFAULT_FREQUENCY_WEIGHT,
        "popularity": DEFAULT_POPULARITY_WEIGHT,
    }
    return stop.frequency_score * weights["frequency"] + stop.popularity_score * weights["popularity"]


def deduplicate(stops: List[Stop]) -> List[Stop]:
    best = {}
    for stop in stops:
        score = calculate_score(stop)
        if stop.stop_id not in best or score > best[stop.stop_id][0]:
            best[stop.stop_id] = (score, stop)
    return [entry[1] for entry in best.values()]


def matches_query(stop: Stop, query: str) -> bool:
    q = query.lower()
    return (
        q in stop.display_name.lower()
        or q in stop.pinyin_full.lower()
        or q in stop.pinyin_initials.lower()
    )


def within_dnd(current_minute: int, dnd_start: int, dnd_end: int) -> bool:
    if dnd_start <= dnd_end:
        return dnd_start <= current_minute < dnd_end
    # wraps midnight
    return current_minute >= dnd_start or current_minute < dnd_end
