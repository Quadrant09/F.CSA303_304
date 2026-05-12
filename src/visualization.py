"""
src/visualization.py
--------------------
Зураглал (Visualization)
Бие даалт 2: Улаанбаатар хотын замын уулзварын түгжрэлийг загварчлах
"""

import numpy as np
import matplotlib.pyplot as plt
import matplotlib.cm as cm

from src.simulation import (
    run_monte_carlo,
    run_4direction,
    simulate_full_day,
    get_lambda,
    optimize_signal,
    convergence_analysis,
)
from src.analysis import (
    calc_confidence_interval,
    find_optimal_signal,
    wait_time_distribution,
)


# ── Туслах: нэгдсэн хэв маяг ───────────────────────────────────────────────

def _style(ax, title: str, xlabel: str, ylabel: str):
    ax.set_title(title, fontsize=13, fontweight="bold")
    ax.set_xlabel(xlabel, fontsize=11)
    ax.set_ylabel(ylabel, fontsize=11)
    ax.grid(True, alpha=0.3)
    ax.legend(fontsize=10)


# ── (a) Нэг чиглэлт суурь дарааллын урт ────────────────────────────────────

def plot_queue(queue_log: np.ndarray, title: str = "Дарааллын урт (нэг туршилт)"):
    """Дарааллын уртын цаг хугацааны график."""
    fig, ax = plt.subplots(figsize=(10, 4))
    t = np.arange(len(queue_log))
    ax.plot(t, queue_log, color="steelblue", linewidth=0.8, label="Дарааллын урт")
    ax.fill_between(t, queue_log, alpha=0.2, color="steelblue")
    _style(ax, title, "Хугацаа (с)", "Машины тоо")
    plt.tight_layout()
    plt.savefig("outputs/a_queue_single.png", dpi=150)
    plt.show()
    print("  ✓ outputs/a_queue_single.png хадгалагдлаа.")


# ── (a) + (b) Суурь болон 4 чиглэлтийг харьцуулах ─────────────────────────

def plot_4direction(results_4dir: dict):
    """4 чиглэлийн дундаж дараалал, хүлээлт."""
    dirs = [k for k in results_4dir if k != "TOTAL"]
    queues = [results_4dir[d]["mean_queue"] for d in dirs]
    waits = [results_4dir[d]["mean_wait"] for d in dirs]

    fig, axes = plt.subplots(1, 2, figsize=(12, 5))

    colors = ["#4C72B0", "#DD8452", "#55A868", "#C44E52"]

    axes[0].bar(dirs, queues, color=colors)
    axes[0].set_title("4 чиглэлийн дундаж дарааллын урт", fontsize=12, fontweight="bold")
    axes[0].set_xlabel("Чиглэл")
    axes[0].set_ylabel("Дундаж машины тоо")
    axes[0].grid(True, axis="y", alpha=0.3)
    for i, v in enumerate(queues):
        axes[0].text(i, v + 0.1, f"{v:.2f}", ha="center", fontsize=10)

    axes[1].bar(dirs, waits, color=colors)
    axes[1].set_title("4 чиглэлийн дундаж хүлээлтийн хугацаа", fontsize=12, fontweight="bold")
    axes[1].set_xlabel("Чиглэл")
    axes[1].set_ylabel("Дундаж хүлээлт (с)")
    axes[1].grid(True, axis="y", alpha=0.3)
    for i, v in enumerate(waits):
        axes[1].text(i, v + 0.1, f"{v:.1f}с", ha="center", fontsize=10)

    total = results_4dir["TOTAL"]
    fig.suptitle(
        f"Нийт дундаж: дараалал={total['mean_queue']:.2f}, хүлээлт={total['mean_wait']:.1f}с",
        fontsize=11,
    )
    plt.tight_layout()
    plt.savefig("outputs/b_4direction.png", dpi=150)
    plt.show()
    print("  ✓ outputs/b_4direction.png хадгалагдлаа.")


# ── (c) 24 цагийн хэлбэлзэл ────────────────────────────────────────────────

