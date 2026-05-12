"""
src/simulation.py
-----------------
Монте-Карло давталтын логик (Monte Carlo simulation runner)
Бие даалт 2: Улаанбаатар хотын замын уулзварын түгжрэлийг загварчлах
"""

import numpy as np
from src.model import generate_arrivals, simulate_intersection


# ── Цагаас хамаарсан λ профайл ─────────────────────────────────────────────

def get_lambda(hour: float) -> float:
    """
    Цагаас хамаарсан λ (машин/мин) утгыг буцаана.
    Оргил цаг: 08-09, 17-19  → λ = 25
    Өдрийн цаг: 09-17        → λ = 15
    Шөнийн цаг: 22-06        → λ = 3
    Бусад үед               → λ = 10
    """
    if (8 <= hour < 9) or (17 <= hour < 19):
        return 25.0
    elif 9 <= hour < 17:
        return 15.0
    elif hour >= 22 or hour < 6:
        return 3.0
    else:
        return 10.0


# ── Нэг чиглэлт суурь симуляц (1000 давталт) ──────────────────────────────

def run_monte_carlo(
    lam: float,
    green_sec: int,
    red_sec: int,
    duration_sec: int,
    n_trials: int = 1000,
    seed: int = 42,
) -> dict:
    """
    Монте-Карло давталтаар нэг чиглэлийн уулзварын статистик тооцоолно.

    Parameters:
        lam          : float -- минутад ирэх машины дундаж тоо
        green_sec    : int   -- ногоон гэрлийн хугацаа (с)
        red_sec      : int   -- улаан гэрлийн хугацаа (с)
        duration_sec : int   -- нэг туршилтын хугацаа (с)
        n_trials     : int   -- давталтын тоо
        seed         : int   -- санамсаргүй тоо үүсгэгчийн суурь

    Returns:
        dict with keys:
            mean_queue     -- дундаж дарааллын урт
            mean_wait      -- дундаж хүлээлтийн хугацаа (с)
            all_wait_times -- бүх давталтын хүлээлтийн жагсаалт
            queue_logs     -- бүх давталтын queue_log (n_trials x duration_sec)
    """
    rng = np.random.default_rng(seed)
    all_mean_queues = []
    all_mean_waits = []
    all_wait_times = []
    queue_logs = []

    for _ in range(n_trials):
        q_log, waits = simulate_intersection(
            lam, green_sec, red_sec, duration_sec, rng
        )
        all_mean_queues.append(q_log.mean())
        all_mean_waits.append(np.mean(waits) if waits else 0.0)
        all_wait_times.extend(waits)
        queue_logs.append(q_log)

    return {
        "mean_queue": float(np.mean(all_mean_queues)),
        "mean_wait": float(np.mean(all_mean_waits)),
        "all_wait_times": all_wait_times,
        "queue_logs": np.array(queue_logs),
        "trial_mean_waits": all_mean_waits,
    }


# ── 4 чиглэлт загвар ───────────────────────────────────────────────────────

def run_4direction(
    lam: float = 15.0,
    duration_sec: int = 3600,
    n_trials: int = 1000,
    seed: int = 42,
) -> dict:
    """
    4 чиглэлт уулзварын симуляц.
    Зүүн-Баруун (ногоон 40с), Хойд-Өмнөд (ногоон 50с) хуваарилалт.
    """
    directions = {
        "East-West":   {"green": 40, "red": 50},
        "West-East":   {"green": 40, "red": 50},
        "North-South": {"green": 50, "red": 40},
        "South-North": {"green": 50, "red": 40},
    }
    rng = np.random.default_rng(seed)
    results = {}
    for name, cfg in directions.items():
        q_log, waits = simulate_intersection(
            lam, cfg["green"], cfg["red"], duration_sec, rng
        )
        results[name] = {
            "mean_queue": q_log.mean(),
            "mean_wait": float(np.mean(waits)) if waits else 0.0,
        }

    all_mean_wait = np.mean([v["mean_wait"] for v in results.values()])
    all_mean_queue = np.mean([v["mean_queue"] for v in results.values()])
    results["TOTAL"] = {"mean_queue": all_mean_queue, "mean_wait": all_mean_wait}
    return results


# ── 24 цагийн хоногийн хэлбэлзэл ──────────────────────────────────────────

def simulate_full_day(
    green_sec: int = 40,
    red_sec: int = 50,
    seed: int = 42,
) -> tuple:
    """
    24 цагийн λ(t) профайлаар нэг чиглэлийн симуляц хийнэ.

    Returns:
        hours         : np.ndarray -- 0..23
        hourly_queues : np.ndarray -- цаг тутмын дундаж дарааллын урт
        hourly_waits  : np.ndarray -- цаг тутмын дундаж хүлээлт (с)
    """
    rng = np.random.default_rng(seed)
    hours = np.arange(24)
    hourly_queues = np.zeros(24)
    hourly_waits = np.zeros(24)

    for h in hours:
        lam = get_lambda(h)
        q_log, waits = simulate_intersection(lam, green_sec, red_sec, 3600, rng)
        hourly_queues[h] = q_log.mean()
        hourly_waits[h] = float(np.mean(waits)) if waits else 0.0

    return hours, hourly_queues, hourly_waits


