from citybus_logic import (
    Stop,
    calculate_score,
    deduplicate,
    matches_query,
    within_dnd,
)


def test_calculate_score_respects_admin_weights():
    stop = Stop(1, "Central Station", "zhongxinchezhan", "zzcz", 0.9, 0.7)
    score_default = calculate_score(stop)
    score_custom = calculate_score(stop, {"frequency": 0.7, "popularity": 0.3})
    assert round(score_default, 2) == 0.82
    assert round(score_custom, 2) == 0.84
    assert score_custom > score_default


def test_deduplicate_prefers_higher_ranked_stop():
    stop_a = Stop(1, "Central Station", "zhongxinchezhan", "zzcz", 0.9, 0.7)
    stop_b = Stop(1, "Central Station", "zhongxinchezhan", "zzcz", 0.5, 0.4)
    deduped = deduplicate([stop_b, stop_a])
    assert len(deduped) == 1
    assert deduped[0].frequency_score == 0.9


def test_matches_query_handles_pinyin_and_initials():
    stop = Stop(1, "Central Station", "zhongxinchezhan", "zzcz", 0.9, 0.7)
    assert matches_query(stop, "Central")
    assert matches_query(stop, "zhong")
    assert matches_query(stop, "zz")
    assert not matches_query(stop, "airport")


def test_within_dnd_wraps_midnight():
    # DND from 22:00 to 07:00 (minutes since midnight)
    start = 22 * 60
    end = 7 * 60
    assert within_dnd(23 * 60, start, end)  # 23:00 -> within DND
    assert within_dnd(3 * 60, start, end)   # 03:00 -> still within
    assert not within_dnd(12 * 60, start, end)