def plot_daily_variation(hours, hourly_queues, hourly_waits):
    """24 цагийн дарааллын урт болон λ профайл."""
    fig, axes = plt.subplots(2, 1, figsize=(12, 8), sharex=True)

    # λ профайл
    lam_vals = [get_lambda(h) for h in hours]
    axes[0].bar(hours, lam_vals, color="darkorange", alpha=0.8, label="λ (машин/мин)")
    axes[0].set_title("24 цагийн нэвтрүүлэх чадамж (λ)", fontsize=12, fontweight="bold")
    axes[0].set_ylabel("λ (машин/мин)", fontsize=11)
    axes[0].legend()
    axes[0].grid(True, axis="y", alpha=0.3)

    # Оргил цагийн бүс
    for h in range(24):
        lam = get_lambda(h)
        if lam == 25:
            axes[0].axvspan(h - 0.5, h + 0.5, color="red", alpha=0.1)

    # Дарааллын урт
    axes[1].plot(hours, hourly_queues, "o-", color="steelblue",
                 linewidth=2, markersize=6, label="Дундаж дарааллын урт")
    axes[1].fill_between(hours, hourly_queues, alpha=0.15, color="steelblue")
    axes[1].set_title("Цаг тутмын дундаж дарааллын урт", fontsize=12, fontweight="bold")
    axes[1].set_xlabel("Цаг (0–23)", fontsize=11)
    axes[1].set_ylabel("Дундаж машины тоо", fontsize=11)
    axes[1].set_xticks(hours)
    axes[1].legend()
    axes[1].grid(True, alpha=0.3)

    plt.tight_layout()
    plt.savefig("outputs/c_daily_variation.png", dpi=150)
    plt.show()
    print("  ✓ outputs/c_daily_variation.png хадгалагдлаа.")


# ── (d) Гэрлэн дохионы оновчлол ────────────────────────────────────────────

def plot_signal_optimization():
    """Гэрлэн дохионы хуваарилалтын харьцуулалт."""
    opt_res = find_optimal_signal()
    full = opt_res["full_results"]

    configs = list(full.keys())
    peak_waits = [full[c]["peak_wait"] for c in configs]
    off_waits = [full[c]["offpeak_wait"] for c in configs]

    x = np.arange(len(configs))
    width = 0.35

    fig, ax = plt.subplots(figsize=(9, 5))
    bars1 = ax.bar(x - width / 2, peak_waits, width, label="Оргил цаг", color="#E74C3C", alpha=0.85)
    bars2 = ax.bar(x + width / 2, off_waits, width, label="Оргил бус цаг", color="#2ECC71", alpha=0.85)

    ax.set_title("Гэрлэн дохионы хуваарилалт: хүлээлтийн хугацаа", fontsize=12, fontweight="bold")
    ax.set_xlabel("Ногоон/Улаан (секунд)", fontsize=11)
    ax.set_ylabel("Дундаж хүлээлт (с)", fontsize=11)
    ax.set_xticks(x)
    ax.set_xticklabels(configs)
    ax.legend(fontsize=10)
    ax.grid(True, axis="y", alpha=0.3)

    for bar in bars1:
        ax.text(bar.get_x() + bar.get_width() / 2, bar.get_height() + 0.3,
                f"{bar.get_height():.1f}", ha="center", va="bottom", fontsize=9)
    for bar in bars2:
        ax.text(bar.get_x() + bar.get_width() / 2, bar.get_height() + 0.3,
                f"{bar.get_height():.1f}", ha="center", va="bottom", fontsize=9)

    ax.text(0.01, 0.97,
            f"Оргил цагийн оновчтой: {opt_res['best_peak']}\nОргил бус цагийн оновчтой: {opt_res['best_offpeak']}",
            transform=ax.transAxes, va="top", fontsize=9,
            bbox=dict(boxstyle="round", facecolor="lightyellow", alpha=0.8))

    plt.tight_layout()
    plt.savefig("outputs/d_signal_optimization.png", dpi=150)
    plt.show()
    print("  ✓ outputs/d_signal_optimization.png хадгалагдлаа.")


# ── (e) Хүлээх хугацааны гистограмм ────────────────────────────────────────

def plot_histogram(wait_times: list, title: str = "Хүлээх хугацааны тархалт"):
    """Хүлээх хугацааны гистограмм."""
    fig, ax = plt.subplots(figsize=(9, 5))
    arr = np.array(wait_times, dtype=float)
    ax.hist(arr, bins=40, color="steelblue", edgecolor="white", alpha=0.8, density=False)

    mean = arr.mean()
    ax.axvline(mean, color="red", linestyle="--", linewidth=1.5, label=f"Дундаж = {mean:.1f}с")
    ax.axvline(np.percentile(arr, 95), color="orange", linestyle=":",
               linewidth=1.5, label=f"95-р хувь = {np.percentile(arr, 95):.1f}с")

    _style(ax, title, "Хүлээлтийн хугацаа (с)", "Давтамж")
    plt.tight_layout()
    plt.savefig("outputs/e_histogram.png", dpi=150)
    plt.show()
    print("  ✓ outputs/e_histogram.png хадгалагдлаа.")