# ── Гэрлэн дохионы оновчлол ────────────────────────────────────────────────

def optimize_signal(
    lam_peak: float = 25.0,
    lam_offpeak: float = 15.0,
    duration_sec: int = 3600,
    seed: int = 42,
) -> dict:
    """
    Ногоон/улаан гэрлийн хуваарилалтыг 30/60, 40/50, 50/40, 60/30 гэж туршина.

    Returns:
        dict keyed by 'green/red' → {peak_wait, offpeak_wait}
    """
    configs = [(30, 60), (40, 50), (50, 40), (60, 30)]
    results = {}
    for green, red in configs:
        rng_p = np.random.default_rng(seed)
        rng_o = np.random.default_rng(seed)
        _, w_peak = simulate_intersection(lam_peak, green, red, duration_sec, rng_p)
        _, w_off = simulate_intersection(lam_offpeak, green, red, duration_sec, rng_o)
        key = f"{green}/{red}"
        results[key] = {
            "peak_wait": float(np.mean(w_peak)) if w_peak else 0.0,
            "offpeak_wait": float(np.mean(w_off)) if w_off else 0.0,
        }
    return results


# ── Convergence шинжилгээ ──────────────────────────────────────────────────

def convergence_analysis(
    lam: float = 15.0,
    green_sec: int = 40,
    red_sec: int = 50,
    duration_sec: int = 3600,
    trial_counts: list = None,
    seed: int = 42,
) -> dict:
    """
    N = 100, 500, 1000, 5000, 10000 давталтад дундаж утгын тогтворжилтыг шинжилнэ.
    """
    if trial_counts is None:
        trial_counts = [100, 500, 1000, 5000, 10000]

    rng = np.random.default_rng(seed)
    # Нийт хамгийн ихэд шаардлагатай туршилтуудыг нэг удаа үүсгэнэ
    max_n = max(trial_counts)
    all_waits = []
    for _ in range(max_n):
        _, waits = simulate_intersection(lam, green_sec, red_sec, duration_sec, rng)
        all_waits.append(float(np.mean(waits)) if waits else 0.0)

    results = {}
    for n in trial_counts:
        subset = all_waits[:n]
        mean = float(np.mean(subset))
        std = float(np.std(subset, ddof=1))
        ci_half = 1.96 * std / np.sqrt(n)
        results[n] = {
            "mean": mean,
            "std": std,
            "ci_lower": mean - ci_half,
            "ci_upper": mean + ci_half,
        }
    return results


# ── Ажиллуулах ─────────────────────────────────────────────────────────────

if __name__ == "__main__":
    print("=" * 60)
    print("Бие даалт 2: Уулзварын симуляц")
    print("=" * 60)

    # a) Нэг чиглэлт суурь
    print("\n[a] Нэг чиглэлт суурь загварчлал (λ=15, 1000 давталт)")
    res = run_monte_carlo(15, 40, 50, 3600, n_trials=1000)
    print(f"  Дундаж дарааллын урт : {res['mean_queue']:.2f} машин")
    print(f"  Дундаж хүлээлт       : {res['mean_wait']:.2f} с")

    # b) 4 чиглэлт
    print("\n[b] 4 чиглэлт загвар")
    r4 = run_4direction()
    for k, v in r4.items():
        print(f"  {k:15s}: дараалал={v['mean_queue']:.2f}, хүлээлт={v['mean_wait']:.2f}с")

    # c) 24 цаг
    print("\n[c] 24 цагийн хэлбэлзэл (дундаж дараалал/цаг):")
    hrs, hq, hw = simulate_full_day()
    for h in range(24):
        bar = "█" * int(hq[h])
        print(f"  {h:02d}:00  λ={get_lambda(h):4.0f}  дараалал={hq[h]:5.2f} {bar}")

    # d) Оновчлол
    print("\n[d] Гэрлэн дохионы оновчлол:")
    opt = optimize_signal()
    for cfg, v in opt.items():
        print(f"  {cfg}: оргил={v['peak_wait']:.1f}с, оргил бус={v['offpeak_wait']:.1f}с")

    # e) Convergence
    print("\n[e] Convergence шинжилгээ:")
    conv = convergence_analysis()
    print(f"  {'N':>6}  {'Дундаж':>8}  {'Std':>6}  {'95% CI':>20}")
    for n, v in conv.items():
        ci = f"[{v['ci_lower']:.2f}, {v['ci_upper']:.2f}]"
        print(f"  {n:>6}  {v['mean']:>8.3f}  {v['std']:>6.3f}  {ci:>20}")
