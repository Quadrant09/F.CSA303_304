"""
src/analysis.py
---------------
Статистик шинжилгээ (Statistical analysis)
Бие даалт 2: Улаанбаатар хотын замын уулзварын түгжрэлийг загварчлах
"""

import numpy as np
from src.simulation import run_monte_carlo, optimize_signal, convergence_analysis


def calc_mean_wait(wait_times: list) -> float:
    """Машин бүрийн хүлээлтийн дундаж (секунд)."""
    if not wait_times:
        return 0.0
    return float(np.mean(wait_times))


def calc_confidence_interval(data: list, conf: float = 0.95) -> tuple:
    """
    Дундаж утгын итгэлцлийн завсрыг тооцоолно.

    Parameters:
        data : list  -- хэмжилтийн жагсаалт
        conf : float -- итгэлцлийн түвшин (default 0.95)

    Returns:
        (mean, ci_lower, ci_upper)
    """
    if len(data) == 0:
        return 0.0, 0.0, 0.0
    n = len(data)
    mean = float(np.mean(data))
    std = float(np.std(data, ddof=1))

    # z-утга тооцоо
    if conf == 0.95:
        z = 1.96
    elif conf == 0.99:
        z = 2.576
    elif conf == 0.90:
        z = 1.645
    else:
        z = 1.96  # default

    ci_half = z * std / np.sqrt(n)
    return mean, mean - ci_half, mean + ci_half


def find_optimal_signal(
    lam_peak: float = 25.0,
    lam_offpeak: float = 15.0,
    duration_sec: int = 3600,
    seed: int = 42,
) -> dict:
    """
    Оргил болон оргил бус цагт хамгийн тохиромжтой гэрлэн дохионы хуваарилалтыг олно.

    Returns:
        dict with keys: best_peak, best_offpeak, full_results
    """
    results = optimize_signal(lam_peak, lam_offpeak, duration_sec, seed)

    best_peak = min(results, key=lambda k: results[k]["peak_wait"])
    best_offpeak = min(results, key=lambda k: results[k]["offpeak_wait"])

    return {
        "best_peak": best_peak,
        "best_offpeak": best_offpeak,
        "full_results": results,
    }


def wait_time_distribution(wait_times: list) -> dict:
    """
    Хүлээх хугацааны тархалтын үзүүлэлтүүдийг тооцоолно.

    Returns:
        dict: min, max, mean, median, std, p25, p75, p95
    """
    if not wait_times:
        return {}
    arr = np.array(wait_times, dtype=float)
    return {
        "min": float(arr.min()),
        "max": float(arr.max()),
        "mean": float(arr.mean()),
        "median": float(np.median(arr)),
        "std": float(arr.std(ddof=1)),
        "p25": float(np.percentile(arr, 25)),
        "p75": float(np.percentile(arr, 75)),
        "p95": float(np.percentile(arr, 95)),
    }


def convergence_summary(trial_counts: list = None, seed: int = 42) -> dict:
    """
    Convergence шинжилгээний хураангуй.
    """
    if trial_counts is None:
        trial_counts = [100, 500, 1000, 5000, 10000]
    return convergence_analysis(
        lam=15.0,
        green_sec=40,
        red_sec=50,
        duration_sec=3600,
        trial_counts=trial_counts,
        seed=seed,
    )


# ── Ажиллуулах ─────────────────────────────────────────────────────────────

if __name__ == "__main__":
    print("=" * 55)
    print("Статистик шинжилгээ")
    print("=" * 55)

    res = run_monte_carlo(15, 40, 50, 3600, n_trials=1000)
    waits = res["all_wait_times"]

    print("\nХүлээх хугацааны тархалт:")
    stats = wait_time_distribution(waits)
    for k, v in stats.items():
        print(f"  {k:8s}: {v:.2f} с")

    mean, lo, hi = calc_confidence_interval(res["trial_mean_waits"])
    print(f"\n95% Итгэлцлийн завсар: [{lo:.3f}, {hi:.3f}] с (дундаж={mean:.3f})")

    print("\nОновчтой гэрлэн дохионы хуваарилалт:")
    opt = find_optimal_signal()
    print(f"  Оргил цаг    → {opt['best_peak']} (ногоон/улаан)")
    print(f"  Оргил бус цаг → {opt['best_offpeak']} (ногоон/улаан)")