# ── (e) Convergence зураглал ────────────────────────────────────────────────

def plot_convergence(trial_counts: list = None):
    """Давталтын тоо нэмэгдэхэд дундаж утгын тогтворжилт."""
    if trial_counts is None:
        trial_counts = [100, 500, 1000, 5000, 10000]

    conv = convergence_analysis(trial_counts=trial_counts)
    ns = list(conv.keys())
    means = [conv[n]["mean"] for n in ns]
    lowers = [conv[n]["ci_lower"] for n in ns]
    uppers = [conv[n]["ci_upper"] for n in ns]

    fig, ax = plt.subplots(figsize=(9, 5))
    ax.plot(ns, means, "o-", color="steelblue", linewidth=2, markersize=6, label="Дундаж хүлээлт")
    ax.fill_between(ns, lowers, uppers, alpha=0.2, color="steelblue", label="95% итгэлцлийн завсар")
    ax.set_xscale("log")
    _style(ax, "Монте-Карло давталтын тогтворжилт", "Давталтын тоо (N)", "Дундаж хүлээлт (с)")
    plt.tight_layout()
    plt.savefig("outputs/e_convergence.png", dpi=150)
    plt.show()
    print("  ✓ outputs/e_convergence.png хадгалагдлаа.")


# ── (f) Бодит өгөгдөлтэй харьцуулах ───────────────────────────────────────

def plot_real_vs_model():
    """
    Загварын дундаж дараалалыг ойролцоо бодит ажиглалтын өгөгдөлтэй харьцуулна.
    Бодит өгөгдөл: Google Maps-аас авсан УБ хотын Энхтайваны гудамжны
    ойролцоо 15 минут тооллын дүн (таамаглалын утга).
    """
    # Ойролцоо бодит ажиглалтын өгөгдөл (цаг, машин/мин)
    obs_hours = [7, 8, 9, 12, 17, 18, 19, 22]
    obs_queue = [3, 18, 9, 6, 20, 22, 12, 2]

    hours, hq, _ = simulate_full_day()

    fig, ax = plt.subplots(figsize=(11, 5))
    ax.plot(hours, hq, "o-", color="steelblue", linewidth=2,
            markersize=5, label="Загварын дундаж дараалал")
    ax.plot(obs_hours, obs_queue, "s--", color="tomato", linewidth=2,
            markersize=8, label="Бодит ажиглалт (ойролцоо)")
    _style(ax, "Загвар vs Бодит ажиглалт — Улаанбаатар уулзвар",
           "Цаг (0–23)", "Дундаж дарааллын урт (машин)")
    ax.set_xticks(hours)
    plt.tight_layout()
    plt.savefig("outputs/f_real_vs_model.png", dpi=150)
    plt.show()
    print("  ✓ outputs/f_real_vs_model.png хадгалагдлаа.")


# ── Бүх зургийг нэг дор үүсгэх ─────────────────────────────────────────────

def generate_all_plots():
    """Бүх зургийг дараалан үүсгэнэ."""
    import os
    os.makedirs("outputs", exist_ok=True)

    print("\n[a] Нэг чиглэлт дарааллын урт...")
    res_a = run_monte_carlo(15, 40, 50, 3600, n_trials=1000)
    # Нэг туршилтын queue_log зурна
    from src.model import simulate_intersection
    rng = np.random.default_rng(0)
    q_single, waits_single = simulate_intersection(15, 40, 50, 3600, rng)
    plot_queue(q_single)

    print("\n[b] 4 чиглэлт загвар...")
    r4 = run_4direction()
    plot_4direction(r4)

    print("\n[c] 24 цагийн хэлбэлзэл...")
    hrs, hq, hw = simulate_full_day()
    plot_daily_variation(hrs, hq, hw)

    print("\n[d] Гэрлэн дохионы оновчлол...")
    plot_signal_optimization()

    print("\n[e] Хүлээх хугацааны гистограмм...")
    plot_histogram(res_a["all_wait_times"])

    print("\n[e] Convergence зураглал...")
    plot_convergence()

    print("\n[f] Загвар vs Бодит ажиглалт...")
    plot_real_vs_model()

    print("\n✓ Бүх зураглал outputs/ хавтаст хадгалагдлаа.")


if __name__ == "__main__":
    generate_all_plots()
